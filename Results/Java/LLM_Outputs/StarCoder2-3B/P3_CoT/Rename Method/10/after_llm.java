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

    private static String JAVA_UTIL_OPTIONAL = Optional.class.getCanonicalName();

    private static String JAVAPARSER_AST_NODELIST = NodeList.class.getCanonicalName();

    private static AstObserver observer;

    /**
     * The nodetext for a node is stored in its data field. This is the key to set and retrieve it.
     */
    public static final DataKey<NodeText> NODE_TEXT_DATA = new DataKey<NodeText>() {
    };

    private static final LexicalDifferenceCalculator LEXICAL_DIFFERENCE_CALCULATOR = new LexicalDifferenceCalculator();

    //
    // Factory methods
    //
    /**
     * Prepares the node so it can be used in the print methods.
     * The correct order is:
     * <ol>
     * <li>Parse some code</li>
     * <li>Call this setup method on the result</li>
     * <li>Make changes to the AST as desired</li>
     * <li>Use one of the print methods on this class to print out the original source code with your changes added</li>
     * </ol>
     *
     * @return the node passed as a parameter for your convenience.
     */
    public static <N extends Node> N setup(N node) {
        assertNotNull(node);
        if (observer == null) {
            observer = createObserver();
        }
        node.getTokenRange().ifPresent(r -> {
            storeInitialText(node);
            // Setup observer
            if (!node.isRegistered(observer)) {
                node.registerForSubtree(observer);
            }
        });
        return node;
    }

    /*
     * Returns true if the lexical preserving printer is initialized on the node
     */
    public static boolean isAvailableOn(Node node) {
        return node.containsData(NODE_TEXT_DATA);
    }

    //
    // Constructor and setup
    //
    private static AstObserver createObserver() {
        return new LexicalPreservingPrinter.Observer();
    }

    private static class Observer extends PropagatingAstObserver {

        @Override
        public void concretePropertyChange(Node observedNode, ObservableProperty property, Object oldValue, Object newValue) {
            if (oldValue == newValue) {
                // Not really a change, ignore
                return;
            }
            if (property == ObservableProperty.RANGE || property == ObservableProperty.COMMENTED_NODE) {
                return;
            }
            if (property == ObservableProperty.COMMENT) {
                Optional<Node> parentNode = observedNode.getParentNode();
                NodeText nodeText = parentNode.map(parent -> getOrCreateNodeText(parentNode.get())).orElse(getOrCreateNodeText(observedNode));
                if (oldValue == null) {  // this case corresponds to the addition of a comment
                    int index = parentNode.isPresent() ?
                            // Find the position of the comment node and put it in front of the position following the
                            // comment
                            nodeText.findChild(observedNode) :
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning of the node
                            //
                            // If we're at the root node, the comment will be added at the beginning