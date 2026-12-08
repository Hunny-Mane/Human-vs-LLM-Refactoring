package com.github.javaparser.symbolsolver.javaparsermodel.contexts;

import com.github.javaparser.ast.nodeTypes.SwitchNode;
import com.github.javaparser.ast.stmt.Statement;
import com.github.javaparser.ast.stmt.SwitchEntry;
import com.github.javaparser.ast.stmt.SwitchStmt;
import com.github.javaparser.resolution.SymbolDeclarator;
import com.github.javaparser.resolution.TypeSolver;
import com.github.javaparser.resolution.declarations.ResolvedMethodDeclaration;
import com.github.javaparser.resolution.declarations.ResolvedReferenceTypeDeclaration;
import com.github.javaparser.resolution.declarations.ResolvedValueDeclaration;
import com.github.javaparser.resolution.model.SymbolReference;
import com.github.javaparser.resolution.model.typesystem.ReferenceTypeImpl;
import com.github.javaparser.resolution.types.ResolvedType;
import com.github.javaparser.symbolsolver.javaparsermodel.JavaParserFacade;
import com.github.javaparser.symbolsolver.javaparsermodel.JavaParserFactory;

import java.util.List;

import static com.github.javaparser.resolution.Navigator.demandParentNode;

/**
 * @author Federico Tomassetti
 */
public class SwitchEntryContext extends AbstractJavaParserContext<SwitchEntry> {

    public SwitchEntryContext(SwitchEntry wrappedNode, TypeSolver typeSolver) {
        super(wrappedNode, typeSolver);
    }

    @Override
    public SymbolReference<? extends ResolvedValueDeclaration> solveSymbol(String name) {
        SwitchNode switchNode = (SwitchNode) demandParentNode(wrappedNode);
        ResolvedType selectorType = JavaParserFacade.get(typeSolver).getType(switchNode.getSelector());
        if (selectorType.isReferenceType() && selectorType.asReferenceType().getTypeDeclaration().isPresent()) {
            ResolvedReferenceTypeDeclaration resolvedTypeDeclaration = selectorType.asReferenceType().getTypeDeclaration().get();
            if (resolvedTypeDeclaration.isEnum()) {
                if (selectorType instanceof ReferenceTypeImpl) {
                    ReferenceTypeImpl referenceTypeImpl = (ReferenceTypeImpl) selectorType;
                    if(referenceTypeImpl.getTypeDeclaration().isPresent()) {
                        ResolvedReferenceTypeDeclaration enumTypeDeclaration = referenceTypeImpl.getTypeDeclaration().get();
                        if (enumTypeDeclaration.asEnum().hasEnumConstant(name)) {
                            return SymbolReference.solved(enumTypeDeclaration.asEnum().getEnumConstant(name));
                        }
                        if (enumTypeDeclaration.hasField(name)) {
                            return SymbolReference.solved(enumTypeDeclaration.getField(name));
                        }
                    } else {
                        // Consider IllegalStateException or similar?
                    }
                } else {
                    throw new UnsupportedOperationException();
                }
            }
        }

        // look for declaration in this and previous switch entry statements
        for (SwitchEntry switchEntry : switchNode.getEntries()) {
            for (Statement statement : switchEntry.getStatements()) {
                SymbolDeclarator symbolDeclarator = JavaParserFactory.getSymbolDeclarator(statement, typeSolver);
                SymbolReference<? extends ResolvedValueDeclaration> symbolReference = solveWith(symbolDeclarator, name);
                if (symbolReference.isSolved()) {
                    return symbolReference;
                }
            }
            // once we reach this switch entry statement, stop: we do not want to look in later switch entry statements
            if (switchEntry == wrappedNode) {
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