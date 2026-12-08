package com.intellij.lang.java.parser;

import com.intellij.core.JavaPsiBundle;
import com.intellij.lang.PsiBuilder;
import com.intellij.lang.WhitespacesBinders;
import com.intellij.openapi.util.Pair;
import com.intellij.pom.java.LanguageLevel;
import com.intellij.psi.JavaTokenType;
import com.intellij.psi.PsiKeyword;
import com.intellij.psi.impl.source.AbstractBasicJavaElementTypeFactory;
import com.intellij.psi.impl.source.WhiteSpaceAndCommentSetHolder;
import com.intellij.psi.tree.IElementType;
import com.intellij.psi.tree.ILazyParseableElementType;
import com.intellij.psi.tree.TokenSet;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static com.intellij.lang.PsiBuilderUtil.*;
import static com.intellij.lang.java.parser.BasicJavaParserUtil.*;
import static com.intellij.psi.impl.source.BasicElementTypes.BASIC_JAVA_COMMENT_OR_WHITESPACE_BIT_SET;

public class BasicStatementParser {
    private static final TokenSet YIELD_STMT_INDICATOR_TOKENS = TokenSet.create(
            JavaTokenType.PLUS, JavaTokenType.MINUS, JavaTokenType.EXCL,

            JavaTokenType.SUPER_KEYWORD, JavaTokenType.THIS_KEYWORD,

            JavaTokenType.TRUE_KEYWORD, JavaTokenType.FALSE_KEYWORD, JavaTokenType.NULL_KEYWORD,

            JavaTokenType.STRING_LITERAL, JavaTokenType.INTEGER_LITERAL, JavaTokenType.DOUBLE_LITERAL,
            JavaTokenType.FLOAT_LITERAL, JavaTokenType.LONG_LITERAL, JavaTokenType.CHARACTER_LITERAL,
            JavaTokenType.TEXT_BLOCK_LITERAL,

            JavaTokenType.IDENTIFIER, JavaTokenType.SWITCH_KEYWORD, JavaTokenType.NEW_KEYWORD,

            JavaTokenType.LPARENTH,

            // recovery
            JavaTokenType.RBRACE, JavaTokenType.SEMICOLON, JavaTokenType.CASE_KEYWORD
    );

    private enum BraceMode {
        TILL_FIRST, TILL_LAST
    }

    private static final TokenSet TRY_CLOSERS_SET = TokenSet.create(JavaTokenType.CATCH_KEYWORD, JavaTokenType.FINALLY_KEYWORD);

    private final BasicJavaParser myParser;
    private final AbstractBasicJavaElementTypeFactory.JavaElementTypeContainer myJavaElementTypeContainer;
    private final WhiteSpaceAndCommentSetHolder myWhiteSpaceAndCommentSetHolder = WhiteSpaceAndCommentSetHolder.INSTANCE;

    public BasicStatementParser(@NotNull BasicJavaParser javaParser) {
        myParser = javaParser;
        myJavaElementTypeContainer = javaParser.getJavaElementTypeFactory().getContainer();
    }

    @Nullable
    public PsiBuilder.Marker parseCodeBlock(@NotNull PsiBuilder builder) {
        return parseCodeBlock(builder, false);
    }

    @Nullable
    public PsiBuilder.Marker parseCodeBlock(@NotNull PsiBuilder builder, boolean isStatement) {
        if (builder.getTokenType() != JavaTokenType.LBRACE) return null;
        if (isStatement && isParseStatementCodeBlocksDeep(builder)) return parseCodeBlockDeep(builder, false);
        return parseBlockLazy(builder, JavaTokenType.LBRACE, JavaTokenType.RBRACE, myJavaElementTypeContainer.CODE_BLOCK);
    }

    @Nullable
    public PsiBuilder.Marker parseCodeBlockDeep(@NotNull PsiBuilder builder, boolean parseUntilEof) {
        if (builder.getTokenType() != JavaTokenType.LBRACE) return null;

        PsiBuilder.Marker codeBlockMarker = builder.mark();
        builder.advanceLexer();

        parseStatements(builder, parseUntilEof ? BraceMode.TILL_LAST : BraceMode.TILL_FIRST);

        boolean greedyBlock = !expectOrError(builder, JavaTokenType.RBRACE, "expected.rbrace");
        builder.getTokenType(); // eat spaces

        done(codeBlockMarker, myJavaElementTypeContainer.CODE_BLOCK, myWhiteSpaceAndCommentSetHolder);
        if (greedyBlock) {
            codeBlockMarker.setCustomEdgeTokenBinders(null, WhitespacesBinders.GREEDY_RIGHT_BINDER);
        }
        return codeBlockMarker;
    }

    public void parseStatements(@NotNull PsiBuilder builder) {
        parseStatements(builder, null);
    }

    private void parseStatements(PsiBuilder builder, @Nullable BraceMode braceMode) {
        while (builder.getTokenType() != null) {
            PsiBuilder.Marker statementMarker = parseStatement(builder);
            if (statementMarker != null) continue;

            IElementType tokenType = builder.getTokenType();
            if (tokenType == JavaTokenType.RBRACE &&
                    (braceMode == BraceMode.TILL_FIRST || braceMode == BraceMode.TILL_LAST && builder.lookAhead(1) == null)) {
                break;
            }

            PsiBuilder.Marker errorMarker = builder.mark();
            builder.advanceLexer();
            if (tokenType == JavaTokenType.ELSE_KEYWORD) {
                errorMarker.error(JavaPsiBundle.message("else.without.if"));
            }
            else if (tokenType == JavaTokenType.CATCH_KEYWORD) {
                errorMarker.error(JavaPsiBundle.message("catch.without.try"));
            }
            else if (tokenType == JavaTokenType.FINALLY_KEYWORD) {
                errorMarker.error(JavaPsiBundle.message("finally.without.try"));
            }
            else {
                errorMarker.error(JavaPsiBundle.message("unexpected.token"));
            }
        }
    }

    @Nullable
    public PsiBuilder.Marker parseStatement(@NotNull PsiBuilder builder) {
        IElementType tokenType = builder.getTokenType();
        if (tokenType == JavaTokenType.IF_KEYWORD) {
            return parseIfStatement(builder);
        }
        else if (tokenType == JavaTokenType.WHILE_KEYWORD) {
            return parseWhileStatement(builder);
        }
        else if (tokenType == JavaTokenType.FOR_KEYWORD) {
            return parseForStatement(builder);
        }
        else if (tokenType == JavaTokenType.DO_KEYWORD) {
            return parseDoWhileStatement(builder);
        }
        else if (tokenType == JavaTokenType.SWITCH_KEYWORD) {
            return parseSwitchStatement(builder);
        }
        else if (tokenType == JavaTokenType.CASE_KEYWORD || tokenType == JavaTokenType.DEFAULT_KEYWORD) {
            return parseSwitchLabelStatement(builder);
        }
        else if (tokenType == JavaTokenType.BREAK_KEYWORD) {
            return parseBreakStatement(builder);
        }
        else if (isStmtYieldToken(builder, tokenType)) {
            return parseYieldStatement(builder);
        }
        else if (tokenType == JavaTokenType.CONTINUE_KEYWORD) {
            return parseContinueStatement(builder);
        }
        else if (tokenType == JavaTokenType.RETURN_KEYWORD) {
            return parseReturnStatement(builder);
        }
        else if (tokenType == JavaTokenType.THROW_KEYWORD) {
            return parseThrowStatement(builder);
        }
        else if (tokenType == JavaTokenType.SYNCHRONIZED_KEYWORD) {
            return parseSynchronizedStatement(builder);
        }
        else if (tokenType == JavaTokenType.TRY_KEYWORD) {
            return parseTryStatement(builder);
        }
        else if (tokenType == JavaTokenType.ASSERT_KEYWORD) {
            return parseAssertStatement(builder);
        }
        else if (tokenType == JavaTokenType.LBRACE) {
            return parseBlockStatement(builder);
        }
        else if (tokenType instanceof ILazyParseableElementType) {
            builder.advanceLexer();
            return null;
        }
        else if (tokenType == JavaTokenType.SEMICOLON) {
            PsiBuilder.Marker emptyStatementMarker = builder.mark();
            builder.advanceLexer();
            done(emptyStatementMarker, myJavaElementTypeContainer.EMPTY_STATEMENT, myWhiteSpaceAndCommentSetHolder);
            return emptyStatementMarker;
        }
        else if (tokenType == JavaTokenType.IDENTIFIER || tokenType == JavaTokenType.AT) {
            PsiBuilder.Marker referencePositionMarker = builder.mark();
            boolean nonSealed = BasicDeclarationParser.isNonSealedToken(builder, tokenType);
            myParser.getDeclarationParser().parseAnnotations(builder);
            skipQualifiedName(builder);
            IElementType suspectedLT = builder.getTokenType(), next = builder.lookAhead(1);
            referencePositionMarker.rollbackTo();

            if (suspectedLT == JavaTokenType.LT || suspectedLT == JavaTokenType.DOT && next == JavaTokenType.AT || nonSealed) {
                PsiBuilder.Marker declarationStatementMarker = builder.mark();

                if (myParser.getDeclarationParser().parse(builder, BasicDeclarationParser.BaseContext.CODE_BLOCK) != null) {
                    done(declarationStatementMarker, myJavaElementTypeContainer.DECLARATION_STATEMENT, myWhiteSpaceAndCommentSetHolder);
                    return declarationStatementMarker;
                }

                BasicReferenceParser.TypeInfo typeInfo = myParser.getReferenceParser().parseTypeInfo(builder, 0);
                if (suspectedLT == JavaTokenType.LT && (typeInfo == null || !typeInfo.isParameterized)) {
                    declarationStatementMarker.rollbackTo();
                }
                else if (typeInfo == null || builder.getTokenType() != JavaTokenType.DOUBLE_COLON) {
                    error(builder, JavaPsiBundle.message("expected.identifier"));
                    if (typeInfo == null) builder.advanceLexer();
                    done(declarationStatementMarker, myJavaElementTypeContainer.DECLARATION_STATEMENT, myWhiteSpaceAndCommentSetHolder);
                    return declarationStatementMarker;
                }
                else {
                    declarationStatementMarker.rollbackTo();  // generic type followed by the double colon is a good candidate for being a constructor reference
                }
            }
        }

        PsiBuilder.Marker positionMarker = builder.mark();
        PsiBuilder.Marker expressionMarker = myParser.getExpressionParser().parse(builder);

        if (expressionMarker != null) {
            int count = 1;
            PsiBuilder.Marker listMarker = expressionMarker.precede();
            PsiBuilder.Marker statementMarker = listMarker.precede();
            while (builder.getTokenType() == JavaTokenType.COMMA) {
                PsiBuilder.Marker commaPositionMarker = builder.mark();
                builder.advanceLexer();
                PsiBuilder.Marker nextExpressionMarker = myParser.getExpressionParser().parse(builder);
                if (nextExpressionMarker == null) {
                    commaPositionMarker.rollbackTo();
                    break;
                }
                commaPositionMarker.drop();
                count++;
            }
            if (count > 1) {
                positionMarker.drop();
                done(listMarker, myJavaElementTypeContainer.EXPRESSION_LIST, myWhiteSpaceAndCommentSetHolder);
                semicolon(builder);
                done(statementMarker, myJavaElementTypeContainer.EXPRESSION_LIST_STATEMENT, myWhiteSpaceAndCommentSetHolder);
                return statementMarker;
            }
            if (exprType(expressionMarker) != myJavaElementTypeContainer.REFERENCE_EXPRESSION) {
                drop(listMarker, positionMarker);
                semicolon(builder);
                done(statementMarker, myJavaElementTypeContainer.EXPRESSION_STATEMENT, myWhiteSpaceAndCommentSetHolder);
                return statementMarker;
            }
            positionMarker.rollbackTo();
        }
        else {
            positionMarker.drop();
        }

        PsiBuilder.Marker declarationMarker = myParser.getDeclarationParser().parse(builder, BasicDeclarationParser.BaseContext.CODE_BLOCK);
        if (declarationMarker != null) {
            PsiBuilder.Marker statementMarker = declarationMarker.precede();
            done(statementMarker, myJavaElementTypeContainer.DECLARATION_STATEMENT, myWhiteSpaceAndCommentSetHolder);
            return statementMarker;
        }

        if (builder.getTokenType() == JavaTokenType.IDENTIFIER && builder.lookAhead(1) == JavaTokenType.COLON) {
            PsiBuilder.Marker labeledStatementMarker = builder.mark();
            advance(builder, 2);
            parseStatement(builder);
            done(labeledStatementMarker, myJavaElementTypeContainer.LABELED_STATEMENT, myWhiteSpaceAndCommentSetHolder);
            return labeledStatementMarker;
        }

        if (expressionMarker != null) {
            PsiBuilder.Marker expressionStatementMarker = builder.mark();
            myParser.getExpressionParser().parse(builder);
            semicolon(builder);
            done(expressionStatementMarker, myJavaElementTypeContainer.EXPRESSION_STATEMENT, myWhiteSpaceAndCommentSetHolder);
            return expressionStatementMarker;
        }

        return null;
    }

    private static boolean isStmtYieldToken(@NotNull PsiBuilder builder, IElementType tokenType) {
        if (!(tokenType == JavaTokenType.IDENTIFIER &&
                PsiKeyword.YIELD.equals(builder.getTokenText()) &&
                getLanguageLevel(builder).isAtLeast(LanguageLevel.JDK_14))) {
            return false;
        }
        // we prefer to parse it as yield stmt wherever possible (even in incomplete syntax)
        PsiBuilder.Marker maybeYieldStmtMarker = builder.mark();
        builder.advanceLexer();
        IElementType tokenAfterYield = builder.getTokenType();
        if (tokenAfterYield == null || YIELD_STMT_INDICATOR_TOKENS.contains(tokenAfterYield)) {
            maybeYieldStmtMarker.rollbackTo();
            return true;
        }
        if (JavaTokenType.PLUSPLUS.equals(tokenAfterYield) || JavaTokenType.MINUSMINUS.equals(tokenAfterYield)) {
            builder.advanceLexer();
            boolean isYieldStmt = !builder.getTokenType().equals(JavaTokenType.SEMICOLON);
            maybeYieldStmtMarker.rollbackTo();
            return isYieldStmt;
        }
        maybeYieldStmtMarker.rollbackTo();
        return false;
    }

    private static void skipQualifiedName(PsiBuilder builder) {
        if (!expect(builder, JavaTokenType.IDENTIFIER)) return;
        while (builder.getTokenType() == JavaTokenType.DOT && builder.lookAhead(1) == JavaTokenType.IDENTIFIER) {
            advance(builder, 2);
        }
    }

    @NotNull
    private PsiBuilder.Marker parseIfStatement(PsiBuilder builder) {
        PsiBuilder.Marker ifStatementMarker = builder.mark();
        builder.advanceLexer();

        if (parseExprInParenth(builder)) {
            PsiBuilder.Marker thenStatementMarker = parseStatement(builder);
            if (thenStatementMarker == null) {
                error(builder, JavaPsiBundle.message("expected.statement"));
            }
            else if (expect(builder, JavaTokenType.ELSE_KEYWORD)) {
                PsiBuilder.Marker elseStatementMarker = parseStatement(builder);
                if (elseStatementMarker == null) {
                    error(builder, JavaPsiBundle.message("expected.statement"));
                }
            }
        }

        done(ifStatementMarker, myJavaElementTypeContainer.IF_STATEMENT, myWhiteSpaceAndCommentSetHolder);
        return ifStatementMarker;
    }

    @NotNull
    private PsiBuilder.Marker parseWhileStatement(PsiBuilder builder) {
        return parseExprInParenthWithBlock(builder, myJavaElementTypeContainer.WHILE_STATEMENT, false);
    }


    @Contract(pure = true)
    private boolean isRecordPatternInForEach(final PsiBuilder builder) {
        PsiBuilder.Marker patternStartMarker = myParser.getPatternParser().preParsePattern(builder, false);
        if (patternStartMarker == null) {
            return false;
        }
        if (builder.getTokenType() != JavaTokenType.LPARENTH) {
            patternStartMarker.rollbackTo();
            return false;
        }
        builder.advanceLexer();

        // we must distinguish a record pattern from method call in for (foo();;)
        int parenBalance = 1;
        while (true) {
            IElementType current = builder.getTokenType();
            if (current == null) {
                patternStartMarker.rollbackTo();
                return false;
            }
            if (current == JavaTokenType.LPARENTH) {
                parenBalance++;
            }
            if (current == JavaTokenType.RPARENTH) {
                parenBalance--;
                if (parenBalance == 0) {
                    break;
                }
            }
            builder.advanceLexer();
        }
        builder.advanceLexer();
        boolean isRecordPattern = builder.getTokenType() != JavaTokenType.SEMICOLON && builder.getTokenType() != JavaTokenType.DOT;
        patternStartMarker.rollbackTo();
        return isRecordPattern;
    }

    @NotNull
    private PsiBuilder.Marker parseForStatement(PsiBuilder builder) {
        PsiBuilder.Marker forStatementMarker = builder.mark();
        builder.advanceLexer();

        if (!expect(builder, JavaTokenType.LPARENTH)) {
            error(builder, JavaPsiBundle.message("expected.lparen"));
            done(forStatementMarker, myJavaElementTypeContainer.FOR_STATEMENT, myWhiteSpaceAndCommentSetHolder);
            return forStatementMarker;
        }

        if (isRecordPatternInForEach(builder)) {
            myParser.getPatternParser().parsePattern(builder);
            if (builder.getTokenType() == JavaTokenType.COLON) {
                return parseForEachFromColon(builder, forStatementMarker, myJavaElementTypeContainer.FOREACH_PATTERN_STATEMENT);
            }
            error(builder, JavaPsiBundle.message("expected.colon"));
            // recovery: just skip everything until ')'
            while (true) {
                IElementType tokenType = builder.getTokenType();
                if (tokenType == null) {
                    done(forStatementMarker, myJavaElementTypeContainer.FOREACH_PATTERN_STATEMENT, myWhiteSpaceAndCommentSetHolder);
                    return forStatementMarker;
                }
                if (tokenType == JavaTokenType.RPARENTH) {
                    return parserForEachFromRparenth(builder, forStatementMarker, myJavaElementTypeContainer.FOREACH_PATTERN_STATEMENT);
                }
                builder.advanceLexer();
            }
        }

        PsiBuilder.Marker afterParenthMarker = builder.mark();
        PsiBuilder.Marker parameterMarker = myParser.getDeclarationParser().parseParameter(builder, false, false, true);
        if (parameterMarker == null || exprType(parameterMarker) != myJavaElementTypeContainer.PARAMETER || builder.getTokenType() != JavaTokenType.COLON) {
            afterParenthMarker.rollbackTo();
            return parseForLoopFromInitializer(builder, forStatementMarker);
        }
        else {
            afterParenthMarker.drop();
            return parseForEachFromColon(builder, forStatementMarker, myJavaElementTypeContainer.FOREACH_STATEMENT);
        }
    }

    @NotNull
    private PsiBuilder.Marker parseForLoopFromInitializer(PsiBuilder builder, PsiBuilder.Marker statementMarker) {
        if (parseStatement(builder) == null) {
            error(builder, JavaPsiBundle.message("expected.statement"));
            if (!expect(builder, JavaTokenType.RPARENTH)) {
                done(statementMarker, myJavaElementTypeContainer.FOR_STATEMENT, myWhiteSpaceAndCommentSetHolder);
                return statementMarker;
            }
        }
        else {
            boolean missingSemicolon = false;
            if (getLastToken(builder) != JavaTokenType.SEMICOLON) {
                missingSemicolon = !expectOrError(builder, JavaTokenType.SEMICOLON, "expected.semicolon");
            }

            PsiBuilder.Marker expressionMarker = myParser.getExpressionParser().parse(builder);
            missingSemicolon &= expressionMarker == null;

            if (!expect(builder, JavaTokenType.SEMICOLON)) {
                if (!missingSemicolon) {
                    error(builder, JavaPsiBundle.message("expected.semicolon"));
                }
                if (!expect(builder, JavaTokenType.RPARENTH)) {
                    done(statementMarker, myJavaElementTypeContainer.FOR_STATEMENT, myWhiteSpaceAndCommentSetHolder);
                    return statementMarker;
                }
            }
            else {
                parseForUpdateExpressions(builder);
                if (!expect(builder, JavaTokenType.RPARENTH)) {
                    error(builder, JavaPsiBundle.message("expected.rparen"));
                    done(statementMarker, myJavaElementTypeContainer.FOR_STATEMENT, myWhiteSpaceAndCommentSetHolder);
                    return statementMarker;
                }
            }
        }

        PsiBuilder.Marker bodyStatementMarker = parseStatement(builder);
        if (bodyStatementMarker == null) {
            error(builder, JavaPsiBundle.message("expected.statement"));
        }

        done(statementMarker, myJavaElementTypeContainer.FOR_STATEMENT, myWhiteSpaceAndCommentSetHolder);
        return statementMarker;
    }

    private static IElementType getLastToken(PsiBuilder builder) {
        IElementType token;
        int offset = -1;
        while (BASIC_JAVA_COMMENT_OR_WHITESPACE_BIT_SET.contains((token = builder.rawLookup(offset)))) offset--;
        return token;
    }

    private void parseForUpdateExpressions(PsiBuilder builder) {
        PsiBuilder.Marker expressionMarker = myParser.getExpressionParser().parse(builder);
        if (expressionMarker == null) return;

        PsiBuilder.Marker expressionStatementMarker;
        if (builder.getTokenType() != JavaTokenType.COMMA) {
            expressionStatementMarker = expressionMarker.precede();
            done(expressionStatementMarker, myJavaElementTypeContainer.EXPRESSION_STATEMENT, myWhiteSpaceAndCommentSetHolder);
        }
        else {
            PsiBuilder.Marker expressionListMarker = expressionMarker.precede();
            expressionStatementMarker = expressionListMarker.precede();

            do {
                builder.advanceLexer();
                PsiBuilder.Marker nextExpressionMarker = myParser.getExpressionParser().parse(builder);
                if (nextExpressionMarker == null) {
                    error(builder, JavaPsiBundle.message("expected.expression"));
                }
            }
            while (builder.getTokenType() == JavaTokenType.COMMA);

            done(expressionListMarker, myJavaElementTypeContainer.EXPRESSION_LIST, myWhiteSpaceAndCommentSetHolder);
            done(expressionStatementMarker, myJavaElementTypeContainer.EXPRESSION_LIST_STATEMENT, myWhiteSpaceAndCommentSetHolder);
        }

        expressionStatementMarker.setCustomEdgeTokenBinders(null, WhitespacesBinders.DEFAULT_RIGHT_BINDER);
    }

    @NotNull
    private PsiBuilder.Marker parseForEachFromColon(PsiBuilder builder, PsiBuilder.Marker statementMarker, IElementType foreachStatement) {
        builder.advanceLexer();

        if (myParser.getExpressionParser().parse(builder) == null) {
            error(builder, JavaPsiBundle.message("expected.expression"));
        }

        return parserForEachFromRparenth(builder, statementMarker, foreachStatement);
    }

    private PsiBuilder.Marker parserForEachFromRparenth(PsiBuilder builder, PsiBuilder.Marker statementMarker, IElementType forEachType) {
        if (expectOrError(builder, JavaTokenType.RPARENTH, "expected.rparen") && parseStatement(builder) == null) {
            error(builder, JavaPsiBundle.message("expected.statement"));
        }

        done(statementMarker, forEachType, myWhiteSpaceAndCommentSetHolder);
        return statementMarker;
    }

    @NotNull
    private PsiBuilder.Marker parseDoWhileStatement(PsiBuilder builder) {
        PsiBuilder.Marker doWhileStatementMarker = builder.mark();
        builder.advanceLexer();

        PsiBuilder.Marker bodyMarker = parseStatement(builder);
        if (bodyMarker == null) {
            error(builder, JavaPsiBundle.message("expected.statement"));
        }
        else if (!expect(builder, JavaTokenType.WHILE_KEYWORD)) {
            error(builder, JavaPsiBundle.message("expected.while"));
        }
        else if (parseExprInParenth(builder)) {
            semicolon(builder);
        }

        done(doWhileStatementMarker, myJavaElementTypeContainer.DO_WHILE_STATEMENT, myWhiteSpaceAndCommentSetHolder);
        return doWhileStatementMarker;
    }

    @NotNull
    private PsiBuilder.Marker parseSwitchStatement(PsiBuilder builder) {
        return parseExprInParenthWithBlock(builder, myJavaElementTypeContainer.SWITCH_STATEMENT, true);
    }

    /**
     * @return marker and whether it contains expression inside
     */
    @NotNull
    @ApiStatus.Internal
    public Pair<PsiBuilder.@Nullable Marker, Boolean> parseCaseLabel(PsiBuilder builder) {
        if (builder.getTokenType() == JavaTokenType.DEFAULT_KEYWORD) {
            PsiBuilder.Marker defaultElementMarker = builder.mark();
            builder.advanceLexer();
            done(defaultElementMarker, myJavaElementTypeContainer.DEFAULT_CASE_LABEL_ELEMENT, myWhiteSpaceAndCommentSetHolder);
            return Pair.create(defaultElementMarker, false);
        }
        if (myParser.getPatternParser().isPattern(builder)) {
            PsiBuilder.Marker patternMarker = myParser.getPatternParser().parsePattern(builder);
            return Pair.create(patternMarker, false);
        }
        return Pair.create(myParser.getExpressionParser().parseAssignmentForbiddingLambda(builder), true);
    }

    private PsiBuilder.Marker parseSwitchLabelStatement(PsiBuilder builder) {
        PsiBuilder.Marker switchLabelStatementMarker = builder.mark();
        boolean isCase = builder.getTokenType() == JavaTokenType.CASE_KEYWORD;
        builder.advanceLexer();

        if (isCase) {
            boolean patternsAllowed = getLanguageLevel(builder).isAtLeast(LanguageLevel.JDK_17);
            PsiBuilder.Marker listMarker = builder.mark();
            do {
                Pair<PsiBuilder.Marker, Boolean> markerAndIsExpression = parseCaseLabel(builder);
                PsiBuilder.Marker caseLabelMarker = markerAndIsExpression.first;
                if (caseLabelMarker == null) {
                    error(builder, JavaPsiBundle.message(patternsAllowed ? "expected.case.label.element" : "expected.expression"));
                }
            }
            while (expect(builder, JavaTokenType.COMMA));
            done(listMarker, myJavaElementTypeContainer.CASE_LABEL_ELEMENT_LIST, myWhiteSpaceAndCommentSetHolder);
            parseGuard(builder);
        }

        if (expect(builder, JavaTokenType.ARROW)) {
            PsiBuilder.Marker expressionMarker;
            if (builder.getTokenType() == JavaTokenType.LBRACE) {
                PsiBuilder.Marker bodyMarker = builder.mark();
                parseCodeBlock(builder, true);
                bodyMarker.done(myJavaElementTypeContainer.BLOCK_STATEMENT);
                if (builder.getTokenType() == JavaTokenType.SEMICOLON) {
                    PsiBuilder.Marker semicolonMarker = builder.mark();
                    while (builder.getTokenType() == JavaTokenType.SEMICOLON) builder.advanceLexer();
                    semicolonMarker.error(JavaPsiBundle.message("expected.switch.label"));
                }
            }
            else if (builder.getTokenType() == JavaTokenType.THROW_KEYWORD) {
                parseThrowStatement(builder);
            }
            else if ((expressionMarker = myParser.getExpressionParser().parse(builder)) != null) {
                PsiBuilder.Marker bodyMarker = expressionMarker.precede();
                semicolon(builder);
                bodyMarker.done(myJavaElementTypeContainer.EXPRESSION_STATEMENT);
            }
            else {
                error(builder, JavaPsiBundle.message("expected.switch.rule"));
                expect(builder, JavaTokenType.SEMICOLON);
            }
            done(switchLabelStatementMarker, myJavaElementTypeContainer.SWITCH_LABELED_RULE, myWhiteSpaceAndCommentSetHolder);
        }
        else {
            expectOrError(builder, JavaTokenType.COLON, "expected.colon.or.arrow");
            done(switchLabelStatementMarker, myJavaElementTypeContainer.SWITCH_LABEL_STATEMENT, myWhiteSpaceAndCommentSetHolder);
        }

        return switchLabelStatementMarker;
    }

    private void parseGuard(PsiBuilder builder) {
        if (builder.getTokenType() == JavaTokenType.IDENTIFIER && PsiKeyword.WHEN.equals(builder.getTokenText())) {
            builder.remapCurrentToken(JavaTokenType.WHEN_KEYWORD);
            builder.advanceLexer();
            PsiBuilder.Marker guardingExpressionMarker = myParser.getExpressionParser().parseAssignmentForbiddingLambda(builder);
            if (guardingExpressionMarker == null) {
                error(builder, JavaPsiBundle.message("expected.expression"));
            }
        }
    }

    @NotNull
    private PsiBuilder.Marker parseBreakStatement(PsiBuilder builder) {
        PsiBuilder.Marker breakStatementMarker = builder.mark();
        builder.advanceLexer();
        expect(builder, JavaTokenType.IDENTIFIER);
        semicolon(builder);
        done(breakStatementMarker, myJavaElementTypeContainer.BREAK_STATEMENT, myWhiteSpaceAndCommentSetHolder);
        return breakStatementMarker;
    }

    @NotNull
    private PsiBuilder.Marker parseYieldStatement(PsiBuilder builder) {
        PsiBuilder.Marker yieldStatementMarker = builder.mark();
        builder.remapCurrentToken(JavaTokenType.YIELD_KEYWORD);
        builder.advanceLexer();

        if (myParser.getExpressionParser().parse(builder) == null) {
            error(builder, JavaPsiBundle.message("expected.expression"));
        }
        else {
            semicolon(builder);
        }

        done(yieldStatementMarker, myJavaElementTypeContainer.YIELD_STATEMENT, myWhiteSpaceAndCommentSetHolder);
        return yieldStatementMarker;
    }

    @NotNull
    private PsiBuilder.Marker parseContinueStatement(PsiBuilder builder) {
        PsiBuilder.Marker continueStatementMarker = builder.mark();
        builder.advanceLexer();
        expect(builder, JavaTokenType.IDENTIFIER);
        semicolon(builder);
        done(continueStatementMarker, myJavaElementTypeContainer.CONTINUE_STATEMENT, myWhiteSpaceAndCommentSetHolder);
        return continueStatementMarker;
    }

    @NotNull
    private PsiBuilder.Marker parseReturnStatement(PsiBuilder builder) {
        PsiBuilder.Marker returnStatementMarker = builder.mark();
        builder.advanceLexer();
        myParser.getExpressionParser().parse(builder);
        semicolon(builder);
        done(returnStatementMarker, myJavaElementTypeContainer.RETURN_STATEMENT, myWhiteSpaceAndCommentSetHolder);
        return returnStatementMarker;
    }

    @NotNull
    private PsiBuilder.Marker parseThrowStatement(PsiBuilder builder) {
        PsiBuilder.Marker throwStatementMarker = builder.mark();
        builder.advanceLexer();

        if (myParser.getExpressionParser().parse(builder) == null) {
            error(builder, JavaPsiBundle.message("expected.expression"));
        }
        else {
            semicolon(builder);
        }

        done(throwStatementMarker, myJavaElementTypeContainer.THROW_STATEMENT, myWhiteSpaceAndCommentSetHolder);
        return throwStatementMarker;
    }

    @NotNull
    private PsiBuilder.Marker parseSynchronizedStatement(PsiBuilder builder) {
        return parseExprInParenthWithBlock(builder, myJavaElementTypeContainer.SYNCHRONIZED_STATEMENT, true);
    }

    @NotNull
    private PsiBuilder.Marker parseTryStatement(PsiBuilder builder) {
        PsiBuilder.Marker tryStatementMarker = builder.mark();
        builder.advanceLexer();

        boolean hasResourceList = builder.getTokenType() == JavaTokenType.LPARENTH;
        if (hasResourceList) {
            myParser.getDeclarationParser().parseResourceList(builder);
        }

        PsiBuilder.Marker tryBlockMarker = parseCodeBlock(builder, true);
        if (tryBlockMarker == null) {
            error(builder, JavaPsiBundle.message("expected.lbrace"));
        }
        else if (!hasResourceList && !TRY_CLOSERS_SET.contains(builder.getTokenType())) {
            error(builder, JavaPsiBundle.message("expected.catch.or.finally"));
        }
        else {
            while (builder.getTokenType() == JavaTokenType.CATCH_KEYWORD) {
                if (!parseCatchBlock(builder)) break;
            }

            if (expect(builder, JavaTokenType.FINALLY_KEYWORD)) {
                PsiBuilder.Marker finallyBlockMarker = parseCodeBlock(builder, true);
                if (finallyBlockMarker == null) {
                    error(builder, JavaPsiBundle.message("expected.lbrace"));
                }
            }
        }

        done(tryStatementMarker, myJavaElementTypeContainer.TRY_STATEMENT, myWhiteSpaceAndCommentSetHolder);
        return tryStatementMarker;
    }

    public boolean parseCatchBlock(@NotNull PsiBuilder builder) {
        assert builder.getTokenType() == JavaTokenType.CATCH_KEYWORD : builder.getTokenType();
        PsiBuilder.Marker catchSectionMarker = builder.mark();
        builder.advanceLexer();

        if (!expect(builder, JavaTokenType.LPARENTH)) {
            error(builder, JavaPsiBundle.message("expected.lparen"));
            done(catchSectionMarker, myJavaElementTypeContainer.CATCH_SECTION, myWhiteSpaceAndCommentSetHolder);
            return false;
        }

        PsiBuilder.Marker parameterMarker = myParser.getDeclarationParser().parseParameter(builder, false, true, false);
        if (parameterMarker == null) {
            error(builder, JavaPsiBundle.message("expected.parameter"));
        }

        if (!expect(builder, JavaTokenType.RPARENTH)) {
            error(builder, JavaPsiBundle.message("expected.rparen"));
            done(catchSectionMarker, myJavaElementTypeContainer.CATCH_SECTION, myWhiteSpaceAndCommentSetHolder);
            return false;
        }

        PsiBuilder.Marker bodyMarker = parseCodeBlock(builder, true);
        if (bodyMarker == null) {
            error(builder, JavaPsiBundle.message("expected.lbrace"));
            done(catchSectionMarker, myJavaElementTypeContainer.CATCH_SECTION, myWhiteSpaceAndCommentSetHolder);
            return false;
        }

        done(catchSectionMarker, myJavaElementTypeContainer.CATCH_SECTION, myWhiteSpaceAndCommentSetHolder);
        return true;
    }

    @NotNull
    private PsiBuilder.Marker parseAssertStatement(PsiBuilder builder) {
        PsiBuilder.Marker assertStatementMarker = builder.mark();
        builder.advanceLexer();

        if (myParser.getExpressionParser().parse(builder) == null) {
            error(builder, JavaPsiBundle.message("expected.boolean.expression"));
        }
        else if (expect(builder, JavaTokenType.COLON) && myParser.getExpressionParser().parse(builder) == null) {
            error(builder, JavaPsiBundle.message("expected.expression"));
        }
        else {
            semicolon(builder);
        }

        done(assertStatementMarker, myJavaElementTypeContainer.ASSERT_STATEMENT, myWhiteSpaceAndCommentSetHolder);
        return assertStatementMarker;
    }

    @NotNull
    private PsiBuilder.Marker parseBlockStatement(PsiBuilder builder) {
        PsiBuilder.Marker blockStatementMarker = builder.mark();
        parseCodeBlock(builder, true);
        done(blockStatementMarker, myJavaElementTypeContainer.BLOCK_STATEMENT, myWhiteSpaceAndCommentSetHolder);
        return blockStatementMarker;
    }

    @NotNull
    public PsiBuilder.Marker parseExprInParenthWithBlock(@NotNull PsiBuilder builder, @NotNull IElementType type, boolean block) {
        PsiBuilder.Marker statementMarker = builder.mark();
        builder.advanceLexer();

        if (parseExprInParenth(builder)) {
            PsiBuilder.Marker bodyMarker = block ? parseCodeBlock(builder, true) : parseStatement(builder);
            if (bodyMarker == null) {
                error(builder, JavaPsiBundle.message(block ? "expected.lbrace" : "expected.statement"));
            }
        }

        done(statementMarker, type, myWhiteSpaceAndCommentSetHolder);
        return statementMarker;
    }

    private boolean parseExprInParenth(PsiBuilder builder) {
        if (!expect(builder, JavaTokenType.LPARENTH)) {
            error(builder, JavaPsiBundle.message("expected.lparen"));
            return false;
        }

        PsiBuilder.Marker beforeExpressionMarker = builder.mark();
        PsiBuilder.Marker expressionMarker = myParser.getExpressionParser().parse(builder);
        if (expressionMarker == null || builder.getTokenType() == JavaTokenType.SEMICOLON) {
            beforeExpressionMarker.rollbackTo();
            error(builder, JavaPsiBundle.message("expected.expression"));
            if (builder.getTokenType() != JavaTokenType.RPARENTH) {
                return false;
            }
        }
        else {
            beforeExpressionMarker.drop();
            if (builder.getTokenType() != JavaTokenType.RPARENTH) {
                error(builder, JavaPsiBundle.message("expected.rparen"));
                return false;
            }
        }

        builder.advanceLexer();
        return true;
    }
}