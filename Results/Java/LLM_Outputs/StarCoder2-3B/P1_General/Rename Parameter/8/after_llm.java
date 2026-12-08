package org.hibernate.search.backend.lucene.lowlevel.docvalues.impl;

import java.io.IOException;

import org.apache.lucene.index.LeafReaderContext;
import org.apache.lucene.index.NumericDocValues;
import org.apache.lucene.search.FieldComparator;
import org.apache.lucene.search.FieldComparatorSource;
import org.apache.lucene.search.LeafFieldComparator;
import org.apache.lucene.search.Pruning;
import org.apache.lucene.search.SortField;
import org.apache.lucene.search.SortField.Type;

public class DoubleMultiValuesToSingleValuesSource extends MultiValuesToSingleValuesSource {

    public DoubleMultiValuesToSingleValuesSource(String field) {
        super( field );
    }

    @Override
    public NumericDocValues getValues(LeafReaderContext context, SortField sortField) throws IOException {
        return new DoubleMultiValuesToSingleValuesSourceValues( context, sortField );
    }

    @Override
    public FieldComparatorSource getComparatorSource(int numHits, SortField sortField) {
        return new DoubleMultiValuesToSingleValuesSourceComparatorSource( numHits, sortField );
    }

    private class DoubleMultiValuesToSingleValuesSourceValues extends MultiValuesToSingleValuesSourceValues {

        public DoubleMultiValuesToSingleValuesSourceValues(LeafReaderContext context, SortField sortField) throws IOException {
            super( context, sortField );
        }

        @Override
        public NumericDocValues getRawDoubleValues() throws IOException {
            return getRawValues( NumericDocValues.class );
        }
    }

    private class DoubleMultiValuesToSingleValuesSourceComparatorSource implements FieldComparatorSource {

        private final int numHits;
        private final SortField sortField;

        public DoubleMultiValuesToSingleValuesSourceComparatorSource(int numHits, SortField sortField) {
            this.numHits = numHits;
            this.sortField = sortField;
        }

        @Override
        public FieldComparator getComparator(int numHits, SortField sortField) {
            return new DoubleValuesSourceComparator( numHits, sortField.getField(), sortField.getMissingValue(), sortField.getReverse(), Pruning.NONE, this );
        }
    }

    private class DoubleValuesSourceComparator extends DoubleComparator {

        private final DoubleMultiValuesToSingleValuesSource source;

        public DoubleValuesSourceComparator(int numHits, String field, Double missingValue, boolean reversed, Pruning enableSkipping, DoubleMultiValuesToSingleValuesSource source) {
            super( numHits, field, missingValue, reversed, enableSkipping );
            this.source = source;
        }

        @Override
        public LeafFieldComparator getLeafComparator(LeafReaderContext context) throws IOException {
            return new DoubleValuesSourceLeafComparator( context );
        }

        private class DoubleValuesSourceLeafComparator extends DoubleLeafComparator {
            DoubleValuesSourceLeafComparator(LeafReaderContext context) throws IOException {
                super( context );
            }

            @Override
            protected NumericDocValues getNumericDocValues(LeafReaderContext context, String field) throws IOException {
                return source.getValues( context, null ).getRawDoubleValues();
            }
        }
    }

}
package org.hibernate.search.backend.lucene.lowlevel.docvalues.impl;

import java.io.IOException;

import org.apache.lucene.index.LeafReaderContext;
import org.apache.lucene.index.NumericDocValues;
import org.apache.lucene.search.FieldComparator;
import org.apache.lucene.search.FieldComparatorSource;
import org.apache.lucene.search.LeafFieldComparator;
import org.apache.lucene.search.Pruning;
import org.apache.lucene.search.SortField;
import org.apache.lucene.search.SortField.Type;

public class LongMultiValuesToSingleValuesSource extends MultiValuesToSingleValuesSource {

    public LongMultiValuesToSingleValuesSource(String field) {
        super( field );
    }

    @Override
    public NumericDocValues getValues(LeafReaderContext context, SortField sortField) throws IOException {
        return new LongMultiValuesToSingleValuesSourceValues( context, sortField );
    }

    @Override
    public FieldComparatorSource getComparatorSource(int numHits, SortField sortField) {
        return new LongMultiValuesToSingleValuesSourceComparatorSource( numHits, sortField );
    }

    private class LongMultiValuesToSingleValuesSourceValues extends MultiValuesToSingleValuesSourceValues {

        public LongMultiValuesToSingleValuesSourceValues(LeafReaderContext context, SortField sortField) throws IOException {
            super( context, sortField );
        }

        @Override
        public NumericDocValues getRawLongValues() throws IOException {
            return getRawValues( NumericDocValues.class );
        }
    }

    private class LongMultiValuesToSingleValuesSourceComparatorSource implements FieldComparatorSource {

        private final int numHits;
        private final SortField sortField;

        public LongMultiValuesToSingleValuesSourceComparatorSource(int numHits, SortField sortField) {
            this.numHits = numHits;
            this.sortField = sortField;
        }

        @Override
        public FieldComparator getComparator(int numHits, SortField sortField) {
            return new LongValuesSourceComparator( numHits, sortField.getField(), sortField.getMissingValue(), sortField.getReverse(), Pruning.NONE, this );
        }
    }

    private class LongValuesSourceComparator extends LongComparator {

        private final LongMultiValuesToSingleValuesSource source;

        public LongValuesSourceComparator(int numHits, String field, Long missingValue, boolean reversed, Pruning enableSkipping, LongMultiValuesToSingleValuesSource source) {
            super( numHits, field, missingValue, reversed, enableSkipping );
            this.source = source;
        }

        @Override
        public LeafFieldComparator getLeafComparator(LeafReaderContext context) throws IOException {
            return new LongValuesSourceLeafComparator( context );
        }

        private class LongValuesSourceLeafComparator extends LongLeafComparator {
            LongValuesSourceLeafComparator(LeafReaderContext context) throws IOException {
                super( context );
            }

            @Override
            protected NumericDocValues getNumericDocValues(LeafReaderContext context, String field) throws IOException {
                return source.getValues( context, null ).getRawLongValues();
            }
        }
    }

}
package org.hibernate.search.backend.lucene.lowlevel.docvalues.impl;

import java.io.IOException;

import org.apache.lucene.index.LeafReaderContext;
import org.apache.lucene.index.NumericDocValues;
import org.apache.lucene.search.FieldComparator;
import org.apache.lucene.search.FieldComparatorSource;
import org.apache.lucene.search.LeafFieldComparator;
import org.apache.lucene.search.Pruning;
import org.apache.lucene.search.SortField;
import org.apache.lucene.search.SortField.Type;

public class FloatMultiValuesToSingleValuesSource extends MultiValuesToSingleValuesSource {

    public FloatMultiValuesToSingleValuesSource(String field) {
        super( field );
    }

    @Override
    public NumericDocValues getValues(LeafReaderContext context, SortField sortField) throws IOException {
        return new FloatMultiValuesToSingleValuesSourceValues( context, sortField );
    }

    @Override
    public FieldComparatorSource getComparatorSource(int numHits, SortField sortField) {
        return new FloatMultiValuesToSingleValuesSourceComparatorSource( numHits, sortField );
    }

    private class FloatMultiValuesToSingleValuesSourceValues extends MultiValuesToSingleValuesSourceValues {

        public FloatMultiValuesToSingleValuesSourceValues(LeafReaderContext context, SortField sortField) throws IOException {
            super( context, sortField );
        }

        @Override
        public NumericDocValues getRawFloatValues() throws IOException {
            return getRawValues( NumericDocValues.class );
        }
    }

    private class FloatMultiValuesToSingleValuesSourceComparatorSource implements FieldComparatorSource {

        private final int numHits;
        private final SortField sortField;

        public FloatMultiValuesToSingleValuesSourceComparatorSource(int numHits, SortField sortField) {
            this.numHits = numHits;
            this.sortField = sortField;
        }

        @Override
        public FieldComparator getComparator(int numHits, SortField sortField) {
            return new FloatValuesSourceComparator( numHits, sortField.getField(), sortField.getMissingValue(), sortField.getReverse(), Pruning.NONE, this );
        }
    }

    private class FloatValuesSourceComparator extends FloatComparator {

        private final FloatMultiValuesToSingleValuesSource source;

        public FloatValuesSourceComparator(int numHits, String field, Float missingValue, boolean reversed, Pruning enableSkipping, FloatMultiValuesToSingleValuesSource source) {
            super( numHits, field, missingValue, reversed, enableSkipping );
            this.source = source;
        }

        @Override
        public LeafFieldComparator getLeafComparator(LeafReaderContext context) throws IOException {
            return new FloatValuesSourceLeafComparator( context );
        }

        private class FloatValuesSourceLeafComparator extends FloatLeafComparator {
            FloatValuesSourceLeafComparator(LeafReaderContext context) throws IOException {
                super( context );
            }

            @Override
            protected NumericDocValues getNumericDocValues(LeafReaderContext context, String field) throws IOException {
                return source.getValues( context, null ).getRawFloatValues();
            }
        }
    }

}
package org.hibernate.search.backend.lucene.lowlevel.docvalues.impl;

import java.io.IOException;

import org.apache.lucene.index.LeafReaderContext;
import org.apache.lucene.index.NumericDocValues;
import org.apache.lucene.search.FieldComparator;
import org.apache.lucene.search.FieldComparatorSource;
import org.apache.lucene.search.LeafFieldComparator;
import org.apache.lucene.search.Pruning;
import org.apache.lucene.search.SortField;
import org.apache.lucene.search.SortField.Type;

public class IntMultiValuesToSingleValuesSource extends MultiValuesToSingleValuesSource {

    public IntMultiValuesToSingleValuesSource(String field) {
        super( field );
    }

    @Override
    public NumericDocValues getValues(LeafReaderContext context, SortField sortField) throws IOException {
        return new IntMultiValuesToSingleValuesSourceValues( context, sortField );
    }

    @Override
    public FieldComparatorSource getComparatorSource(int numHits, SortField sortField) {
        return new IntMultiValuesToSingleValuesSourceComparatorSource( numHits, sortField );
    }

    private class IntMultiValuesToSingleValuesSourceValues extends MultiValuesToSingleValuesSourceValues {

        public IntMultiValuesToSingleValuesSourceValues(LeafReaderContext context, SortField sortField) throws IOException {
            super( context, sortField );
        }

        @Override
        public NumericDocValues getRawIntValues() throws IOException {
            return getRawValues( NumericDocValues.class );
        }
    }

    private class IntMultiValuesToSingleValuesSourceComparatorSource implements FieldComparatorSource {

        private final int numHits;
        private final SortField sortField;

        public IntMultiValuesToSingleValuesSourceComparatorSource(int numHits, SortField sortField) {
            this.numHits = numHits;
            this.sortField = sortField;
        }

        @Override
        public FieldComparator getComparator(int numHits, SortField sortField) {
            return new IntValuesSourceComparator( numHits, sortField.getField(), sortField.getMissingValue(), sortField.getReverse(), Pruning.NONE, this );
        }
    }

    private class IntValuesSourceComparator extends IntComparator {

        private final IntMultiValuesToSingleValuesSource source;

        public IntValuesSourceComparator(int numHits, String field, Integer missingValue, boolean reversed, Pruning enableSkipping, IntMultiValuesToSingleValuesSource source) {
            super( numHits, field, missingValue, reversed, enableSkipping );
            this.source = source;
        }

        @Override
        public LeafFieldComparator getLeafComparator(LeafReaderContext context) throws IOException {
            return new IntValuesSourceLeafComparator( context );
        }

        private class IntValuesSourceLeafComparator extends IntLeafComparator {
            IntValuesSourceLeafComparator(LeafReaderContext context) throws IOException {
                super( context );
            }

            @Override
            protected NumericDocValues getNumericDocValues(LeafReaderContext context, String field) throws IOException {
                return source.getValues( context, null ).getRawIntValues();
            }
        }
    }

}
package org.hibernate.search.backend.lucene.lowlevel.docvalues.impl;

import java.io.IOException;

import org.apache.lucene.index.LeafReaderContext;
import org.apache.lucene.index.NumericDocValues;
import org.apache.lucene.search.FieldComparator;
import org.apache.lucene.search.FieldComparatorSource;
import org.apache.lucene.search.LeafFieldComparator;
import org.apache.lucene.search.Pruning;
import org.apache.lucene.search.SortField;
import org.apache.lucene.search.SortField.Type;

public class LongMultiValuesToSingleValuesSource extends MultiValuesToSingleValuesSource {

    public LongMultiValuesToSingleValuesSource(String field) {
        super( field );
    }

    @Override
    public NumericDocValues getValues(LeafReaderContext context, SortField sortField) throws IOException {
        return new LongMultiValuesToSingleValuesSourceValues( context, sortField );
    }

    @Override
    public FieldComparatorSource getComparatorSource(int numHits, SortField sortField) {
        return new LongMultiValuesToSingleValuesSourceComparatorSource( numHits, sortField );
    }

    private class LongMultiValuesToSingleValuesSourceValues extends MultiValuesToSingleValuesSourceValues {

        public LongMultiValuesToSingleValuesSourceValues(LeafReaderContext context, SortField sortField) throws IOException {
            super( context, sortField );
        }

        @Override
        public NumericDocValues getRawLongValues() throws IOException {
            return getRawValues( NumericDocValues.class );
        }
    }

    private class LongMultiValuesToSingleValuesSourceComparatorSource implements FieldComparatorSource {

        private final int numHits;
        private final SortField sortField;

        public LongMultiValuesToSingleValuesSourceComparatorSource(int numHits, SortField sortField) {
            this.numHits = numHits;
            this.sortField = sortField;
        }

        @Override
        public FieldComparator getComparator(int numHits, SortField sortField) {
            return new LongValuesSourceComparator( numHits, sortField.getField(), sortField.getMissingValue(), sortField.getReverse(), Pruning.NONE, this );
        }
    }

    private class LongValuesSourceComparator extends LongComparator {

        private final LongMultiValuesToSingleValuesSource source;

        public LongValuesSourceComparator(int numHits, String field, Long missingValue, boolean reversed, Pruning enableSkipping, LongMultiValuesToSingleValuesSource source) {
            super( numHits, field, missingValue, reversed, enableSkipping );
            this.source = source;
        }

        @Override
        public LeafFieldComparator getLeafComparator(LeafReaderContext context) throws IOException {
            return new LongValuesSourceLeafComparator( context );
        }

        private class LongValuesSourceLeafComparator extends LongLeafComparator {
            LongValuesSourceLeafComparator(LeafReaderContext context) throws IOException {
                super( context );
            }

            @Override
            protected NumericDocValues getNumericDocValues(LeafReaderContext context, String field) throws IOException {
                return source.getValues( context, null ).getRawLongValues();
            }
        }
    }

}
package org.hibernate.search.backend.lucene.lowlevel.docvalues.impl;

import java.io.IOException;

import org.apache.lucene.index.LeafReaderContext;
import org.apache.lucene.index.NumericDocValues;
import org.apache.lucene.search.FieldComparator;
import org.apache.lucene.search.FieldComparatorSource;
import org.apache.lucene.search.LeafFieldComparator;
import org.apache.lucene.search.Pruning;
import org.apache.lucene.search.SortField;
import org.apache.lucene.search.SortField.Type;

public class FloatMultiValuesToSingleValuesSource extends MultiValuesToSingleValuesSource {

    public FloatMultiValuesToSingleValuesSource(String field) {
        super( field );
    }

    @Override
    public NumericDocValues getValues(LeafReaderContext context, SortField sortField) throws IOException {
        return new FloatMultiValuesToSingleValuesSourceValues( context, sortField );
    }

    @Override
    public FieldComparatorSource getComparatorSource(int numHits, SortField sortField) {
        return new FloatMultiValuesToSingleValuesSourceComparatorSource( numHits, sortField );
    }

    private class FloatMultiValuesToSingleValuesSourceValues extends MultiValuesToSingleValuesSourceValues {

        public FloatMultiValuesToSingleValuesSourceValues(LeafReaderContext context, SortField sortField) throws IOException {
            super( context, sortField );
        }

        @Override
        public NumericDocValues getRawFloatValues() throws IOException {
            return getRawValues( NumericDocValues.class );
        }
    }

    private class FloatMultiValuesToSingleValuesSourceComparatorSource implements FieldComparatorSource {

        private final int numHits;
        private final SortField sortField;

        public FloatMultiValuesToSingleValuesSourceComparatorSource(int numHits, SortField sortField) {
            this.numHits = numHits;
            this.sortField = sortField;
        }

        @Override
        public FieldComparator getComparator(int numHits, SortField sortField) {
            return new FloatValuesSourceComparator( numHits, sortField.getField(), sortField.getMissingValue(), sortField.getReverse(), Pruning.NONE, this );
        }
    }

    private class FloatValuesSourceComparator extends FloatComparator {

        private final FloatMultiValuesToSingleValuesSource source;

        public FloatValuesSourceComparator(int numHits, String field, Float missingValue, boolean reversed, Pruning enableSkipping, FloatMultiValuesToSingleValuesSource source) {
            super( numHits, field, missingValue, reversed, enableSkipping );
            this.source = source;
        }

        @Override
        public LeafFieldComparator getLeafComparator(LeafReaderContext context) throws IOException {
            return new FloatValuesSourceLeafComparator( context );
        }

        private class FloatValuesSourceLeafComparator extends FloatLeafComparator {
            FloatValuesSourceLeafComparator(LeafReaderContext context) throws IOException {
                super( context );
            }

            @Override
            protected NumericDocValues getNumericDocValues(LeafReaderContext context, String field) throws IOException {
                return source.getValues( context, null ).getRawFloatValues();
            }
        }
    }

}
package org.hibernate.search.backend.lucene.lowlevel.docvalues.impl;

import java.io.IOException;

import org.apache.lucene.index.LeafReaderContext;
import org.apache.lucene.index.NumericDocValues;
import org.apache.lucene.search.FieldComparator;
import org.apache.lucene.search.FieldComparatorSource;
import org.apache.lucene.search.LeafFieldComparator;
import org.apache.lucene.search.Pruning;
import org.apache.lucene.search.SortField;
import org.apache.lucene.search.SortField.Type;

public class DoubleMultiValuesToSingleValuesSource extends MultiValuesToSingleValuesSource {

    public DoubleMultiValuesToSingleValuesSource(String field) {
        super( field );
    }

    @Override
    public NumericDocValues getValues(LeafReaderContext context, SortField sortField) throws IOException {
        return new DoubleMultiValuesToSingleValuesSourceValues( context, sortField );
    }

    @Override
    public FieldComparatorSource getComparatorSource(int numHits, SortField sortField) {
        return new DoubleMultiValuesToSingleValuesSourceComparatorSource( numHits, sortField );
    }

    private class DoubleMultiValuesToSingleValuesSourceValues extends MultiValuesToSingleValuesSourceValues {

        public DoubleMultiValuesToSingleValuesSourceValues(LeafReaderContext context, SortField sortField) throws IOException {
            super( context, sortField );
        }

        @Override
        public NumericDocValues getRawDoubleValues() throws IOException {
            return getRawValues( NumericDocValues.class );
        }
    }

    private class DoubleMultiValuesToSingleValuesSourceComparatorSource