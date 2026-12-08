package com.github.javaparser.resolution.types.parametrization;

import com.github.javaparser.resolution.declarations.ResolvedTypeParameterDeclaration;
import com.github.javaparser.resolution.types.ResolvedType;
import com.github.javaparser.resolution.types.ResolvedWildcard;

import java.util.Optional;

/**
 * @author Federico Tomassetti
 */
public interface ResolvedTypeParameterValueProvider {

    /**
     * Calculate the value for the given type parameter.
     * It could be inherited.
     */
    Optional<ResolvedType> typeParamValue(ResolvedTypeParameterDeclaration typeParameterDeclaration);

    /**
     * Replace the type typeParametersValues present in the given type with the ones for which this type
     * has a value.
     */
    default ResolvedType useThisTypeParametersOnTheGivenType(ResolvedType type) {
        if (type.isTypeVariable()) {
            ResolvedTypeParameterDeclaration typeParameter = type.asTypeParameter();
            if (typeParameter.declaredOnType()) {
                Optional<ResolvedType> typeParam = typeParamValue(typeParameter);
                if (typeParam.isPresent()) {
                    ResolvedType resolvedTypeParam = typeParam.get();
                    
                    // Try to avoid an infinite loop when the type is a wildcard type bounded by a type variable like "? super T"
                    if (resolvedTypeParam.isWildcard()) {
                        ResolvedWildcard wildcardParam = resolvedTypeParam.asWildcard();
                        boolean isNotUnbounded = !wildcardParam.equals(ResolvedWildcard.UNBOUNDED);
                        boolean isBoundedByType = type.equals(wildcardParam.getBoundedType());

                        if (isNotUnbounded && isBoundedByType) {
                            return type;
                        }
                    }
                    
                    type = resolvedTypeParam;
                }
            }
        }
        
        if (type.isWildcard() && type.asWildcard().isBounded()) {
            ResolvedWildcard wildcardType = type.asWildcard();
            ResolvedType boundedType = wildcardType.getBoundedType();
            ResolvedType transformedBoundedType = useThisTypeParametersOnTheGivenType(boundedType);

            if (wildcardType.isExtends()) {
                return ResolvedWildcard.extendsBound(transformedBoundedType);
            }
            return ResolvedWildcard.superBound(transformedBoundedType);
        }
        
        if (type.isReferenceType()) {
            type = type.asReferenceType().transformTypeParameters(this::useThisTypeParametersOnTheGivenType);
        }
        
        return type;
    }

    Optional<ResolvedType> getGenericParameterByName(String name);
}