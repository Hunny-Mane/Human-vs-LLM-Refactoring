// Task: Refactor the Java code below using Rename Variable while preserving behavior.
package com.github.javaparser.symbolsolver.javaparsermodel.contexts;

import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.DoStmt;
import com.github.javaparser.ast.stmt.ExpressionStmt;
import com.github.javaparser.ast.stmt.ForStmt;
import com.github.javaparser.ast.stmt.IfStmt;
import com.github.javaparser.ast.stmt.SwitchEntry;
import com.github.javaparser.ast.stmt.SwitchStmt;
import com.github.javaparser.ast.stmt.SynchronizedStmt;
import com.github.javaparser.ast.stmt.TryStmt;
import com.github.javaparser.ast.stmt.WhileStmt;
import com.github.javaparser.ast.stmt.DoStmt.DoWhileStmt;
import com.github.javaparser.ast.stmt.ForStmt.ForInit;
import com.github.javaparser.ast.stmt.ForStmt.ForUpdate;
import com.github.javaparser.ast.stmt.IfStmt.IfThenStmt;
import com.github.javaparser.ast.stmt.SwitchStmt.SwitchEntryStmt;
import com.github.javaparser.ast.stmt.SynchronizedStmt.SynchronizedBlockStmt;
import com.github.javaparser.ast.stmt.TryStmt.TryBlockStmt;
import com.github.javaparser.ast.stmt.WhileStmt.WhileStmt;
import com.github.javaparser.resolution.SymbolDeclarator;
import com.github.javaparser.resolution.TypeSolver;
import com.github.javaparser.resolution.declarations.ResolvedMethodDeclaration;
import com.github.javaparser.resolution.declarations.ResolvedValueDeclaration;
import com.github.javaparser.resolution.model.SymbolReference;
import com.github.javaparser.resolution.types.ResolvedType;
import com.github.javaparser.symbolsolver.javaparsermodel.JavaParserFacade;
import com.github.javaparser.symbolsolver.javaparsermodel.JavaParserFactory;

import java.util.List;

import static com.github.javaparser.resolution.Navigator.demandParentNode;

/**
 * @author 
 */
public class DoWhileContext extends AbstractJavaParserContext<DoWhileStmt> {

    public DoWhileContext(DoWhileStmt wrappedNode, TypeSolver typeSolver) {
        super(wrappedNode, typeSolver);
    }

    @Override
    public SymbolReference<? extends ResolvedValueDeclaration> solveSymbol(String name) {
        DoStmt doStmt = (DoStmt) demandParentNode(wrappedNode);
        SymbolDeclarator symbolDeclarator = JavaParserFactory.getSymbolDeclarator(doStmt.getBody(), typeSolver);
        SymbolReference<? extends ResolvedValueDeclaration> symbolReference = solveWith(symbolDeclarator, name);
        if (symbolReference.isSolved()) {
            return symbolReference;
        }

        // look for declaration in this and previous do statements
        for (DoStmt doStmt1 : doStmt.getDoStatements()) {
            for (Statement stmt : doStmt1.getBody().getStmts()) {
                SymbolDeclarator symbolDeclarator1 = JavaParserFactory.getSymbolDeclarator(stmt, typeSolver);
                SymbolReference<? extends ResolvedValueDeclaration> symbolReference1 = solveWith(symbolDeclarator1, name);
                if (symbolReference1.isSolved()) {
                    return symbolReference1;
                }
            }
            // once we reach this do statement, stop: we do not want to look in later do statements
            if (doStmt1 == wrappedNode) {
                break;
            }
        }

        return solveSymbolInParentContext(name);
    }

    @Override
    public SymbolReference<ResolvedMethodDeclaration> solveMethod(String name, List<ResolvedType> argumentsTypes, boolean staticOnly) {
        // TODO: Document why staticOnly is forced to be false.
        return solveMethodInParentContext(name, argumentsTypes, false);
    }
}

// Refactored Java code (Rename Variable):