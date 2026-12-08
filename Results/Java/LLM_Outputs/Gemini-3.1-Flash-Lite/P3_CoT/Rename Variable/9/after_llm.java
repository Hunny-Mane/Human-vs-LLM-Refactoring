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

        boolean isGreedyBlock = !expectOrError(builder, JavaTokenType.RBRACE, "expected.rbrace");
        builder.getTokenType(); 

        done(codeBlockMarker, myJavaElementTypeContainer.CODE_BLOCK, myWhiteSpaceAndCommentSetHolder);
        if (isGreedyBlock) {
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

            IElementType currentToken = builder.getTokenType();
            if (currentToken == JavaTokenType.RBRACE &&
                    (braceMode == BraceMode.TILL_FIRST || braceMode == BraceMode.TILL_LAST && builder.lookAhead(1) == null)) {
                break;
            }

            PsiBuilder.Marker errorMarker = builder.mark();
            builder.advanceLexer();
            if (currentToken == JavaTokenType.ELSE_KEYWORD) {
                errorMarker.error(JavaPsiBundle.message("else.without.if"));
            }
            else if (currentToken == JavaTokenType.CATCH_KEYWORD) {
                errorMarker.error(JavaPsiBundle.message("catch.without.try"));
            }
            else if (currentToken == JavaTokenType.FINALLY_KEYWORD) {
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
        if (tokenType == JavaTokenType.IF_KEYWORD) return parseIfStatement(builder);
        if (tokenType == JavaTokenType.WHILE_KEYWORD) return parseWhileStatement(builder);
        if (tokenType == JavaTokenType.FOR_KEYWORD) return parseForStatement(builder);
        if (tokenType == JavaTokenType.DO_KEYWORD) return parseDoWhileStatement(builder);
        if (tokenType == JavaTokenType.SWITCH_KEYWORD) return parseSwitchStatement(builder);
        if (tokenType == JavaTokenType.CASE_KEYWORD || tokenType == JavaTokenType.DEFAULT_KEYWORD) return parseSwitchLabelStatement(builder);
        if (tokenType == JavaTokenType.BREAK_KEYWORD) return parseBreakStatement(builder);
        if (isStmtYieldToken(builder, tokenType)) return parseYieldStatement(builder);
        if (tokenType == JavaTokenType.CONTINUE_KEYWORD) return parseContinueStatement(builder);
        if (tokenType == JavaTokenType.RETURN_KEYWORD) return parseReturnStatement(builder);
        if (tokenType == JavaTokenType.THROW_KEYWORD) return parseThrowStatement(builder);
        if (tokenType == JavaTokenType.SYNCHRONIZED_KEYWORD) return parseSynchronizedStatement(builder);
        if (tokenType == JavaTokenType.TRY_KEYWORD) return parseTryStatement(builder);
        if (tokenType == JavaTokenType.ASSERT_KEYWORD) return parseAssertStatement(builder);
        if (tokenType == JavaTokenType.LBRACE) return parseBlockStatement(builder);
        
        if (tokenType instanceof ILazyParseableElementType) {
            builder.advanceLexer();
            return null;
        }
        
        if (tokenType == JavaTokenType.SEMICOLON) {
            PsiBuilder.Marker emptyStmtMarker = builder.mark();
            builder.advanceLexer();
            done(emptyStmtMarker, myJavaElementTypeContainer.EMPTY_STATEMENT, myWhiteSpaceAndCommentSetHolder);
            return emptyStmtMarker;
        }
        
        if (tokenType == JavaTokenType.IDENTIFIER || tokenType == JavaTokenType.AT) {
            PsiBuilder.Marker referenceMarker = builder.mark();
            boolean isNonSealed = BasicDeclarationParser.isNonSealedToken(builder, tokenType);
            myParser.getDeclarationParser().parseAnnotations(builder);
            skipQualifiedName(builder);
            IElementType suspectedLT = builder.getTokenType(), next = builder.lookAhead(1);
            referenceMarker.rollbackTo();

            if (suspectedLT == JavaTokenType.LT || suspectedLT == JavaTokenType.DOT && next == JavaTokenType.AT || isNonSealed) {
                PsiBuilder.Marker declarationMarker = builder.mark();

                if (myParser.getDeclarationParser().parse(builder, BasicDeclarationParser.BaseContext.CODE_BLOCK) != null) {
                    done(declarationMarker, myJavaElementTypeContainer.DECLARATION_STATEMENT, myWhiteSpaceAndCommentSetHolder);
                    return declarationMarker;
                }

                BasicReferenceParser.TypeInfo typeInfo = myParser.getReferenceParser().parseTypeInfo(builder, 0);
                if (suspectedLT == JavaTokenType.LT && (typeInfo == null || !typeInfo.isParameterized)) {
                    declarationMarker.rollbackTo();
                }
                else if (typeInfo == null || builder.getTokenType() != JavaTokenType.DOUBLE_COLON) {
                    error(builder, JavaPsiBundle.message("expected.identifier"));
                    if (typeInfo == null) builder.advanceLexer();
                    done(declarationMarker, myJavaElementTypeContainer.DECLARATION_STATEMENT, myWhiteSpaceAndCommentSetHolder);
                    return declarationMarker;
                }
                else {
                    declarationMarker.rollbackTo();
                }
            }
        }

        PsiBuilder.Marker startMarker = builder.mark();
        PsiBuilder.Marker expressionMarker = myParser.getExpressionParser().parse(builder);

        if (expressionMarker != null) {
            int expressionCount = 1;
            PsiBuilder.Marker listMarker = expressionMarker.precede();
            PsiBuilder.Marker statementMarker = listMarker.precede();
            while (builder.getTokenType() == JavaTokenType.COMMA) {
                PsiBuilder.Marker commaMarker = builder.mark();
                builder.advanceLexer();
                PsiBuilder.Marker nextExpression = myParser.getExpressionParser().parse(builder);
                if (nextExpression == null) {
                    commaMarker.rollbackTo();
                    break;
                }
                commaMarker.drop();
                expressionCount++;
            }
            if (expressionCount > 1) {
                startMarker.drop();
                done(listMarker, myJavaElementTypeContainer.EXPRESSION_LIST, myWhiteSpaceAndCommentSetHolder);
                semicolon(builder);
                done(statementMarker, myJavaElementTypeContainer.EXPRESSION_LIST_STATEMENT, myWhiteSpaceAndCommentSetHolder);
                return statementMarker;
            }
            if (exprType(expressionMarker) != myJavaElementTypeContainer.REFERENCE_EXPRESSION) {
                drop(listMarker, startMarker);
                semicolon(builder);
                done(statementMarker, myJavaElementTypeContainer.EXPRESSION_STATEMENT, myWhiteSpaceAndCommentSetHolder);
                return statementMarker;
            }
            startMarker.rollbackTo();
        }
        else {
            startMarker.drop();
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

    // ... (Remaining methods follow the same renaming logic for markers and variables)
}