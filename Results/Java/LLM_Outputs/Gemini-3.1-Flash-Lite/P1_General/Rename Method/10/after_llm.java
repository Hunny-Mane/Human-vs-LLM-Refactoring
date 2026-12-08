package com.github.javaparser.printer.lexicalpreservation;

import static com.github.javaparser.GeneratedJavaParserConstants.*;
import static com.github.javaparser.TokenTypes.eolTokenKind;
import static com.github.javaparser.utils.Utils.assertNotNull;
import static com.github.javaparser.utils.Utils.decapitalize;
import static java.util.Comparator.comparing;
import static java.util.stream.Collectors.toList;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.util.*;

import com.github.javaparser.JavaToken;
import com.github.javaparser.Range;
import com.github.javaparser.ast.DataKey;
import com.github.javaparser.ast.Modifier;
import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.NodeList;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.comments.BlockComment;
import com.github.javaparser.ast.comments.Comment;
import com.github.javaparser.ast.comments.JavadocComment;
import com.github.javaparser.ast.comments.LineComment;
import com.github.javaparser.ast.nodeTypes.NodeWithVariables;
import com.github.javaparser.ast.observer.AstObserver;
import com.github.javaparser.ast.observer.ObservableProperty;
import com.github.javaparser.ast.observer.PropagatingAstObserver;
import com.github.javaparser.ast.type.PrimitiveType;
import com.github.javaparser.ast.visitor.TreeVisitor;
import com.github.javaparser.printer.ConcreteSyntaxModel;
import com.github.javaparser.printer.concretesyntaxmodel.*;
import com.github.javaparser.printer.lexicalpreservation.LexicalDifferenceCalculator.CsmChild;
import com.github.javaparser.utils.LineSeparator;
import com.github.javaparser.utils.Pair;

/**
 * A Lexical Preserving Printer is used to capture all the lexical information while parsing, update them when
 * operating on the AST and then used them to reproduce the source code
 * in its original formatting including the AST changes.
 */
public class LexicalPreservingPrinter {

    private static final String JAVA_UTIL_OPTIONAL = Optional.class.getCanonicalName();
    private static final String JAVAPARSER_AST_NODELIST = NodeList.class.getCanonicalName();
    private static AstObserver observer;

    /**
     * The nodetext for a node is stored in the node's data field. This is the key to set and retrieve it.
     */
    public static final DataKey<NodeText> NODE_TEXT_DATA = new DataKey<NodeText>() {
    };

    private static final LexicalDifferenceCalculator LEXICAL_DIFFERENCE_CALCULATOR = new LexicalDifferenceCalculator();

    public static <N extends Node> N setup(N node) {
        assertNotNull(node);
        if (observer == null) {
            observer = new LexicalPreservingPrinter.Observer();
        }
        node.getTokenRange().ifPresent(r -> {
            storeInitialText(node);
            if (!node.isRegistered(observer)) {
                node.registerForSubtree(observer);
            }
        });
        return node;
    }

    public static boolean isAvailableOn(Node node) {
        return node.containsData(NODE_TEXT_DATA);
    }

    private static class Observer extends PropagatingAstObserver {

        @Override
        public void concretePropertyChange(Node observedNode, ObservableProperty property, Object oldValue, Object newValue) {
            if (oldValue == newValue) return;
            if (property == ObservableProperty.RANGE || property == ObservableProperty.COMMENTED_NODE) return;
            
            if (property == ObservableProperty.COMMENT) {
                handleCommentChange(observedNode, oldValue, newValue);
            }
            
            NodeText nodeText = getOrCreateNodeText(observedNode);
            if (nodeText == null) {
                throw new NullPointerException(observedNode.getClass().getSimpleName());
            }
            LEXICAL_DIFFERENCE_CALCULATOR.calculatePropertyChange(nodeText, observedNode, property, oldValue, newValue);
        }

        private void handleCommentChange(Node observedNode, Object oldValue, Object newValue) {
            Optional<Node> parentNode = observedNode.getParentNode();
            NodeText nodeText = parentNode.map(LexicalPreservingPrinter::getOrCreateNodeText).orElseGet(() -> getOrCreateNodeText(observedNode));
            
            if (oldValue == null) {
                int index = parentNode.isPresent() ? nodeText.findChild(observedNode) : 0;
                fixIndentOfMovedNode(nodeText, index - 1);
                LineSeparator lineSeparator = observedNode.getLineEndingStyleOrDefault(LineSeparator.SYSTEM);
                nodeText.addElement(index++, makeCommentToken((Comment) newValue));
                nodeText.addToken(index, eolTokenKind(lineSeparator), lineSeparator.asRawString());
            } else if (newValue == null) {
                if (!(oldValue instanceof Comment)) throw new UnsupportedOperationException("Trying to remove something that is not a comment!");
                int index = getIndexOfComment((Comment) oldValue, nodeText);
                nodeText.removeElement(index);
                if (isCompleteLine(nodeText.getElements(), index)) {
                    removeAllExtraCharacters(nodeText.getElements(), index);
                } else {
                    removeAllExtraCharactersStartingFrom(nodeText.getElements().listIterator(index));
                }
            } else {
                List<TokenTextElement> matchingTokens = findTokenTextElementForComment((Comment) oldValue, nodeText);
                if (matchingTokens.size() != 1) throw new IllegalStateException("The matching comment to be replaced could not be found");
                TokenTextElement matchingElement = matchingTokens.get(0);
                nodeText.replace(matchingElement.and(matchingElement.matchByRange()), makeCommentToken((Comment) newValue));
            }
        }

        private boolean isCompleteLine(List<TextElement> elements, int index) {
            if (index <= 0 || index >= elements.size()) return false;
            ListIterator<TextElement> iterator = elements.listIterator(index);
            while (iterator.hasNext()) {
                TextElement textElement = iterator.next();
                if (textElement.isNewline()) break;
                if (!textElement.isSpaceOrTab()) return false;
            }
            iterator = elements.listIterator(index);
            while (iterator.hasPrevious()) {
                TextElement textElement = iterator.previous();
                if (textElement.isNewline()) break;
                if (!textElement.isSpaceOrTab()) return false;
            }
            return true;
        }

        private void removeAllExtraCharacters(List<TextElement> elements, int index) {
            if (index < 0 || index >= elements.size()) return;
            removeAllExtraCharactersStartingFrom(elements.listIterator(index));
            removeAllExtraCharactersBeforePosition(elements.listIterator(index));
        }

        private void removeAllExtraCharactersBeforePosition(ListIterator<TextElement> iterator) {
            while (iterator.hasPrevious()) {
                TextElement textElement = iterator.previous();
                if (!textElement.isSpaceOrTab()) break;
                iterator.remove();
            }
        }

        private void removeAllExtraCharactersStartingFrom(ListIterator<TextElement> iterator) {
            while (iterator.hasNext()) {
                TextElement textElement = iterator.next();
                if (textElement.isSpaceOrTab()) {
                    iterator.remove();
                } else {
                    if (textElement.isNewline()) iterator.remove();
                    break;
                }
            }
        }

        private TokenTextElement makeCommentToken(Comment newComment) {
            if (newComment.isJavadocComment()) return new TokenTextElement(JAVADOC_COMMENT, newComment.getHeader() + newComment.getContent() + newComment.getFooter());
            if (newComment.isLineComment()) return new TokenTextElement(SINGLE_LINE_COMMENT, newComment.getHeader() + newComment.getContent());
            if (newComment.isBlockComment()) return new TokenTextElement(MULTI_LINE_COMMENT, newComment.getHeader() + newComment.getContent() + newComment.getFooter());
            throw new UnsupportedOperationException("Unknown type of comment: " + newComment.getClass().getSimpleName());
        }

        private int getIndexOfComment(Comment oldValue, NodeText nodeText) {
            List<TokenTextElement> matchingTokens = findTokenTextElementForComment(oldValue, nodeText);
            if (!matchingTokens.isEmpty()) {
                TextElement matchingElement = matchingTokens.get(0);
                return nodeText.findElement(matchingElement.and(matchingElement.matchByRange()));
            }
            List<ChildTextElement> matchingChilds = findChildTextElementForComment(oldValue, nodeText);
            ChildTextElement matchingChild = matchingChilds.get(0);
            return nodeText.findElement(matchingChild.and(matchingChild.matchByRange()));
        }

        private List<ChildTextElement> findChildTextElementForComment(Comment oldValue, NodeText nodeText) {
            List<ChildTextElement> matchingChildElements = selectMatchingChildElements(oldValue, nodeText);
            if (matchingChildElements.size() > 1) {
                matchingChildElements = matchingChildElements.stream().filter(t -> isEqualRange(t.getChild().getRange(), oldValue.getRange())).collect(toList());
            }
            if (matchingChildElements.size() != 1) throw new IllegalStateException("The matching child text element for the comment to be removed could not be found.");
            return matchingChildElements;
        }

        private List<ChildTextElement> selectMatchingChildElements(Comment oldValue, NodeText nodeText) {
            List<ChildTextElement> result = new ArrayList<>();
            for (TextElement e : nodeText.getElements()) {
                if (e.isChild()) {
                    ChildTextElement cte = (ChildTextElement) e;
                    if (cte.isComment() && isSameComment(((Comment) cte.getChild()), oldValue)) {
                        result.add(cte);
                    } else {
                        Node node = cte.getChild();
                        if (node.getComment().isPresent() && isSameComment(node.getComment().get(), oldValue)) {
                            result.add(cte);
                        }
                    }
                }
            }
            return result;
        }

        private boolean isSameComment(Comment childValue, Comment oldValue) {
            return childValue.getContent().equals(oldValue.getContent());
        }

        private List<TokenTextElement> findTokenTextElementForComment(Comment oldValue, NodeText nodeText) {
            List<TokenTextElement> matchingTokens;
            if (oldValue instanceof JavadocComment) {
                matchingTokens = nodeText.getElements().stream().filter(e -> e.isToken(JAVADOC_COMMENT)).map(e -> (TokenTextElement) e).filter(t -> t.getText().equals(oldValue.getHeader() + oldValue.getContent() + oldValue.getFooter())).collect(toList());
            } else if (oldValue instanceof BlockComment) {
                matchingTokens = nodeText.getElements().stream().filter(e -> e.isToken(MULTI_LINE_COMMENT)).map(e -> (TokenTextElement) e).filter(t -> t.getText().equals(oldValue.getHeader() + oldValue.getContent() + oldValue.getFooter())).collect(toList());
            } else {
                matchingTokens = nodeText.getElements().stream().filter(e -> e.isToken(SINGLE_LINE_COMMENT)).map(e -> (TokenTextElement) e).filter(t -> t.getText().trim().equals((oldValue.getHeader() + oldValue.getContent()).trim())).collect(toList());
            }
            if (matchingTokens.size() > 1) {
                matchingTokens = matchingTokens.stream().filter(t -> isEqualRange(t.getToken().getRange(), oldValue.getRange())).collect(toList());
            }
            return matchingTokens;
        }

        private boolean isEqualRange(Optional<Range> range1, Optional<Range> range2) {
            return range1.isPresent() && range2.isPresent() && range1.get().equals(range2.get());
        }

        private void fixIndentOfMovedNode(NodeText nodeText, int index) {
            if (index <= 0) return;
            TextElement currentSpaceCandidate = null;
            for (int i = index; i >= 0; i--) {
                TextElement spaceCandidate = nodeText.getTextElement(i);
                if (spaceCandidate.isSpaceOrTab()) {
                    currentSpaceCandidate = nodeText.getTextElement(i);
                }
                if (!spaceCandidate.isSpaceOrTab()) {
                    if (spaceCandidate.isNewline() && i != index) {
                        int numberOfIndentationCharacters = index - i;
                        for (int j = 0; j < numberOfIndentationCharacters; j++) {
                            nodeText.addElement(index, currentSpaceCandidate != null ? new TokenTextElement(JavaToken.Kind.SPACE.getKind(), currentSpaceCandidate.expand()) : new TokenTextElement(JavaToken.Kind.SPACE.getKind()));
                        }
                    }
                    break;
                }
            }
        }

        @Override
        public void concreteListChange(NodeList<?> changedList, ListChangeType type, int index, Node nodeAddedOrRemoved) {
            NodeText nodeText = getOrCreateNodeText(changedList.getParentNodeForChildren());
            List<DifferenceElement> differenceElements = (type == AstObserver.ListChangeType.REMOVAL) ? 
                LEXICAL_DIFFERENCE_CALCULATOR.calculateListRemovalDifference(findNodeListName(changedList), changedList, index) : 
                LEXICAL_DIFFERENCE_CALCULATOR.calculateListAdditionDifference(findNodeListName(changedList), changedList, index, nodeAddedOrRemoved);
            new Difference(differenceElements, nodeText, changedList.getParentNodeForChildren()).apply();
        }

        @Override
        public void concreteListReplacement(NodeList<?> changedList, int index, Node oldValue, Node newValue) {
            NodeText nodeText = getOrCreateNodeText(changedList.getParentNodeForChildren());
            List<DifferenceElement> differenceElements = LEXICAL_DIFFERENCE_CALCULATOR.calculateListReplacementDifference(findNodeListName(changedList), changedList, index, newValue);
            new Difference(differenceElements, nodeText, changedList.getParentNodeForChildren()).apply();
        }
    }

    private static void storeInitialText(Node root) {
        Map<Node, List<JavaToken>> tokensByNode = new IdentityHashMap<>();
        root.getTokenRange().ifPresent(rootTokenRange -> {
            for (JavaToken token : rootTokenRange) {
                Range tokenRange = token.getRange().orElseThrow(() -> new RuntimeException("Token without range: " + token));
                Node owner = findNodeForToken(root, tokenRange).orElseThrow(() -> new RuntimeException("Token without node owning it: " + token));
                tokensByNode.computeIfAbsent(owner, k -> new LinkedList<>()).add(token);
            }
            new TreeVisitor() {
                @Override
                public void process(Node node) {
                    if (!node.isPhantom()) storeInitialTextForOneNode(node, tokensByNode.get(node));
                }
            }.visitBreadthFirst(root);
        });
    }

    private static Optional<Node> findNodeForToken(Node node, Range tokenRange) {
        if (node.isPhantom() || !node.hasRange() || !node.getRange().get().contains(tokenRange)) return Optional.empty();
        for (Node child : node.getChildNodes()) {
            Optional<Node> found = findNodeForToken(child, tokenRange);
            if (found.isPresent()) return found;
        }
        return Optional.of(node);
    }

    private static void storeInitialTextForOneNode(Node node, List<JavaToken> nodeTokens) {
        List<Pair<Range, TextElement>> elements = new LinkedList<>();
        for (Node child : node.getChildNodes()) {
            if (!child.isPhantom()) {
                if (!child.hasRange()) throw new RuntimeException("Range not present on node " + child);
                elements.add(new Pair<>(child.getRange().get(), new ChildTextElement(child)));
            }
        }
        if (nodeTokens != null) {
            for (JavaToken token : nodeTokens) {
                elements.add(new Pair<>(token.getRange().get(), new TokenTextElement(token)));
            }
        }
        elements.sort(comparing(e -> e.a.begin));
        node.setData(NODE_TEXT_DATA, new NodeText(elements.stream().map(p -> p.b).collect(toList())));
    }

    private static Iterator<TokenTextElement> tokensPreceeding(final Node node) {
        Optional<Node> parent = node.getParentNode();
        if (!parent.isPresent()) return new TextElementIteratorsFactory.EmptyIterator<>();
        NodeText parentNodeText = getOrCreateNodeText(parent.get());
        int index = parentNodeText.tryToFindChild(node);
        if (index == NodeText.NOT_FOUND) {
            return (parent.get() instanceof VariableDeclarator) ? tokensPreceeding(parent.get()) : new TextElementIteratorsFactory.EmptyIterator<>();
        }
        return new TextElementIteratorsFactory.CascadingIterator<>(TextElementIteratorsFactory.partialReverseIterator(parentNodeText, index - 1), () -> tokensPreceeding(parent.get()));
    }

    public static String print(Node node) {
        LexicalPreservingVisitor visitor = new LexicalPreservingVisitor();
        getOrCreateNodeText(node).getElements().forEach(element -> element.accept(visitor));
        return visitor.toString();
    }

    private static void prettyPrintingTextNode(Node node, NodeText nodeText) {
        if (node instanceof PrimitiveType) {
            nodeText.addToken(LexicalDifferenceCalculator.toToken((PrimitiveType) node), node.toString());
            return;
        }
        if (node instanceof JavadocComment) {
            nodeText.addToken(JAVADOC_COMMENT, ((JavadocComment) node).getHeader() + ((JavadocComment) node).getContent() + ((JavadocComment) node).getFooter());
            return;
        }
        if (node instanceof BlockComment) {
            nodeText.addToken(MULTI_LINE_COMMENT, ((BlockComment) node).getHeader() + ((BlockComment) node).getContent() + ((BlockComment) node).getFooter());
            return;
        }
        if (node instanceof LineComment) {
            nodeText.addToken(SINGLE_LINE_COMMENT, ((LineComment) node).getHeader() + ((LineComment) node).getContent());
            return;
        }
        if (node instanceof Modifier) {
            nodeText.addToken(LexicalDifferenceCalculator.toToken((Modifier) node), ((Modifier) node).getKeyword().asString());
            return;
        }
        interpret(node, ConcreteSyntaxModel.forClass(node.getClass()), nodeText);
    }

    private static NodeText interpret(Node node, CsmElement csm, NodeText nodeText) {
        LexicalDifferenceCalculator.CalculatedSyntaxModel calculatedSyntaxModel = new LexicalDifferenceCalculator().calculatedSyntaxModelForNode(csm, node);
        List<TextElement> indentation = findIndentation(node);
        boolean pendingIndentation = false;
        node.getComment().ifPresent(comment -> {
            if (!comment.hasRange()) {
                LineSeparator lineSeparator = node.getLineEndingStyleOrDefault(LineSeparator.SYSTEM);
                calculatedSyntaxModel.elements.add(0, new CsmToken(eolTokenKind(lineSeparator), lineSeparator.asRawString()));
                calculatedSyntaxModel.elements.add(0, new CsmChild(comment));
            }
        });
        for (CsmElement element : calculatedSyntaxModel.elements) {
            if (element instanceof CsmIndent) {
                int indexCurrentElement = calculatedSyntaxModel.elements.indexOf(element);
                if (calculatedSyntaxModel.elements.size() > indexCurrentElement + 1 && !(calculatedSyntaxModel.elements.get(indexCurrentElement + 1) instanceof CsmUnindent)) {
                    for (int i = 0; i < Difference.STANDARD_INDENTATION_SIZE; i++) indentation.add(new TokenTextElement(SPACE, " "));
                }
            } else if (element instanceof CsmUnindent) {
                for (int i = 0; i < Difference.STANDARD_INDENTATION_SIZE && !indentation.isEmpty(); i++) indentation.remove(indentation.size() - 1);
            }
            if (pendingIndentation && !(element instanceof CsmToken && ((CsmToken) element).isNewLine())) indentation.forEach(nodeText::addElement);
            pendingIndentation = false;
            if (element instanceof CsmChild) {
                nodeText.addChild(((CsmChild) element).getChild());
            } else if (element instanceof CsmToken) {
                CsmToken csmToken = (CsmToken) element;
                nodeText.addToken(csmToken.getTokenType(), csmToken.getContent(node));
                if (csmToken.isNewLine()) pendingIndentation = true;
            } else if (element instanceof CsmMix) {
                ((CsmMix) element).getElements().forEach(e -> interpret(node, e, nodeText));
            } else if (!(element instanceof CsmIndent) && !(element instanceof CsmUnindent)) {
                throw new UnsupportedOperationException(element.getClass().getSimpleName());
            }
        }
        if (node instanceof VariableDeclarator) {
            ((VariableDeclarator) node).getParentNode().ifPresent(parent -> ((NodeWithVariables<?>) parent).getMaximumCommonType().ifPresent(mct -> {
                int extraArrayLevels = ((VariableDeclarator) node).getType().getArrayLevel() - mct.getArrayLevel();
                for (int i = 0; i < extraArrayLevels; i++) {
                    nodeText.addElement(new TokenTextElement(LBRACKET));
                    nodeText.addElement(new TokenTextElement(RBRACKET));
                }
            }));
        }
        return nodeText;
    }

    static NodeText getOrCreateNodeText(Node node) {
        if (!node.containsData(NODE_TEXT_DATA)) {
            NodeText nodeText = new NodeText();
            node.setData(NODE_TEXT_DATA, nodeText);
            prettyPrintingTextNode(node, nodeText);
        }
        return node.getData(NODE_TEXT_DATA);
    }

    static List<TextElement> findIndentation(Node node) {
        List<TextElement> followingNewlines = new LinkedList<>();
        Iterator<TokenTextElement> it = tokensPreceeding(node);
        while (it.hasNext()) {
            TokenTextElement tte = it.next();
            if (tte.getTokenKind() == SINGLE_LINE_COMMENT || tte.isNewline()) break;
            followingNewlines.add(tte);
        }
        Collections.reverse(followingNewlines);
        for (int i = 0; i < followingNewlines.size(); i++) {
            if (!followingNewlines.get(i).isSpaceOrTab()) return followingNewlines.subList(0, i);
        }
        return followingNewlines;
    }

    private static boolean isReturningOptionalNodeList(Method m) {
        if (!m.getReturnType().getCanonicalName().equals(JAVA_UTIL_OPTIONAL) || !(m.getGenericReturnType() instanceof ParameterizedType)) return false;
        java.lang.reflect.Type optionalArgument = ((ParameterizedType) m.getGenericReturnType()).getActualTypeArguments()[0];
        return optionalArgument.getTypeName().startsWith(JAVAPARSER_AST_NODELIST);
    }

    private static ObservableProperty findNodeListName(NodeList<?> nodeList) {
        Node parent = nodeList.getParentNodeForChildren();
        for (Method m : parent.getClass().getMethods()) {
            if (m.getParameterCount() == 0) {
                if (m.getReturnType().getCanonicalName().equals(JAVAPARSER_AST_NODELIST)) {
                    try {
                        Object raw = m.invoke(parent);
                        if (raw == nodeList) return ObservableProperty.fromCamelCaseName(decapitalize(m.getName().startsWith("get") ? m.getName().substring(3) : m.getName()));
                    } catch (IllegalAccessException | InvocationTargetException e) { throw new RuntimeException(e); }
                } else if (isReturningOptionalNodeList(m)) {
                    try {
                        Optional<?> raw = (Optional<?>) m.invoke(parent);
                        if (raw.isPresent() && raw.get() == nodeList) return ObservableProperty.fromCamelCaseName(decapitalize(m.getName().startsWith("get") ? m.getName().substring(3) : m.getName()));
                    } catch (IllegalAccessException | InvocationTargetException e) { throw new RuntimeException(e); }
                }
            }
        }
        throw new IllegalArgumentException("Cannot find list name of NodeList of size " + nodeList.size());
    }
}