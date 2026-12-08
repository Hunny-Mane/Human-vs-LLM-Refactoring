// Task: Review the Java code below and refactor any code smells while preserving behavior.
package org.hibernate.search.backend.lucene.search.predicate.impl;

import java.lang.invoke.MethodHandles;
import java.util.Arrays;

import org.hibernate.search.backend.lucene.logging.impl.Log;
import org.hibernate.search.backend.lucene.search.common.impl.AbstractLuceneValueFieldSearchQueryElementFactory;
import org.hibernate.search.backend.lucene.search.common.impl.LuceneSearchIndexScope;
import org.hibernate.search.backend.lucene.search.common.impl.LuceneSearchIndexValueFieldContext;
import org.hibernate.search.backend.lucene.types.codec.impl.LuceneFieldCodec;
import org.hibernate.search.backend.lucene.types.codec.impl.LuceneVectorFieldCodec;
import org.hibernate.search.engine.search.predicate.SearchPredicate;
import org.hibernate.search.engine.search.predicate.spi.RangePredicateBuilder;
import org.hibernate.search.util.common.AssertionFailure;
import org.hibernate.search.util.common.logging.impl.LoggerFactory;

import org.apache.lucene.search.RangeQuery;
import org.apache.lucene.search.Query;

public class LuceneRangePredicate extends AbstractLuceneSingleFieldPredicate implements LuceneSearchPredicate {

    private static final Log log = LoggerFactory.make( Log.class, MethodHandles.lookup() );

    private final Object lowerBound;
    private final Object upperBound;
    private final boolean lowerInclusive;
    private final boolean upperInclusive;
    private final LuceneSearchPredicate filter;

    private LuceneRangePredicate(Builder<?> builder) {
        super( builder );
        this.lowerBound = builder.lowerBound;
        this.upperBound = builder.upperBound;
        this.lowerInclusive = builder.lowerInclusive;
        this.upperInclusive = builder.upperInclusive;
        this.filter = builder.filter;
    }

    @Override
    protected Query doToQuery(PredicateRequestContext context) {
        return new RangeQuery(
                absoluteFieldPath,
                lowerBound,
                upperBound,
                lowerInclusive,
                upperInclusive,
                filter == null ? null : filter.toQuery( context )
        );
    }

    public static class DefaultFactory<F>
            extends AbstractLuceneValueFieldSearchQueryElementFactory<RangePredicateBuilder, F> {
        @Override
        public RangePredicateBuilder create(LuceneSearchIndexScope<?> scope, LuceneSearchIndexValueFieldContext<F> field) {
            return new Builder<>( scope, field );
        }
    }

    private static class Builder<F> extends AbstractBuilder implements RangePredicateBuilder {
        private final Class<?> vectorElementsType;
        private final int indexedVectorsDimension;
        private Object lowerBound;
        private Object upperBound;
        private boolean lowerInclusive;
        private boolean upperInclusive;
        private LuceneSearchPredicate filter;

        private Builder(LuceneSearchIndexScope<?> scope, LuceneSearchIndexValueFieldContext<F> field) {
            super( scope, field );

            LuceneFieldCodec<F> codec = field.type().codec();
            if (codec instanceof LuceneVectorFieldCodec) {
                vectorElementsType = ((LuceneVectorFieldCodec<F>) codec).vectorElementsType();
                indexedVectorsDimension = ((LuceneVectorFieldCodec<F>) codec).getConfiguredDimensions();
            } else {
                // shouldn't really happen as if someone tries this it should fail on `queryElementFactory` lookup.
                throw new AssertionFailure("Attempting to use a range predicate on a non-vector field.");
            }
        }

        @Override
        public void lowerBound(Object lowerBound) {
            this.lowerBound = lowerBound;
        }

        @Override
        public void upperBound(Object upperBound) {
            this.upperBound = upperBound;
        }

        @Override
        public void lowerInclusive(boolean lowerInclusive) {
            this.lowerInclusive = lowerInclusive;
        }

        @Override
        public void upperInclusive(boolean upperInclusive) {
            this.upperInclusive = upperInclusive;
        }

        @Override
        public void filter(SearchPredicate filter) {
            this.filter = LuceneSearchPredicate.from( scope, filter );
        }

        @Override
        public SearchPredicate build() {
            return new LuceneRangePredicate( this );
        }
    }
}

// Refactored Java code: