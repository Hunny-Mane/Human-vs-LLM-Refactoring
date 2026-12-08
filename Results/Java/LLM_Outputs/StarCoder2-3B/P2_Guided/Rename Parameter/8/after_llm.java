// Task: Refactor the Java code below using Rename Parameter while preserving behavior.
package org.hibernate.search.backend.lucene.lowlevel.comparator.impl;

import java.io.IOException;

import org.hibernate.search.backend.lucene.lowlevel.docvalues.impl.LongMultiValuesToSingleValuesSource;

import org.apache.lucene.index.LeafReaderContext;
import org.apache.lucene.index.NumericDocValues;
import org.apache.lucene.search.LeafFieldComparator;
import org.apache.lucene.search.Pruning;
import org.apache.lucene.search.comparators.LongComparator;

public class LongValuesSourceComparator extends LongComparator {

    private final LongMultiValuesToSingleValuesSource source;

    public LongValuesSourceComparator(int numHits, String field, Long missingValue, boolean reversed,
                                      Pruning enableSkipping, LongMultiValuesToSingleValuesSource source) {
        super(numHits, field, missingValue, reversed, enableSkipping);
        this.source = source;
    }

    @Override
    public LeafFieldComparator getLeafComparator(LeafReaderContext context) throws IOException {
        return new LongValuesSourceLeafComparator(context);
    }

    private class LongValuesSourceLeafComparator extends LongLeafComparator {
        LongValuesSourceLeafComparator(LeafReaderContext context) throws IOException {
            super(context);
        }

        @Override
        protected NumericDocValues getNumericDocValues(LeafReaderContext context, String field) throws IOException {
            return source.getValues(context, null).getRawLongValues();
        }
    }
}

// Refactored Java code (Rename Parameter):