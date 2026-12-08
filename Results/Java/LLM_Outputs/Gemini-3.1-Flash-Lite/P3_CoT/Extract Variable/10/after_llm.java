package com.github.javaparser.resolution.types.parametrization;

import com.github.javaparser.resolution.declarations.ResolvedTypeParameterDeclaration;
import com.github.javaparser.resolution.types.ResolvedType;
import com.github.javaparser.resolution.types.ResolvedWildcard;

import java.util.Optional;

/**
 * @author Federico Tomassetti
 */
public interface ResolvedTypeParameterValueProvider {

    Optional<ResolvedType> typeParamValue(ResolvedTypeParameterDeclaration typeParameterDeclaration);

    default ResolvedType useThisTypeParametersOnTheGivenType(ResolvedType type) {
        if (type.isTypeVariable()) {
            ResolvedTypeParameterDeclaration typeParameter = type.asTypeParameter();
            if (typeParameter.declaredOnType()) {
                Optional<ResolvedType> typeParam = typeParamValue(typeParameter);
                if (typeParam.isPresent()) {
                    ResolvedType resolvedType = typeParam.get();
                    
                    // Extracting complex wildcard check to improve readability
                    boolean isWildcard = resolvedType.isWildcard();
                    boolean isNotUnbounded = isWildcard && !resolvedType.asWildcard().equals(ResolvedWildcard.UNBOUNDED);
                    boolean isRecursiveBound = isNotUnbounded && type.equals(resolvedType.asWildcard().getBoundedType());

                    if (isRecursiveBound) {
                        return type;
                    }
                    type = resolvedType;
                }
            }
        }

        if (type.isWildcard() && type.asWildcard().isBounded()) {
            ResolvedWildcard wildcard = type.asWildcard();
            ResolvedType boundedType = wildcard.getBoundedType();
            ResolvedType transformedBoundedType = useThisTypeParametersOnTheGivenType(boundedType);
            
            if (wildcard.isExtends()) {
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