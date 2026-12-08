package org.hibernate.dialect.function.array;

import java.util.List;
import java.util.function.Supplier;

import org.hibernate.metamodel.mapping.BasicValuedMapping;
import org.hibernate.metamodel.mapping.MappingModelExpressible;
import org.hibernate.metamodel.model.domain.DomainType;
import org.hibernate.query.ReturnableType;
import org.hibernate.query.sqm.produce.function.FunctionReturnTypeResolver;
import org.hibernate.query.sqm.tree.SqmTypedNode;
import org.hibernate.sql.ast.tree.SqlAstNode;
import org.hibernate.type.spi.TypeConfiguration;

/**
 * A {@link FunctionReturnTypeResolver} that resolves an array type based on the arguments.
 */
public class ArrayViaElementArgumentReturnTypeResolver implements FunctionReturnTypeResolver {

    public static final FunctionReturnTypeResolver INSTANCE = new ArrayViaElementArgumentReturnTypeResolver();

    private ArrayViaElementArgumentReturnTypeResolver() {
    }

    @Override
    public ReturnableType<?> resolveFunctionReturnType(
            ReturnableType<?> impliedType,
            Supplier<MappingModelExpressible<?>> inferredTypeSupplier,
            List<? extends SqmTypedNode<?>> arguments,
            TypeConfiguration typeConfiguration) {
        
        final MappingModelExpressible<?> inferredType = inferredTypeSupplier.get();
        if ( inferredType != null ) {
            if ( inferredType instanceof ReturnableType<?> ) {
                return (ReturnableType<?>) inferredType;
            }
            else if ( inferredType instanceof BasicValuedMapping ) {
                return (ReturnableType<?>) ( (BasicValuedMapping) inferredType ).getJdbcMapping();
            }
        }
        
        if ( impliedType != null ) {
            return impliedType;
        }
        
        for ( SqmTypedNode<?> argument : arguments ) {
            final DomainType<?> sqmType = argument.getExpressible().getSqmType();
            if ( sqmType instanceof ReturnableType<?> ) {
                return ArrayTypeResolver.resolveArrayType( sqmType, typeConfiguration );
            }
        }
        return null;
    }

    @Override
    public BasicValuedMapping resolveFunctionReturnType(
            Supplier<BasicValuedMapping> impliedTypeAccess,
            List<? extends SqlAstNode> arguments) {
        return null;
    }
}

/**
 * Helper class to handle the resolution of Array types from element types.
 */
class ArrayTypeResolver {
    @SuppressWarnings("unchecked")
    public static BasicType<?> resolveArrayType(DomainType<?> elementType, TypeConfiguration typeConfiguration) {
        final BasicPluralJavaType<Object> arrayJavaType = (BasicPluralJavaType<Object>) typeConfiguration.getJavaTypeRegistry()
                .getDescriptor(
                        java.lang.reflect.Array.newInstance( elementType.getBindableJavaType(), 0 ).getClass()
                );
        final org.hibernate.dialect.Dialect dialect = typeConfiguration.getCurrentBaseSqlTypeIndicators().getDialect();
        return arrayJavaType.resolveType(
                typeConfiguration,
                dialect,
                (BasicType<Object>) elementType,
                null,
                typeConfiguration.getCurrentBaseSqlTypeIndicators()
        );
    }
}