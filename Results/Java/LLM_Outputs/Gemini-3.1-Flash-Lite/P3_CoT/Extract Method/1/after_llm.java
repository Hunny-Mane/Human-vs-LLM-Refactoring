package com.puppycrawl.tools.checkstyle.checks.regexp;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.puppycrawl.tools.checkstyle.FileStatefulCheck;
import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.FileContents;
import com.puppycrawl.tools.checkstyle.api.FileText;
import com.puppycrawl.tools.checkstyle.api.LineColumn;
import com.puppycrawl.tools.checkstyle.utils.CommonUtil;

@FileStatefulCheck
public class RegexpCheck extends AbstractCheck {

    public static final String MSG_ILLEGAL_REGEXP = "illegal.regexp";
    public static final String MSG_REQUIRED_REGEXP = "required.regexp";
    public static final String MSG_DUPLICATE_REGEXP = "duplicate.regexp";

    private static final int DEFAULT_DUPLICATE_LIMIT = -1;
    private static final int DEFAULT_ERROR_LIMIT = 100;
    private static final String ERROR_LIMIT_EXCEEDED_MESSAGE =
            "The error limit has been exceeded, "
                    + "the check is aborting, there may be more unreported errors.";

    private String message;
    private boolean ignoreComments;
    private boolean illegalPattern;
    private int errorLimit = DEFAULT_ERROR_LIMIT;
    private int duplicateLimit;
    private boolean checkForDuplicates;
    private int matchCount;
    private int errorCount;
    private Pattern format = Pattern.compile("^$", Pattern.MULTILINE);
    private Matcher matcher;

    public void setMessage(String message) { this.message = message; }
    public void setIgnoreComments(boolean ignoreComments) { this.ignoreComments = ignoreComments; }
    public void setIllegalPattern(boolean illegalPattern) { this.illegalPattern = illegalPattern; }
    public void setErrorLimit(int errorLimit) { this.errorLimit = errorLimit; }
    public void setDuplicateLimit(int duplicateLimit) {
        this.duplicateLimit = duplicateLimit;
        checkForDuplicates = duplicateLimit > DEFAULT_DUPLICATE_LIMIT;
    }
    public final void setFormat(Pattern pattern) {
        format = CommonUtil.createPattern(pattern.pattern(), Pattern.MULTILINE);
    }

    @Override
    public int[] getDefaultTokens() { return getRequiredTokens(); }
    @Override
    public int[] getAcceptableTokens() { return getRequiredTokens(); }
    @Override
    public int[] getRequiredTokens() { return CommonUtil.EMPTY_INT_ARRAY; }

    @SuppressWarnings("deprecation")
    @Override
    public void beginTree(DetailAST rootAST) {
        matcher = format.matcher(getFileContents().getText().getFullText());
        matchCount = 0;
        errorCount = 0;
        findMatch();
    }

    @SuppressWarnings("deprecation")
    private void findMatch() {
        final boolean foundMatch = matcher.find();
        if (foundMatch) {
            processMatch();
            if (canContinueValidation()) {
                findMatch();
            }
        } else if (!illegalPattern && matchCount == 0) {
            log(1, MSG_REQUIRED_REGEXP, getErrorMessage());
        }
    }

    private void processMatch() {
        final FileText text = getFileContents().getText();
        final LineColumn start = text.lineColumn(matcher.start());
        final int startLine = start.getLine();

        final boolean ignore = isIgnore(startLine, text, start);

        if (!ignore) {
            matchCount++;
            if (illegalPattern || (checkForDuplicates && matchCount - 1 > duplicateLimit)) {
                errorCount++;
                logMessage(startLine);
            }
        }
    }

    private boolean canContinueValidation() {
        return errorCount <= errorLimit - 1;
    }

    private String getErrorMessage() {
        String msg = (message == null || message.isEmpty()) ? format.pattern() : message;
        if (errorCount >= errorLimit) {
            msg = ERROR_LIMIT_EXCEEDED_MESSAGE + msg;
        }
        return msg;
    }

    @SuppressWarnings("deprecation")
    private boolean isIgnore(int startLine, FileText text, LineColumn start) {
        final LineColumn end = (matcher.end() == 0) ? text.lineColumn(0) : text.lineColumn(matcher.end() - 1);
        boolean ignore = false;
        if (ignoreComments) {
            ignore = getFileContents().hasIntersectionWithComment(startLine, start.getColumn(), 
                                                                  end.getLine(), end.getColumn());
        }
        return ignore;
    }

    private void logMessage(int lineNumber) {
        final String msg = getErrorMessage();
        if (illegalPattern) {
            log(lineNumber, MSG_ILLEGAL_REGEXP, msg);
        } else {
            log(lineNumber, MSG_DUPLICATE_REGEXP, msg);
        }
    }
}