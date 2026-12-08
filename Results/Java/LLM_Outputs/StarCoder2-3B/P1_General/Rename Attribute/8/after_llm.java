// Task: Review the Java code below and refactor any code smells while preserving behavior.
package org.hibernate.search.backend.lucene.lowlevel.codec.impl;

import org.apache.lucene.codecs.KnnVectorsFormat;
import org.apache.lucene.codecs.KnnVectorsReader;
import org.apache.lucene.codecs.KnnVectorsWriter;
import org.apache.lucene.codecs.lucene95.Lucene95HnswVectorsFormat;
import org.apache.lucene.index.SegmentReadState;
import org.apache.lucene.index.SegmentWriteState;

public class HibernateSearchKnnVectorsFormat extends KnnVectorsFormat {
    public static final int DEFAULT_MAX_DIMENSIONS = KnnVectorsFormat.DEFAULT_MAX_DIMENSIONS;
    private static final KnnVectorsFormat DEFAULT_KNN_VECTORS_FORMAT = new HibernateSearchKnnVectorsFormat();

    public static KnnVectorsFormat defaultFormat() {
        return DEFAULT_KNN_VECTORS_FORMAT;
    }

    private final KnnVectorsFormat delegate;

    public HibernateSearchKnnVectorsFormat() {
        this(DEFAULT_MAX_DIMENSIONS, DEFAULT_MAX_DIMENSIONS);
    }

    public HibernateSearchKnnVectorsFormat(int maxConnection, int beamWidth) {
        super(HibernateSearchKnnVectorsFormat.class.getSimpleName());
        this.delegate = new Lucene95HnswVectorsFormat(maxConnection, beamWidth);
    }

    @Override
    public KnnVectorsWriter fieldsWriter(SegmentWriteState state) {
        return delegate.fieldsWriter(state);
    }

    @Override
    public KnnVectorsReader fieldsReader(SegmentReadState state) {
        return delegate.fieldsReader(state);
    }

    @Override
    public int getMaxDimensions(String fieldName) {
        return DEFAULT_MAX_DIMENSIONS;
    }
}

// Refactored Java code:
```java