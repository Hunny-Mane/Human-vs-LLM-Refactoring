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
                    ResolvedType resolved = typeParam.get();
                    // Try to avoid an infinite loop when the type is a wildcard type bounded by a type variable like "? super T"
                    if (resolved.isWildcard() &&
                            !resolved.asWildcard().equals(ResolvedWildcard.UNBOUNDED)
                            && type.equals(resolved.asWildcard().getBoundedType())) {
                        return type;
                    }
                    type = resolved;
                }
            }
        }

        if (type.isWildcard() && type.asWildcard().isBounded()) {
            ResolvedWildcard wildcard = type.asWildcard();
            ResolvedType boundedType = useThisTypeParametersOnTheGivenType(wildcard.getBoundedType());
            return wildcard.isExtends() ? ResolvedWildcard.extendsBound(boundedType) : ResolvedWildcard.superBound(boundedType);
        }

        if (type.isReferenceType()) {
            return type.asReferenceType().transformTypeParameters(this::useThisTypeParametersOnTheGivenType);
        }

        return type;
    }

    Optional<ResolvedType> getGenericParameterByName(String name);
}