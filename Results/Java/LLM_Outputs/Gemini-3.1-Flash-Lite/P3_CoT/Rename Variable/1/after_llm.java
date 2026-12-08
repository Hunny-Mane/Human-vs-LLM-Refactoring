package com.puppycrawl.tools.checkstyle.checks.javadoc;

import com.puppycrawl.tools.checkstyle.StatelessCheck;
import com.puppycrawl.tools.checkstyle.api.DetailNode;
import com.puppycrawl.tools.checkstyle.api.JavadocTokenTypes;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;
import com.puppycrawl.tools.checkstyle.utils.JavadocUtil;

@StatelessCheck
public class JavadocParagraphCheck extends AbstractJavadocCheck {

    public static final String MSG_TAG_AFTER = "javadoc.paragraph.tag.after";
    public static final String MSG_LINE_BEFORE = "javadoc.paragraph.line.before";
    public static final String MSG_REDUNDANT_PARAGRAPH = "javadoc.paragraph.redundant.paragraph";
    public static final String MSG_MISPLACED_TAG = "javadoc.paragraph.misplaced.tag";

    private boolean allowNewlineParagraph = true;

    /**
     * Setter to control whether the &lt;p&gt; tag should be placed
     * immediately before the first word.
     *
     * @param allowNewlineParagraph whether to allow newline before paragraph tag.
     * @since 6.9
     */
    public void setAllowNewlineParagraph(boolean allowNewlineParagraph) {
        this.allowNewlineParagraph = allowNewlineParagraph;
    }

    @Override
    public int[] getDefaultJavadocTokens() {
        return new int[] {
                JavadocTokenTypes.NEWLINE,
                JavadocTokenTypes.HTML_ELEMENT,
        };
    }

    @Override
    public int[] getRequiredJavadocTokens() {
        return getAcceptableJavadocTokens();
    }

    @Override
    public void visitJavadocToken(DetailNode ast) {
        if (ast.getType() == JavadocTokenTypes.NEWLINE && isEmptyLine(ast)) {
            checkEmptyLine(ast);
        }
        else if (ast.getType() == JavadocTokenTypes.HTML_ELEMENT
                && JavadocUtil.getFirstChild(ast).getType() == JavadocTokenTypes.P_TAG_START) {
            checkParagraphTag(ast);
        }
    }

    private void checkEmptyLine(DetailNode newlineNode) {
        final DetailNode nearestToken = getNearestNode(newlineNode);
        if (nearestToken.getType() == JavadocTokenTypes.TEXT
                && !CommonUtil.isBlank(nearestToken.getText())) {
            log(newlineNode.getLineNumber(), MSG_TAG_AFTER);
        }
    }

    private void checkParagraphTag(DetailNode paragraphTag) {
        final DetailNode emptyLine = getNearestEmptyLine(paragraphTag);
        if (isFirstParagraph(paragraphTag)) {
            log(paragraphTag.getLineNumber(), MSG_REDUNDANT_PARAGRAPH);
        }
        else if (emptyLine == null || paragraphTag.getLineNumber() - emptyLine.getLineNumber() != 1) {
            log(paragraphTag.getLineNumber(), MSG_LINE_BEFORE);
        }
        if (allowNewlineParagraph && isImmediatelyFollowedByText(paragraphTag)) {
            log(paragraphTag.getLineNumber(), MSG_MISPLACED_TAG);
        }
    }

    private static DetailNode getNearestNode(DetailNode startNode) {
        DetailNode currentNode = startNode;
        while (currentNode.getType() == JavadocTokenTypes.LEADING_ASTERISK
                || currentNode.getType() == JavadocTokenTypes.NEWLINE) {
            currentNode = JavadocUtil.getNextSibling(currentNode);
        }
        return currentNode;
    }

    private static boolean isEmptyLine(DetailNode newLineNode) {
        boolean result = false;
        DetailNode previousSibling = JavadocUtil.getPreviousSibling(newLineNode);
        if (previousSibling != null
                && previousSibling.getParent().getType() == JavadocTokenTypes.JAVADOC) {
            if (previousSibling.getType() == JavadocTokenTypes.TEXT
                    && CommonUtil.isBlank(previousSibling.getText())) {
                previousSibling = JavadocUtil.getPreviousSibling(previousSibling);
            }
            result = previousSibling != null
                    && previousSibling.getType() == JavadocTokenTypes.LEADING_ASTERISK;
        }
        return result;
    }

    private static boolean isFirstParagraph(DetailNode paragraphTag) {
        boolean result = true;
        DetailNode previousNode = JavadocUtil.getPreviousSibling(paragraphTag);
        while (previousNode != null) {
            if (previousNode.getType() == JavadocTokenTypes.TEXT
                    && !CommonUtil.isBlank(previousNode.getText())
                    || previousNode.getType() != JavadocTokenTypes.LEADING_ASTERISK
                    && previousNode.getType() != JavadocTokenTypes.NEWLINE
                    && previousNode.getType() != JavadocTokenTypes.TEXT) {
                result = false;
                break;
            }
            previousNode = JavadocUtil.getPreviousSibling(previousNode);
        }
        return result;
    }

    private static DetailNode getNearestEmptyLine(DetailNode startNode) {
        DetailNode searchNode = JavadocUtil.getPreviousSibling(startNode);
        while (searchNode != null) {
            final DetailNode previousSibling = JavadocUtil.getPreviousSibling(searchNode);
            if (searchNode.getType() == JavadocTokenTypes.NEWLINE && isEmptyLine(searchNode)) {
                break;
            }
            searchNode = previousSibling;
        }
        return searchNode;
    }

    private static boolean isImmediatelyFollowedByText(DetailNode paragraphTag) {
        final DetailNode nextSibling = JavadocUtil.getNextSibling(paragraphTag);
        return nextSibling.getType() == JavadocTokenTypes.NEWLINE
                || nextSibling.getType() == JavadocTokenTypes.EOF
                || nextSibling.getText().startsWith(" ");
    }
}