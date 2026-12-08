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

    private final BasicJavaParser basicJavaParser;
    private final AbstractBasicJavaElementTypeFactory.JavaElementTypeContainer javaElementTypeContainer;
    private final WhiteSpaceAndCommentSetHolder whiteSpaceAndCommentSetHolder = WhiteSpaceAndCommentSetHolder.INSTANCE;

    public BasicStatementParser(@NotNull BasicJavaParser javaParser) {
        this.basicJavaParser = javaParser;
        this.javaElementTypeContainer = javaParser.getJavaElementTypeFactory().getContainer();
    }

    @Nullable
    public PsiBuilder.Marker parseCodeBlock(@NotNull PsiBuilder psiBuilder) {
        return parseCodeBlock(psiBuilder, false);
    }

    @Nullable
    public PsiBuilder.Marker parseCodeBlock(@NotNull PsiBuilder psiBuilder, boolean isStatement) {
        if (psiBuilder.getTokenType() != JavaTokenType.LBRACE) return null;
        if (isStatement && isParseStatementCodeBlocksDeep(psiBuilder)) return parseCodeBlockDeep(psiBuilder, false);
        return parseBlockLazy(psiBuilder, JavaTokenType.LBRACE, JavaTokenType.RBRACE, javaElementTypeContainer.CODE_BLOCK);
    }

    @Nullable
    public PsiBuilder.Marker parseCodeBlockDeep(@NotNull PsiBuilder psiBuilder, boolean parseUntilEof) {
        if (psiBuilder.getTokenType() != JavaTokenType.LBRACE) return null;

        PsiBuilder.Marker codeBlockMarker = psiBuilder.mark();
        psiBuilder.advanceLexer();

        parseStatements(psiBuilder, parseUntilEof ? BraceMode.TILL_LAST : BraceMode.TILL_FIRST);

        boolean greedyBlock = !expectOrError(psiBuilder, JavaTokenType.RBRACE, "expected.rbrace");
        psiBuilder.getTokenType(); // eat spaces

        done(codeBlockMarker, javaElementTypeContainer.CODE_BLOCK, whiteSpaceAndCommentSetHolder);
        if (greedyBlock) {
            codeBlockMarker.setCustomEdgeTokenBinders(null, WhitespacesBinders.GREEDY_RIGHT_BINDER);
        }
        return codeBlockMarker;
    }

    public void parseStatements(@NotNull PsiBuilder psiBuilder) {
        parseStatements(psiBuilder, null);
    }

    private void parseStatements(PsiBuilder psiBuilder, @Nullable BraceMode braceMode) {
        while (psiBuilder.getTokenType() != null) {
            PsiBuilder.Marker statementMarker = parseStatement(psiBuilder);
            if (statementMarker != null) continue;

            IElementType currentTokenType = psiBuilder.getTokenType();
            if (currentTokenType == JavaTokenType.RBRACE &&
                    (braceMode == BraceMode.TILL_FIRST || braceMode == BraceMode.TILL_LAST && psiBuilder.lookAhead(1) == null)) {
                break;
            }

            PsiBuilder.Marker errorMarker = psiBuilder.mark();
            psiBuilder.advanceLexer();
            if (currentTokenType == JavaTokenType.ELSE_KEYWORD) {
                errorMarker.error(JavaPsiBundle.message("else.without.if"));
            }
            else if (currentTokenType == JavaTokenType.CATCH_KEYWORD) {
                errorMarker.error(JavaPsiBundle.message("catch.without.try"));
            }
            else if (currentTokenType == JavaTokenType.FINALLY_KEYWORD) {
                errorMarker.error(JavaPsiBundle.message("finally.without.try"));
            }
            else {
                errorMarker.error(JavaPsiBundle.message("unexpected.token"));
            }
        }
    }

    @Nullable
    public PsiBuilder.Marker parseStatement(@NotNull PsiBuilder psiBuilder) {
        IElementType currentTokenType = psiBuilder.getTokenType();
        if (currentTokenType == JavaTokenType.IF_KEYWORD) {
            return parseIfStatement(psiBuilder);
        }
        else if (currentTokenType == JavaTokenType.WHILE_KEYWORD) {
            return parseWhileStatement(psiBuilder);
        }
        else if (currentTokenType == JavaTokenType.FOR_KEYWORD) {
            return parseForStatement(psiBuilder);
        }
        else if (currentTokenType == JavaTokenType.DO_KEYWORD) {
            return parseDoWhileStatement(psiBuilder);
        }
        else if (currentTokenType == JavaTokenType.SWITCH_KEYWORD) {
            return parseSwitchStatement(psiBuilder);
        }
        else if (currentTokenType == JavaTokenType.CASE_KEYWORD || currentTokenType == JavaTokenType.DEFAULT_KEYWORD) {
            return parseSwitchLabelStatement(psiBuilder);
        }
        else if (currentTokenType == JavaTokenType.BREAK_KEYWORD) {
            return parseBreakStatement(psiBuilder);
        }
        else if (isStmtYieldToken(psiBuilder, currentTokenType)) {
            return parseYieldStatement(psiBuilder);
        }
        else if (currentTokenType == JavaTokenType.CONTINUE_KEYWORD) {
            return parseContinueStatement(psiBuilder);
        }
        else if (currentTokenType == JavaTokenType.RETURN_KEYWORD) {
            return parseReturnStatement(psiBuilder);
        }
        else if (currentTokenType == JavaTokenType.THROW_KEYWORD) {
            return parseThrowStatement(psiBuilder);
        }
        else if (currentTokenType == JavaTokenType.SYNCHRONIZED_KEYWORD) {
            return parseSynchronizedStatement(psiBuilder);
        }
        else if (currentTokenType == JavaTokenType.TRY_KEYWORD) {
            return parseTryStatement(psiBuilder);
        }
        else if (currentTokenType == JavaTokenType.ASSERT_KEYWORD) {
            return parseAssertStatement(psiBuilder);
        }
        else if (currentTokenType == JavaTokenType.LBRACE) {
            return parseBlockStatement(psiBuilder);
        }
        else if (currentTokenType instanceof ILazyParseableElementType) {
            psiBuilder.advanceLexer();
            return null;
        }
        else if (currentTokenType == JavaTokenType.SEMICOLON) {
            PsiBuilder.Marker emptyStatementMarker = psiBuilder.mark();
            psiBuilder.advanceLexer();
            done(emptyStatementMarker, javaElementTypeContainer.EMPTY_STATEMENT, whiteSpaceAndCommentSetHolder);
            return emptyStatementMarker;
        }
        else if (currentTokenType == JavaTokenType.IDENTIFIER || currentTokenType == JavaTokenType.AT) {
            PsiBuilder.Marker referencePositionMarker = psiBuilder.mark();
            boolean isNonSealed = BasicDeclarationParser.isNonSealedToken(psiBuilder, currentTokenType);
            basicJavaParser.getDeclarationParser().parseAnnotations(psiBuilder);
            skipQualifiedName(psiBuilder);
            IElementType suspectedLtToken = psiBuilder.getTokenType(), nextToken = psiBuilder.lookAhead(1);
            referencePositionMarker.rollbackTo();

            if (suspectedLtToken == JavaTokenType.LT || suspectedLtToken == JavaTokenType.DOT && nextToken == JavaTokenType.AT || isNonSealed) {
                PsiBuilder.Marker declarationStatementMarker = psiBuilder.mark();

                if (basicJavaParser.getDeclarationParser().parse(psiBuilder, BasicDeclarationParser.BaseContext.CODE_BLOCK) != null) {
                    done(declarationStatementMarker, javaElementTypeContainer.DECLARATION_STATEMENT, whiteSpaceAndCommentSetHolder);
                    return declarationStatementMarker;
                }

                BasicReferenceParser.TypeInfo typeInfo = basicJavaParser.getReferenceParser().parseTypeInfo(psiBuilder, 0);
                if (suspectedLtToken == JavaTokenType.LT && (typeInfo == null || !typeInfo.isParameterized)) {
                    declarationStatementMarker.rollbackTo();
                }
                else if (typeInfo == null || psiBuilder.getTokenType() != JavaTokenType.DOUBLE_COLON) {
                    error(psiBuilder, JavaPsiBundle.message("expected.identifier"));
                    if (typeInfo == null) psiBuilder.advanceLexer();
                    done(declarationStatementMarker, javaElementTypeContainer.DECLARATION_STATEMENT, whiteSpaceAndCommentSetHolder);
                    return declarationStatementMarker;
                }
                else {
                    declarationStatementMarker.rollbackTo();  // generic type followed by the double colon is a good candidate for being a constructor reference
                }
            }
        }

        PsiBuilder.Marker positionMarker = psiBuilder.mark();
        PsiBuilder.Marker expressionMarker = basicJavaParser.getExpressionParser().parse(psiBuilder);

        if (expressionMarker != null) {
            int expressionCount = 1;
            PsiBuilder.Marker expressionListMarker = expressionMarker.precede();
            PsiBuilder.Marker statementMarker = expressionListMarker.precede();
            while (psiBuilder.getTokenType() == JavaTokenType.COMMA) {
                PsiBuilder.Marker commaPositionMarker = psiBuilder.mark();
                psiBuilder.advanceLexer();
                PsiBuilder.Marker nextExpressionMarker = basicJavaParser.getExpressionParser().parse(psiBuilder);
                if (nextExpressionMarker == null) {
                    commaPositionMarker.rollbackTo();
                    break;
                }
                commaPositionMarker.drop();
                expressionCount++;
            }
            if (expressionCount > 1) {
                positionMarker.drop();
                done(expressionListMarker, javaElementTypeContainer.EXPRESSION_LIST, whiteSpaceAndCommentSetHolder);
                semicolon(psiBuilder);
                done(statementMarker, javaElementTypeContainer.EXPRESSION_LIST_STATEMENT, whiteSpaceAndCommentSetHolder);
                return statementMarker;
            }
            if (exprType(expressionMarker) != javaElementTypeContainer.REFERENCE_EXPRESSION) {
                drop(expressionListMarker, positionMarker);
                semicolon(psiBuilder);
                done(statementMarker, javaElementTypeContainer.EXPRESSION_STATEMENT, whiteSpaceAndCommentSetHolder);
                return statementMarker;
            }
            positionMarker.rollbackTo();
        }
        else {
            positionMarker.drop();
        }

        PsiBuilder.Marker declarationMarker = basicJavaParser.getDeclarationParser().parse(psiBuilder, BasicDeclarationParser.BaseContext.CODE_BLOCK);
        if (declarationMarker != null) {
            PsiBuilder.Marker statementMarker = declarationMarker.precede();
            done(statementMarker, javaElementTypeContainer.DECLARATION_STATEMENT, whiteSpaceAndCommentSetHolder);
            return statementMarker;
        }

        if (psiBuilder.getTokenType() == JavaTokenType.IDENTIFIER && psiBuilder.lookAhead(1) == JavaTokenType.COLON) {
            PsiBuilder.Marker labeledStatementMarker = psiBuilder.mark();
            advance(psiBuilder, 2);
            parseStatement(psiBuilder);
            done(labeledStatementMarker, javaElementTypeContainer.LABELED_STATEMENT, whiteSpaceAndCommentSetHolder);
            return labeledStatementMarker;
        }

        if (expressionMarker != null) {
            PsiBuilder.Marker statementMarker = psiBuilder.mark();
            basicJavaParser.getExpressionParser().parse(psiBuilder);
            semicolon(psiBuilder);
            done(statementMarker, javaElementTypeContainer.EXPRESSION_STATEMENT, whiteSpaceAndCommentSetHolder);
            return statementMarker;
        }

        return null;
    }

    private static boolean isStmtYieldToken(@NotNull PsiBuilder psiBuilder, IElementType tokenType) {
        if (!(tokenType == JavaTokenType.IDENTIFIER &&
                PsiKeyword.YIELD.equals(psiBuilder.getTokenText()) &&
                getLanguageLevel(psiBuilder).isAtLeast(LanguageLevel.JDK_14))) {
            return false;
        }
        // we prefer to parse it as yield stmt wherever possible (even in incomplete syntax)
        PsiBuilder.Marker maybeYieldStmtMarker = psiBuilder.mark();
        psiBuilder.advanceLexer();
        IElementType tokenAfterYield = psiBuilder.getTokenType();
        if (tokenAfterYield == null || YIELD_STMT_INDICATOR_TOKENS.contains(tokenAfterYield)) {
            maybeYieldStmtMarker.rollbackTo();
            return true;
        }
        if (JavaTokenType.PLUSPLUS.equals(tokenAfterYield) || JavaTokenType.MINUSMINUS.equals(tokenAfterYield)) {
            psiBuilder.advanceLexer();
            boolean isYieldStatement = !psiBuilder.getTokenType().equals(JavaTokenType.SEMICOLON);
            maybeYieldStmtMarker.rollbackTo();
            return isYieldStatement;
        }
        maybeYieldStmtMarker.rollbackTo();
        return false;
    }

    private static void skipQualifiedName(PsiBuilder psiBuilder) {
        if (!expect(psiBuilder, JavaTokenType.IDENTIFIER)) return;
        while (psiBuilder.getTokenType() == JavaTokenType.DOT && psiBuilder.lookAhead(1) == JavaTokenType.IDENTIFIER) {
            advance(psiBuilder, 2);
        }
    }

    @NotNull
    private PsiBuilder.Marker parseIfStatement(PsiBuilder psiBuilder) {
        PsiBuilder.Marker statementMarker = psiBuilder.mark();
        psiBuilder.advanceLexer();

        if (parseExprInParenth(psiBuilder)) {
            PsiBuilder.Marker thenStatementMarker = parseStatement(psiBuilder);
            if (thenStatementMarker == null) {
                error(psiBuilder, JavaPsiBundle.message("expected.statement"));
            }
            else if (expect(psiBuilder, JavaTokenType.ELSE_KEYWORD)) {
                PsiBuilder.Marker elseStatementMarker = parseStatement(psiBuilder);
                if (elseStatementMarker == null) {
                    error(psiBuilder, JavaPsiBundle.message("expected.statement"));
                }
            }
        }

        done(statementMarker, javaElementTypeContainer.IF_STATEMENT, whiteSpaceAndCommentSetHolder);
        return statementMarker;
    }

    @NotNull
    private PsiBuilder.Marker parseWhileStatement(PsiBuilder psiBuilder) {
        return parseExprInParenthWithBlock(psiBuilder, javaElementTypeContainer.WHILE_STATEMENT, false);
    }


    @Contract(pure = true)
    private boolean isRecordPatternInForEach(final PsiBuilder psiBuilder) {
        PsiBuilder.Marker patternStartMarker = basicJavaParser.getPatternParser().preParsePattern(psiBuilder, false);
        if (patternStartMarker == null) {
            return false;
        }
        if (psiBuilder.getTokenType() != JavaTokenType.LPARENTH) {
            patternStartMarker.rollbackTo();
            return false;
        }
        psiBuilder.advanceLexer();

        // we must distinguish a record pattern from method call in for (foo();;)
        int parenBalance = 1;
        while (true) {
            IElementType currentTokenType = psiBuilder.getTokenType();
            if (currentTokenType == null) {
                patternStartMarker.rollbackTo();
                return false;
            }
            if (currentTokenType == JavaTokenType.LPARENTH) {
                parenBalance++;
            }
            if (currentTokenType == JavaTokenType.RPARENTH) {
                parenBalance--;
                if (parenBalance == 0) {
                    break;
                }
            }
            psiBuilder.advanceLexer();
        }
        psiBuilder.advanceLexer();
        boolean isRecordPattern = psiBuilder.getTokenType() != JavaTokenType.SEMICOLON && psiBuilder.getTokenType() != JavaTokenType.DOT;
        patternStartMarker.rollbackTo();
        return isRecordPattern;
    }

    @NotNull
    private PsiBuilder.Marker parseForStatement(PsiBuilder psiBuilder) {
        PsiBuilder.Marker statementMarker = psiBuilder.mark();
        psiBuilder.advanceLexer();

        if (!expect(psiBuilder, JavaTokenType.LPARENTH)) {
            error(psiBuilder, JavaPsiBundle.message("expected.lparen"));
            done(statementMarker, javaElementTypeContainer.FOR_STATEMENT, whiteSpaceAndCommentSetHolder);
            return statementMarker;
        }

        if (isRecordPatternInForEach(psiBuilder)) {
            basicJavaParser.getPatternParser().parsePattern(psiBuilder);
            if (psiBuilder.getTokenType() == JavaTokenType.COLON) {
                return parseForEachFromColon(psiBuilder, statementMarker, javaElementTypeContainer.FOREACH_PATTERN_STATEMENT);
            }
            error(psiBuilder, JavaPsiBundle.message("expected.colon"));
            // recovery: just skip everything until ')'
            while (true) {
                IElementType currentTokenType = psiBuilder.getTokenType();
                if (currentTokenType == null) {
                    done(statementMarker, javaElementTypeContainer.FOREACH_PATTERN_STATEMENT, whiteSpaceAndCommentSetHolder);
                    return statementMarker;
                }
                if (currentTokenType == JavaTokenType.RPARENTH) {
                    return parserForEachFromRparenth(psiBuilder, statementMarker, javaElementTypeContainer.FOREACH_PATTERN_STATEMENT);
                }
                psiBuilder.advanceLexer();
            }
        }

        PsiBuilder.Marker afterParenthMarker = psiBuilder.mark();
        PsiBuilder.Marker parameterMarker = basicJavaParser.getDeclarationParser().parseParameter(psiBuilder, false, false, true);
        if (parameterMarker == null || exprType(parameterMarker) != javaElementTypeContainer.PARAMETER || psiBuilder.getTokenType() != JavaTokenType.COLON) {
            afterParenthMarker.rollbackTo();
            return parseForLoopFromInitializer(psiBuilder, statementMarker);
        }
        else {
            afterParenthMarker.drop();
            return parseForEachFromColon(psiBuilder, statementMarker, javaElementTypeContainer.FOREACH_STATEMENT);
        }
    }

    @NotNull
    private PsiBuilder.Marker parseForLoopFromInitializer(PsiBuilder psiBuilder, PsiBuilder.Marker statementMarker) {
        if (parseStatement(psiBuilder) == null) {
            error(psiBuilder, JavaPsiBundle.message("expected.statement"));
            if (!expect(psiBuilder, JavaTokenType.RPARENTH)) {
                done(statementMarker, javaElementTypeContainer.FOR_STATEMENT, whiteSpaceAndCommentSetHolder);
                return statementMarker;
            }
        }
        else {
            boolean missingSemicolon = false;
            if (getLastToken(psiBuilder) != JavaTokenType.SEMICOLON) {
                missingSemicolon = !expectOrError(psiBuilder, JavaTokenType.SEMICOLON, "expected.semicolon");
            }

            PsiBuilder.Marker expressionMarker = basicJavaParser.getExpressionParser().parse(psiBuilder);
            missingSemicolon &= expressionMarker == null;

            if (!expect(psiBuilder, JavaTokenType.SEMICOLON)) {
                if (!missingSemicolon) {
                    error(psiBuilder, JavaPsiBundle.message("expected.semicolon"));
                }
                if (!expect(psiBuilder, JavaTokenType.RPARENTH)) {
                    done(statementMarker, javaElementTypeContainer.FOR_STATEMENT, whiteSpaceAndCommentSetHolder);
                    return statementMarker;
                }
            }
            else {
                parseForUpdateExpressions(psiBuilder);
                if (!expect(psiBuilder, JavaTokenType.RPARENTH)) {
                    error(psiBuilder, JavaPsiBundle.message("expected.rparen"));
                    done(statementMarker, javaElementTypeContainer.FOR_STATEMENT, whiteSpaceAndCommentSetHolder);
                    return statementMarker;
                }
            }
        }

        PsiBuilder.Marker bodyStatementMarker = parseStatement(psiBuilder);
        if (bodyStatementMarker == null) {
            error(psiBuilder, JavaPsiBundle.message("expected.statement"));
        }

        done(statementMarker, javaElementTypeContainer.FOR_STATEMENT, whiteSpaceAndCommentSetHolder);
        return statementMarker;
    }

    private static IElementType getLastToken(PsiBuilder psiBuilder) {
        IElementType tokenType;
        int offset = -1;
        while (BASIC_JAVA_COMMENT_OR_WHITESPACE_BIT_SET.contains((tokenType = psiBuilder.rawLookup(offset)))) offset--;
        return tokenType;
    }

    private void parseForUpdateExpressions(PsiBuilder psiBuilder) {
        PsiBuilder.Marker expressionMarker = basicJavaParser.getExpressionParser().parse(psiBuilder);
        if (expressionMarker == null) return;

        PsiBuilder.Marker expressionStatementMarker;
        if (psiBuilder.getTokenType() != JavaTokenType.COMMA) {
            expressionStatementMarker = expressionMarker.precede();
            done(expressionStatementMarker, javaElementTypeContainer.EXPRESSION_STATEMENT, whiteSpaceAndCommentSetHolder);
        }
        else {
            PsiBuilder.Marker expressionListMarker = expressionMarker.precede();
            expressionStatementMarker = expressionListMarker.precede();

            do {
                psiBuilder.advanceLexer();
                PsiBuilder.Marker nextExpressionMarker = basicJavaParser.getExpressionParser().parse(psiBuilder);
                if (nextExpressionMarker == null) {
                    error(psiBuilder, JavaPsiBundle.message("expected.expression"));
                }
            }
            while (psiBuilder.getTokenType() == JavaTokenType.COMMA);

            done(expressionListMarker, javaElementTypeContainer.EXPRESSION_LIST, whiteSpaceAndCommentSetHolder);
            done(expressionStatementMarker, javaElementTypeContainer.EXPRESSION_LIST_STATEMENT, whiteSpaceAndCommentSetHolder);
        }

        expressionStatementMarker.setCustomEdgeTokenBinders(null, WhitespacesBinders.DEFAULT_RIGHT_BINDER);
    }

    @NotNull
    private PsiBuilder.Marker parseForEachFromColon(PsiBuilder psiBuilder, PsiBuilder.Marker statementMarker, IElementType foreachStatementType) {
        psiBuilder.advanceLexer();

        if (basicJavaParser.getExpressionParser().parse(psiBuilder) == null) {
            error(psiBuilder, JavaPsiBundle.message("expected.expression"));
        }

        return parserForEachFromRparenth(psiBuilder, statementMarker, foreachStatementType);
    }

    private PsiBuilder.Marker parserForEachFromRparenth(PsiBuilder psiBuilder, PsiBuilder.Marker statementMarker, IElementType forEachType) {
        if (expectOrError(psiBuilder, JavaTokenType.RPARENTH, "expected.rparen") && parseStatement(psiBuilder) == null) {
            error(psiBuilder, JavaPsiBundle.message("expected.statement"));
        }

        done(statementMarker, forEachType, whiteSpaceAndCommentSetHolder);
        return statementMarker;
    }

    @NotNull
    private PsiBuilder.Marker parseDoWhileStatement(PsiBuilder psiBuilder) {
        PsiBuilder.Marker statementMarker = psiBuilder.mark();
        psiBuilder.advanceLexer();

        PsiBuilder.Marker bodyMarker = parseStatement(psiBuilder);
        if (bodyMarker == null) {
            error(psiBuilder, JavaPsiBundle.message("expected.statement"));
        }
        else if (!expect(psiBuilder, JavaTokenType.WHILE_KEYWORD)) {
            error(psiBuilder, JavaPsiBundle.message("expected.while"));
        }
        else if (parseExprInParenth(psiBuilder)) {
            semicolon(psiBuilder);
        }

        done(statementMarker, javaElementTypeContainer.DO_WHILE_STATEMENT, whiteSpaceAndCommentSetHolder);
        return statementMarker;
    }

    @NotNull
    private PsiBuilder.Marker parseSwitchStatement(PsiBuilder psiBuilder) {
        return parseExprInParenthWithBlock(psiBuilder, javaElementTypeContainer.SWITCH_STATEMENT, true);
    }

    /**
     * @return marker and whether it contains expression inside
     */
    @NotNull
    @ApiStatus.Internal
    public Pair<PsiBuilder.@Nullable Marker, Boolean> parseCaseLabel(PsiBuilder psiBuilder) {
        if (psiBuilder.getTokenType() == JavaTokenType.DEFAULT_KEYWORD) {
            PsiBuilder.Marker defaultElementMarker = psiBuilder.mark();
            psiBuilder.advanceLexer();
            done(defaultElementMarker, javaElementTypeContainer.DEFAULT_CASE_LABEL_ELEMENT, whiteSpaceAndCommentSetHolder);
            return Pair.create(defaultElementMarker, false);
        }
        if (basicJavaParser.getPatternParser().isPattern(psiBuilder)) {
            PsiBuilder.Marker patternMarker = basicJavaParser.getPatternParser().parsePattern(psiBuilder);
            return Pair.create(patternMarker, false);
        }
        return Pair.create(basicJavaParser.getExpressionParser().parseAssignmentForbiddingLambda(psiBuilder), true);
    }

    private PsiBuilder.Marker parseSwitchLabelStatement(PsiBuilder psiBuilder) {
        PsiBuilder.Marker statementMarker = psiBuilder.mark();
        boolean isCase = psiBuilder.getTokenType() == JavaTokenType.CASE_KEYWORD;
        psiBuilder.advanceLexer();

        if (isCase) {
            boolean patternsAllowed = getLanguageLevel(psiBuilder).isAtLeast(LanguageLevel.JDK_17);
            PsiBuilder.Marker listMarker = psiBuilder.mark();
            do {
                Pair<PsiBuilder.Marker, Boolean> markerAndIsExpression = parseCaseLabel(psiBuilder);
                PsiBuilder.Marker caseLabelMarker = markerAndIsExpression.first;
                if (caseLabelMarker == null) {
                    error(psiBuilder, JavaPsiBundle.message(patternsAllowed ? "expected.case.label.element" : "expected.expression"));
                }
            }
            while (expect(psiBuilder, JavaTokenType.COMMA));
            done(listMarker, javaElementTypeContainer.CASE_LABEL_ELEMENT_LIST, whiteSpaceAndCommentSetHolder);
            parseGuard(psiBuilder);
        }

        if (expect(psiBuilder, JavaTokenType.ARROW)) {
            PsiBuilder.Marker expressionMarker;
            if (psiBuilder.getTokenType() == JavaTokenType.LBRACE) {
                PsiBuilder.Marker bodyMarker = psiBuilder.mark();
                parseCodeBlock(psiBuilder, true);
                bodyMarker.done(javaElementTypeContainer.BLOCK_STATEMENT);
                if (psiBuilder.getTokenType() == JavaTokenType.SEMICOLON) {
                    PsiBuilder.Marker semicolonMarker = psiBuilder.mark();
                    while (psiBuilder.getTokenType() == JavaTokenType.SEMICOLON) psiBuilder.advanceLexer();
                    semicolonMarker.error(JavaPsiBundle.message("expected.switch.label"));
                }
            }
            else if (psiBuilder.getTokenType() == JavaTokenType.THROW_KEYWORD) {
                parseThrowStatement(psiBuilder);
            }
            else if ((expressionMarker = basicJavaParser.getExpressionParser().parse(psiBuilder)) != null) {
                PsiBuilder.Marker bodyMarker = expressionMarker.precede();
                semicolon(psiBuilder);
                bodyMarker.done(javaElementTypeContainer.EXPRESSION_STATEMENT);
            }
            else {
                error(psiBuilder, JavaPsiBundle.message("expected.switch.rule"));
                expect(psiBuilder, JavaTokenType.SEMICOLON);
            }
            done(statementMarker, javaElementTypeContainer.SWITCH_LABELED_RULE, whiteSpaceAndCommentSetHolder);
        }
        else {
            expectOrError(psiBuilder, JavaTokenType.COLON, "expected.colon.or.arrow");
            done(statementMarker, javaElementTypeContainer.SWITCH_LABEL_STATEMENT, whiteSpaceAndCommentSetHolder);
        }

        return statementMarker;
    }

    private void parseGuard(PsiBuilder psiBuilder) {
        if (psiBuilder.getTokenType() == JavaTokenType.IDENTIFIER && PsiKeyword.WHEN.equals(psiBuilder.getTokenText())) {
            psiBuilder.remapCurrentToken(JavaTokenType.WHEN_KEYWORD);
            psiBuilder.advanceLexer();
            PsiBuilder.Marker guardingExpressionMarker = basicJavaParser.getExpressionParser().parseAssignmentForbiddingLambda(psiBuilder);
            if (guardingExpressionMarker == null) {
                error(psiBuilder, JavaPsiBundle.message("expected.expression"));
            }
        }
    }

    @NotNull
    private PsiBuilder.Marker parseBreakStatement(PsiBuilder psiBuilder) {
        PsiBuilder.Marker statementMarker = psiBuilder.mark();
        psiBuilder.advanceLexer();
        expect(psiBuilder, JavaTokenType.IDENTIFIER);
        semicolon(psiBuilder);
        done(statementMarker, javaElementTypeContainer.BREAK_STATEMENT, whiteSpaceAndCommentSetHolder);
        return statementMarker;
    }

    @NotNull
    private PsiBuilder.Marker parseYieldStatement(PsiBuilder psiBuilder) {
        PsiBuilder.Marker statementMarker = psiBuilder.mark();
        psiBuilder.remapCurrentToken(JavaTokenType.YIELD_KEYWORD);
        psiBuilder.advanceLexer();

        if (basicJavaParser.getExpressionParser().parse(psiBuilder) == null) {
            error(psiBuilder, JavaPsiBundle.message("expected.expression"));
        }
        else {
            semicolon(psiBuilder);
        }

        done(statementMarker, javaElementTypeContainer.YIELD_STATEMENT, whiteSpaceAndCommentSetHolder);
        return statementMarker;
    }

    @NotNull
    private PsiBuilder.Marker parseContinueStatement(PsiBuilder psiBuilder) {
        PsiBuilder.Marker statementMarker = psiBuilder.mark();
        psiBuilder.advanceLexer();
        expect(psiBuilder, JavaTokenType.IDENTIFIER);
        semicolon(psiBuilder);
        done(statementMarker, javaElementTypeContainer.CONTINUE_STATEMENT, whiteSpaceAndCommentSetHolder);
        return statementMarker;
    }

    @NotNull
    private PsiBuilder.Marker parseReturnStatement(PsiBuilder psiBuilder) {
        PsiBuilder.Marker statementMarker = psiBuilder.mark();
        psiBuilder.advanceLexer();
        basicJavaParser.getExpressionParser().parse(psiBuilder);
        semicolon(psiBuilder);
        done(statementMarker, javaElementTypeContainer.RETURN_STATEMENT, whiteSpaceAndCommentSetHolder);
        return statementMarker;
    }

    @NotNull
    private PsiBuilder.Marker parseThrowStatement(PsiBuilder psiBuilder) {
        PsiBuilder.Marker statementMarker = psiBuilder.mark();
        psiBuilder.advanceLexer();

        if (basicJavaParser.getExpressionParser().parse(psiBuilder) == null) {
            error(psiBuilder, JavaPsiBundle.message("expected.expression"));
        }
        else {
            semicolon(psiBuilder);
        }

        done(statementMarker, javaElementTypeContainer.THROW_STATEMENT, whiteSpaceAndCommentSetHolder);
        return statementMarker;
    }

    @NotNull
    private PsiBuilder.Marker parseSynchronizedStatement(PsiBuilder psiBuilder) {
        return parseExprInParenthWithBlock(psiBuilder, javaElementTypeContainer.SYNCHRONIZED_STATEMENT, true);
    }

    @NotNull
    private PsiBuilder.Marker parseTryStatement(PsiBuilder psiBuilder) {
        PsiBuilder.Marker statementMarker = psiBuilder.mark();
        psiBuilder.advanceLexer();

        boolean hasResourceList = psiBuilder.getTokenType() == JavaTokenType.LPARENTH;
        if (hasResourceList) {
            basicJavaParser.getDeclarationParser().parseResourceList(psiBuilder);
        }

        PsiBuilder.Marker tryBlockMarker = parseCodeBlock(psiBuilder, true);
        if (tryBlockMarker == null) {
            error(psiBuilder, JavaPsiBundle.message("expected.lbrace"));
        }
        else if (!hasResourceList && !TRY_CLOSERS_SET.contains(psiBuilder.getTokenType())) {
            error(psiBuilder, JavaPsiBundle.message("expected.catch.or.finally"));
        }
        else {
            while (psiBuilder.getTokenType() == JavaTokenType.CATCH_KEYWORD) {
                if (!parseCatchBlock(psiBuilder)) break;
            }

            if (expect(psiBuilder, JavaTokenType.FINALLY_KEYWORD)) {
                PsiBuilder.Marker finallyBlockMarker = parseCodeBlock(psiBuilder, true);
                if (finallyBlockMarker == null) {
                    error(psiBuilder, JavaPsiBundle.message("expected.lbrace"));
                }
            }
        }

        done(statementMarker, javaElementTypeContainer.TRY_STATEMENT, whiteSpaceAndCommentSetHolder);
        return statementMarker;
    }

    public boolean parseCatchBlock(@NotNull PsiBuilder psiBuilder) {
        assert psiBuilder.getTokenType() == JavaTokenType.CATCH_KEYWORD : psiBuilder.getTokenType();
        PsiBuilder.Marker sectionMarker = psiBuilder.mark();
        psiBuilder.advanceLexer();

        if (!expect(psiBuilder, JavaTokenType.LPARENTH)) {
            error(psiBuilder, JavaPsiBundle.message("expected.lparen"));
            done(sectionMarker, javaElementTypeContainer.CATCH_SECTION, whiteSpaceAndCommentSetHolder);
            return false;
        }

        PsiBuilder.Marker parameterMarker = basicJavaParser.getDeclarationParser().parseParameter(psiBuilder, false, true, false);
        if (parameterMarker == null) {
            error(psiBuilder, JavaPsiBundle.message("expected.parameter"));
        }

        if (!expect(psiBuilder, JavaTokenType.RPARENTH)) {
            error(psiBuilder, JavaPsiBundle.message("expected.rparen"));
            done(sectionMarker, javaElementTypeContainer.CATCH_SECTION, whiteSpaceAndCommentSetHolder);
            return false;
        }

        PsiBuilder.Marker bodyMarker = parseCodeBlock(psiBuilder, true);
        if (bodyMarker == null) {
            error(psiBuilder, JavaPsiBundle.message("expected.lbrace"));
            done(sectionMarker, javaElementTypeContainer.CATCH_SECTION, whiteSpaceAndCommentSetHolder);
            return false;
        }

        done(sectionMarker, javaElementTypeContainer.CATCH_SECTION, whiteSpaceAndCommentSetHolder);
        return true;
    }

    @NotNull
    private PsiBuilder.Marker parseAssertStatement(PsiBuilder psiBuilder) {
        PsiBuilder.Marker statementMarker = psiBuilder.mark();
        psiBuilder.advanceLexer();

        if (basicJavaParser.getExpressionParser().parse(psiBuilder) == null) {
            error(psiBuilder, JavaPsiBundle.message("expected.boolean.expression"));
        }
        else if (expect(psiBuilder, JavaTokenType.COLON) && basicJavaParser.getExpressionParser().parse(psiBuilder) == null) {
            error(psiBuilder, JavaPsiBundle.message("expected.expression"));
        }
        else {
            semicolon(psiBuilder);
        }

        done(statementMarker, javaElementTypeContainer.ASSERT_STATEMENT, whiteSpaceAndCommentSetHolder);
        return statementMarker;
    }

    @NotNull
    private PsiBuilder.Marker parseBlockStatement(PsiBuilder psiBuilder) {
        PsiBuilder.Marker statementMarker = psiBuilder.mark();
        parseCodeBlock(psiBuilder, true);
        done(statementMarker, javaElementTypeContainer.BLOCK_STATEMENT, whiteSpaceAndCommentSetHolder);
        return statementMarker;
    }

    @NotNull
    public PsiBuilder.Marker parseExprInParenthWithBlock(@NotNull PsiBuilder psiBuilder, @NotNull IElementType elementType, boolean isBlock) {
        PsiBuilder.Marker statementMarker = psiBuilder.mark();
        psiBuilder.advanceLexer();

        if (parseExprInParenth(psiBuilder)) {
            PsiBuilder.Marker bodyMarker = isBlock ? parseCodeBlock(psiBuilder, true) : parseStatement(psiBuilder);
            if (bodyMarker == null) {
                error(psiBuilder, JavaPsiBundle.message(isBlock ? "expected.lbrace" : "expected.statement"));
            }
        }

        done(statementMarker, elementType, whiteSpaceAndCommentSetHolder);
        return statementMarker;
    }

    private boolean parseExprInParenth(PsiBuilder psiBuilder) {
        if (!expect(psiBuilder, JavaTokenType.LPARENTH)) {
            error(psiBuilder, JavaPsiBundle.message("expected.lparen"));
            return false;
        }

        PsiBuilder.Marker beforeExprMarker = psiBuilder.mark();
        PsiBuilder.Marker expressionMarker = basicJavaParser.getExpressionParser().parse(psiBuilder);
        if (expressionMarker == null || psiBuilder.getTokenType() == JavaTokenType.SEMICOLON) {
            beforeExprMarker.rollbackTo();
            error(psiBuilder, JavaPsiBundle.message("expected.expression"));
            if (psiBuilder.getTokenType() != JavaTokenType.RPARENTH) {
                return false;
            }
        }
        else {
            beforeExprMarker.drop();
            if (psiBuilder.getTokenType() != JavaTokenType.RPARENTH) {
                error(psiBuilder, JavaPsiBundle.message("expected.rparen"));
                return false;
            }
        }

        psiBuilder.advanceLexer();
        return true;
    }
}