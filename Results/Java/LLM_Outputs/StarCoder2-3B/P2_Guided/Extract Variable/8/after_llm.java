// Task: Refactor the Java code below using Extract Variable while preserving behavior.
package org.hibernate.search.backend.lucene.search.predicate.impl;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.search.backend.lucene.logging.impl.Log;
import org.hibernate.search.backend.lucene.search.common.impl.AbstractLuceneValueFieldSearchQueryElementFactory;
import org.hibernate.search.backend.lucene.search.common.impl.LuceneSearchIndexScope;
import org.hibernate.search.backend.lucene.search.common.impl.LuceneSearchIndexValueFieldContext;
import org.hibernate.search.backend.lucene.types.codec.impl.LuceneFieldCodec;
import org.hibernate.search.backend.lucene.types.codec.impl.LuceneVectorFieldCodec;
import org.hibernate.search.engine.search.predicate.SearchPredicate;
import org.hibernate.search.engine.search.predicate.spi.KnnPredicateBuilder;
import org.hibernate.search.util.common.AssertionFailure;
import org.hibernate.search.util.common.logging.impl.LoggerFactory;

import org.apache.lucene.search.KnnFloatVectorQuery;
import org.apache.lucene.search.Query;

public class LuceneKnnPredicate extends AbstractLuceneSingleFieldPredicate implements LuceneSearchPredicate {

    private static final Log log = LoggerFactory.make( Log.class, MethodHandles.lookup() );

    private final int k;
    private final List<float[]> vectors;
    private final LuceneSearchPredicate filter;

    private LuceneKnnPredicate(Builder<?> builder) {
        super(builder);
        this.k = builder.k;
        this.vectors = builder.vectors;
        this.filter = builder.filter;
    }

    @Override
    protected Query doToQuery(PredicateRequestContext context) {
        return new KnnFloatVectorQuery(
                absoluteFieldPath,
                vectors.toArray(new float[vectors.size()][0]),
                k,
                filter == null ? null : filter.toQuery(context));
    }

    public static class DefaultFactory<F>
            extends AbstractLuceneValueFieldSearchQueryElementFactory<KnnPredicateBuilder, F> {
        @Override
        public KnnPredicateBuilder create(LuceneSearchIndexScope<?> scope, LuceneSearchIndexValueFieldContext<F> field) {
            return new Builder<>(scope, field);
        }
    }

    private static class Builder<F> extends AbstractBuilder implements KnnPredicateBuilder {
        private final Class<?> vectorElementsType;
        private final int indexedVectorsDimension;
        private int k;
        private List<float[]> vectors;
        private LuceneSearchPredicate filter;

        private Builder(LuceneSearchIndexScope<?> scope, LuceneSearchIndexValueFieldContext<F> field) {
            super(scope, field);

            LuceneFieldCodec<F> codec = field.type().codec();
            if (codec instanceof LuceneVectorFieldCodec) {
                vectorElementsType = ((LuceneVectorFieldCodec<F>) codec).vectorElementsType();
                indexedVectorsDimension = ((LuceneVectorFieldCodec<F>) codec).getConfiguredDimensions();
            } else {
                // shouldn't really happen as if someone tries this it should fail on `queryElementFactory` lookup.
                throw new AssertionFailure("Attempting to use a knn predicate on a non-vector field.");
            }
        }

        @Override
        public void k(int k) {
            this.k = k;
        }

        @Override
        public void vector(float[] vector) {
            if (vector.length != indexedVectorsDimension) {
                throw log.vectorKnnMatchVectorDimensionDiffersFromField(absoluteFieldPath, indexedVectorsDimension, vector.length);
            }
            if (!vectorElementsType.equals(vector.getClass().getComponentType())) {
                throw log.vectorKnnMatchVectorTypeDiffersFromField(absoluteFieldPath, vectorElementsType, vector.getClass().getComponentType());
            }
            if (vectors == null) {
                vectors = new ArrayList<>();
            }
            vectors.add(vector);
        }

        @Override
        public void filter(SearchPredicate filter) {
            this.filter = LuceneSearchPredicate.from(scope, filter);
        }

        @Override
        public SearchPredicate build() {
            return new LuceneKnnPredicate<>(this);
        }
    }
}

// Refactored Java code (Extract Variable):