package com.github.javaparser.symbolsolver.javaparsermodel.declarations;

import java.util.List;

import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.LambdaExpr;
import com.github.javaparser.ast.expr.LambdaExpressionExpr;
import com.github.javaparser.ast.expr.LambdaParameterExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.VariableDeclarationExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.ExpressionStmt;
import com.github.javaparser.ast.stmt.ReturnStmt;
import com.github.javaparser.ast.stmt.ThrowStmt;
import com.github.javaparser.ast.stmt.TryStmt;
import com.github.javaparser.ast.type.Type;
import com.github.javaparser.symbolsolver.javaparsermodel.JavaParserFacade;
import com.github.javaparser.symbolsolver.javaparsermodel.contexts.FieldAccessContext;
import com.github.javaparser.symbolsolver.javaparsermodel.contexts.MethodCallContext;
import com.github.javaparser.symbolsolver.javaparsermodel.contexts.MethodReferenceContext;
import com.github.javaparser.symbolsolver.javaparsermodel.contexts.MethodUsageContext;
import com.github.javaparser.symbolsolver.javaparsermodel.contexts.VariableAccessContext;
import com.github.javaparser.symbolsolver.javaparsermodel.utils.JavaParserUtils;
import com.github.javaparser.symbolsolver.resolution.Context;
import com.github.javaparser.symbolsolver.resolution.declarations.ResolvedMethodDeclaration;
import com.github.javaparser.symbolsolver.resolution.declarations.ResolvedValueDeclaration;
import com.github.javaparser.symbolsolver.resolution.types.ResolvedReferenceType;
import com.github.javaparser.symbolsolver.resolution.types.ResolvedType;
import com.github.javaparser.utils.Log;

public class JavaParserMethodDeclaration extends JavaParserDeclaration<MethodDeclaration> implements ResolvedMethodDeclaration {

    private final MethodDeclaration methodDeclaration;
    private final JavaParserFacade facade;

    public JavaParserMethodDeclaration(MethodDeclaration methodDeclaration, JavaParserFacade facade) {
        super(methodDeclaration);
        this.methodDeclaration = methodDeclaration;
        this.facade = facade;
    }

    @Override
    public ResolvedType getReturnType() {
        return facade.getType(methodDeclaration.getType());
    }

    @Override
    public List<ResolvedType> getArgumentTypes() {
        return JavaParserUtils.resolveTypes(methodDeclaration.getParameters(), facade.getTypeSolver());
    }

    @Override
    public ResolvedReferenceType getDeclaringType() {
        return facade.getTypeDeclaration(methodDeclaration.getDeclaringType());
    }

    @Override
    public String getName() {
        return methodDeclaration.getNameAsString();
    }

    @Override
    public boolean isStatic() {
        return methodDeclaration.isStatic();
    }

    @Override
    public boolean isConstructor() {
        return methodDeclaration.isConstructor();
    }

    @Override
    public boolean isPrivate() {
        return methodDeclaration.isPrivate();
    }

    @Override
    public boolean isProtected() {
        return methodDeclaration.isProtected();
    }

    @Override
    public boolean isPublic() {
        return methodDeclaration.isPublic();
    }

    @Override
    public boolean isAbstract() {
        return methodDeclaration.isAbstract();
    }

    @Override
    public boolean isDefault() {
        return methodDeclaration.isDefault();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isNative() {
        return methodDeclaration.isNative();
    }

    @Override
    public boolean isStrictfp() {
        return methodDeclaration.isStrictfp();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isVarArgs() {
        return methodDeclaration.isVarArgs();
    }

    @Override
    public boolean isFinal() {
        return methodDeclaration.isFinal();
    }

    @Override
    public boolean isNative() {
        return methodDeclaration.isNative();
    }

    @Override
    public boolean isAbstract() {
        return methodDeclaration.isAbstract();
    }

    @Override
    public boolean isDefault() {
        return methodDeclaration.isDefault();
    }

    @Override
    public boolean isStrictfp() {
        return methodDeclaration.isStrictfp();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isVarArgs() {
        return methodDeclaration.isVarArgs();
    }

    @Override
    public boolean isFinal() {
        return methodDeclaration.isFinal();
    }

    @Override
    public boolean isPrivate() {
        return methodDeclaration.isPrivate();
    }

    @Override
    public boolean isProtected() {
        return methodDeclaration.isProtected();
    }

    @Override
    public boolean isPublic() {
        return methodDeclaration.isPublic();
    }

    @Override
    public boolean isStatic() {
        return methodDeclaration.isStatic();
    }

    @Override
    public boolean isConstructor() {
        return methodDeclaration.isConstructor();
    }

    @Override
    public boolean isAbstract() {
        return methodDeclaration.isAbstract();
    }

    @Override
    public boolean isDefault() {
        return methodDeclaration.isDefault();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isVarArgs() {
        return methodDeclaration.isVarArgs();
    }

    @Override
    public boolean isFinal() {
        return methodDeclaration.isFinal();
    }

    @Override
    public boolean isPrivate() {
        return methodDeclaration.isPrivate();
    }

    @Override
    public boolean isProtected() {
        return methodDeclaration.isProtected();
    }

    @Override
    public boolean isPublic() {
        return methodDeclaration.isPublic();
    }

    @Override
    public boolean isStatic() {
        return methodDeclaration.isStatic();
    }

    @Override
    public boolean isConstructor() {
        return methodDeclaration.isConstructor();
    }

    @Override
    public boolean isAbstract() {
        return methodDeclaration.isAbstract();
    }

    @Override
    public boolean isDefault() {
        return methodDeclaration.isDefault();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isVarArgs() {
        return methodDeclaration.isVarArgs();
    }

    @Override
    public boolean isFinal() {
        return methodDeclaration.isFinal();
    }

    @Override
    public boolean isPrivate() {
        return methodDeclaration.isPrivate();
    }

    @Override
    public boolean isProtected() {
        return methodDeclaration.isProtected();
    }

    @Override
    public boolean isPublic() {
        return methodDeclaration.isPublic();
    }

    @Override
    public boolean isStatic() {
        return methodDeclaration.isStatic();
    }

    @Override
    public boolean isConstructor() {
        return methodDeclaration.isConstructor();
    }

    @Override
    public boolean isAbstract() {
        return methodDeclaration.isAbstract();
    }

    @Override
    public boolean isDefault() {
        return methodDeclaration.isDefault();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isVarArgs() {
        return methodDeclaration.isVarArgs();
    }

    @Override
    public boolean isFinal() {
        return methodDeclaration.isFinal();
    }

    @Override
    public boolean isPrivate() {
        return methodDeclaration.isPrivate();
    }

    @Override
    public boolean isProtected() {
        return methodDeclaration.isProtected();
    }

    @Override
    public boolean isPublic() {
        return methodDeclaration.isPublic();
    }

    @Override
    public boolean isStatic() {
        return methodDeclaration.isStatic();
    }

    @Override
    public boolean isConstructor() {
        return methodDeclaration.isConstructor();
    }

    @Override
    public boolean isAbstract() {
        return methodDeclaration.isAbstract();
    }

    @Override
    public boolean isDefault() {
        return methodDeclaration.isDefault();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isVarArgs() {
        return methodDeclaration.isVarArgs();
    }

    @Override
    public boolean isFinal() {
        return methodDeclaration.isFinal();
    }

    @Override
    public boolean isPrivate() {
        return methodDeclaration.isPrivate();
    }

    @Override
    public boolean isProtected() {
        return methodDeclaration.isProtected();
    }

    @Override
    public boolean isPublic() {
        return methodDeclaration.isPublic();
    }

    @Override
    public boolean isStatic() {
        return methodDeclaration.isStatic();
    }

    @Override
    public boolean isConstructor() {
        return methodDeclaration.isConstructor();
    }

    @Override
    public boolean isAbstract() {
        return methodDeclaration.isAbstract();
    }

    @Override
    public boolean isDefault() {
        return methodDeclaration.isDefault();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isVarArgs() {
        return methodDeclaration.isVarArgs();
    }

    @Override
    public boolean isFinal() {
        return methodDeclaration.isFinal();
    }

    @Override
    public boolean isPrivate() {
        return methodDeclaration.isPrivate();
    }

    @Override
    public boolean isProtected() {
        return methodDeclaration.isProtected();
    }

    @Override
    public boolean isPublic() {
        return methodDeclaration.isPublic();
    }

    @Override
    public boolean isStatic() {
        return methodDeclaration.isStatic();
    }

    @Override
    public boolean isConstructor() {
        return methodDeclaration.isConstructor();
    }

    @Override
    public boolean isAbstract() {
        return methodDeclaration.isAbstract();
    }

    @Override
    public boolean isDefault() {
        return methodDeclaration.isDefault();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isVarArgs() {
        return methodDeclaration.isVarArgs();
    }

    @Override
    public boolean isFinal() {
        return methodDeclaration.isFinal();
    }

    @Override
    public boolean isPrivate() {
        return methodDeclaration.isPrivate();
    }

    @Override
    public boolean isProtected() {
        return methodDeclaration.isProtected();
    }

    @Override
    public boolean isPublic() {
        return methodDeclaration.isPublic();
    }

    @Override
    public boolean isStatic() {
        return methodDeclaration.isStatic();
    }

    @Override
    public boolean isConstructor() {
        return methodDeclaration.isConstructor();
    }

    @Override
    public boolean isAbstract() {
        return methodDeclaration.isAbstract();
    }

    @Override
    public boolean isDefault() {
        return methodDeclaration.isDefault();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isVarArgs() {
        return methodDeclaration.isVarArgs();
    }

    @Override
    public boolean isFinal() {
        return methodDeclaration.isFinal();
    }

    @Override
    public boolean isPrivate() {
        return methodDeclaration.isPrivate();
    }

    @Override
    public boolean isProtected() {
        return methodDeclaration.isProtected();
    }

    @Override
    public boolean isPublic() {
        return methodDeclaration.isPublic();
    }

    @Override
    public boolean isStatic() {
        return methodDeclaration.isStatic();
    }

    @Override
    public boolean isConstructor() {
        return methodDeclaration.isConstructor();
    }

    @Override
    public boolean isAbstract() {
        return methodDeclaration.isAbstract();
    }

    @Override
    public boolean isDefault() {
        return methodDeclaration.isDefault();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isVarArgs() {
        return methodDeclaration.isVarArgs();
    }

    @Override
    public boolean isFinal() {
        return methodDeclaration.isFinal();
    }

    @Override
    public boolean isPrivate() {
        return methodDeclaration.isPrivate();
    }

    @Override
    public boolean isProtected() {
        return methodDeclaration.isProtected();
    }

    @Override
    public boolean isPublic() {
        return methodDeclaration.isPublic();
    }

    @Override
    public boolean isStatic() {
        return methodDeclaration.isStatic();
    }

    @Override
    public boolean isConstructor() {
        return methodDeclaration.isConstructor();
    }

    @Override
    public boolean isAbstract() {
        return methodDeclaration.isAbstract();
    }

    @Override
    public boolean isDefault() {
        return methodDeclaration.isDefault();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isVarArgs() {
        return methodDeclaration.isVarArgs();
    }

    @Override
    public boolean isFinal() {
        return methodDeclaration.isFinal();
    }

    @Override
    public boolean isPrivate() {
        return methodDeclaration.isPrivate();
    }

    @Override
    public boolean isProtected() {
        return methodDeclaration.isProtected();
    }

    @Override
    public boolean isPublic() {
        return methodDeclaration.isPublic();
    }

    @Override
    public boolean isStatic() {
        return methodDeclaration.isStatic();
    }

    @Override
    public boolean isConstructor() {
        return methodDeclaration.isConstructor();
    }

    @Override
    public boolean isAbstract() {
        return methodDeclaration.isAbstract();
    }

    @Override
    public boolean isDefault() {
        return methodDeclaration.isDefault();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isVarArgs() {
        return methodDeclaration.isVarArgs();
    }

    @Override
    public boolean isFinal() {
        return methodDeclaration.isFinal();
    }

    @Override
    public boolean isPrivate() {
        return methodDeclaration.isPrivate();
    }

    @Override
    public boolean isProtected() {
        return methodDeclaration.isProtected();
    }

    @Override
    public boolean isPublic() {
        return methodDeclaration.isPublic();
    }

    @Override
    public boolean isStatic() {
        return methodDeclaration.isStatic();
    }

    @Override
    public boolean isConstructor() {
        return methodDeclaration.isConstructor();
    }

    @Override
    public boolean isAbstract() {
        return methodDeclaration.isAbstract();
    }

    @Override
    public boolean isDefault() {
        return methodDeclaration.isDefault();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isVarArgs() {
        return methodDeclaration.isVarArgs();
    }

    @Override
    public boolean isFinal() {
        return methodDeclaration.isFinal();
    }

    @Override
    public boolean isPrivate() {
        return methodDeclaration.isPrivate();
    }

    @Override
    public boolean isProtected() {
        return methodDeclaration.isProtected();
    }

    @Override
    public boolean isPublic() {
        return methodDeclaration.isPublic();
    }

    @Override
    public boolean isStatic() {
        return methodDeclaration.isStatic();
    }

    @Override
    public boolean isConstructor() {
        return methodDeclaration.isConstructor();
    }

    @Override
    public boolean isAbstract() {
        return methodDeclaration.isAbstract();
    }

    @Override
    public boolean isDefault() {
        return methodDeclaration.isDefault();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isVarArgs() {
        return methodDeclaration.isVarArgs();
    }

    @Override
    public boolean isFinal() {
        return methodDeclaration.isFinal();
    }

    @Override
    public boolean isPrivate() {
        return methodDeclaration.isPrivate();
    }

    @Override
    public boolean isProtected() {
        return methodDeclaration.isProtected();
    }

    @Override
    public boolean isPublic() {
        return methodDeclaration.isPublic();
    }

    @Override
    public boolean isStatic() {
        return methodDeclaration.isStatic();
    }

    @Override
    public boolean isConstructor() {
        return methodDeclaration.isConstructor();
    }

    @Override
    public boolean isAbstract() {
        return methodDeclaration.isAbstract();
    }

    @Override
    public boolean isDefault() {
        return methodDeclaration.isDefault();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isVarArgs() {
        return methodDeclaration.isVarArgs();
    }

    @Override
    public boolean isFinal() {
        return methodDeclaration.isFinal();
    }

    @Override
    public boolean isPrivate() {
        return methodDeclaration.isPrivate();
    }

    @Override
    public boolean isProtected() {
        return methodDeclaration.isProtected();
    }

    @Override
    public boolean isPublic() {
        return methodDeclaration.isPublic();
    }

    @Override
    public boolean isStatic() {
        return methodDeclaration.isStatic();
    }

    @Override
    public boolean isConstructor() {
        return methodDeclaration.isConstructor();
    }

    @Override
    public boolean isAbstract() {
        return methodDeclaration.isAbstract();
    }

    @Override
    public boolean isDefault() {
        return methodDeclaration.isDefault();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isVarArgs() {
        return methodDeclaration.isVarArgs();
    }

    @Override
    public boolean isFinal() {
        return methodDeclaration.isFinal();
    }

    @Override
    public boolean isPrivate() {
        return methodDeclaration.isPrivate();
    }

    @Override
    public boolean isProtected() {
        return methodDeclaration.isProtected();
    }

    @Override
    public boolean isPublic() {
        return methodDeclaration.isPublic();
    }

    @Override
    public boolean isStatic() {
        return methodDeclaration.isStatic();
    }

    @Override
    public boolean isConstructor() {
        return methodDeclaration.isConstructor();
    }

    @Override
    public boolean isAbstract() {
        return methodDeclaration.isAbstract();
    }

    @Override
    public boolean isDefault() {
        return methodDeclaration.isDefault();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isVarArgs() {
        return methodDeclaration.isVarArgs();
    }

    @Override
    public boolean isFinal() {
        return methodDeclaration.isFinal();
    }

    @Override
    public boolean isPrivate() {
        return methodDeclaration.isPrivate();
    }

    @Override
    public boolean isProtected() {
        return methodDeclaration.isProtected();
    }

    @Override
    public boolean isPublic() {
        return methodDeclaration.isPublic();
    }

    @Override
    public boolean isStatic() {
        return methodDeclaration.isStatic();
    }

    @Override
    public boolean isConstructor() {
        return methodDeclaration.isConstructor();
    }

    @Override
    public boolean isAbstract() {
        return methodDeclaration.isAbstract();
    }

    @Override
    public boolean isDefault() {
        return methodDeclaration.isDefault();
    }

    @Override
    public boolean isSynchronized() {
        return methodDeclaration.isSynchronized();
    }

    @Override
    public boolean isVarArgs() {
        return methodDeclaration.isVarArgs();
    }

    @Override
    public boolean isFinal() {
        return methodDeclaration.isFinal();
    }

    @Override
    public boolean isPrivate() {
        return methodDeclaration.isPrivate();
    }

    @Override