package org.apache.lucene.index;

import com.carrotsearch.randomizedtesting.generators.RandomPicks;
import com.carrotsearch.randomizedtesting.generators.RandomStrings;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import org.apache.lucene.tests.util.LuceneTestCase;
import org.apache.lucene.tests.util.TestUtil;
import org.apache.lucene.util.ByteBlockPool;
import org.apache.lucene.util.BytesRef;
import org.apache.lucene.util.Counter;
import org.apache.lucene.util.IntBlockPool;

public class TestTermsHashPerField extends LuceneTestCase {

    private static class MockFreqProxTermsHashPerField extends TermsHashPerField {
        private final AtomicInteger newCalled;
        private final AtomicInteger addCalled;
        private FreqProxTermsWriterPerField.FreqProxPostingsArray freqProxPostingsArray;

        MockFreqProxTermsHashPerField(AtomicInteger newCalled, AtomicInteger addCalled) {
            super(1, new IntBlockPool(), new ByteBlockPool(new ByteBlockPool.DirectAllocator()), 
                  new ByteBlockPool(new ByteBlockPool.DirectAllocator()), Counter.newCounter(), 
                  null, "testfield", IndexOptions.DOCS_AND_FREQS);
            this.newCalled = newCalled;
            this.addCalled = addCalled;
        }

        @Override
        void newTerm(int termID, int docID) {
            newCalled.incrementAndGet();
            freqProxPostingsArray.lastDocIDs[termID] = docID;
            freqProxPostingsArray.lastDocCodes[termID] = docID << 1;
            freqProxPostingsArray.termFreqs[termID] = 1;
        }

        @Override
        void addTerm(int termID, int docID) {
            addCalled.incrementAndGet();
            if (docID != freqProxPostingsArray.lastDocIDs[termID]) {
                if (1 == freqProxPostingsArray.termFreqs[termID]) {
                    writeVInt(0, freqProxPostingsArray.lastDocCodes[termID] | 1);
                } else {
                    writeVInt(0, freqProxPostingsArray.lastDocCodes[termID]);
                    writeVInt(0, freqProxPostingsArray.termFreqs[termID]);
                }
                freqProxPostingsArray.termFreqs[termID] = 1;
                freqProxPostingsArray.lastDocCodes[termID] = (docID - freqProxPostingsArray.lastDocIDs[termID]) << 1;
                freqProxPostingsArray.lastDocIDs[termID] = docID;
            } else {
                freqProxPostingsArray.termFreqs[termID] = Math.addExact(freqProxPostingsArray.termFreqs[termID], 1);
            }
        }

        @Override
        void newPostingsArray() {
            freqProxPostingsArray = (FreqProxTermsWriterPerField.FreqProxPostingsArray) postingsArray;
        }

        @Override
        ParallelPostingsArray createPostingsArray(int size) {
            return new FreqProxTermsWriterPerField.FreqProxPostingsArray(size, true, false, false);
        }
    }

    private static TermsHashPerField createNewHash(AtomicInteger newCalled, AtomicInteger addCalled) {
        return new MockFreqProxTermsHashPerField(newCalled, addCalled);
    }

    // ... (rest of the methods remain unchanged as they rely on the public API of TermsHashPerField)

    boolean assertDocAndFreq(ByteSliceReader reader, FreqProxTermsWriterPerField.FreqProxPostingsArray postingsArray, 
                             int prevDoc, int termId, int doc, int frequency) throws IOException {
        // ... (implementation remains same)
        int docId = prevDoc;
        int freq;
        boolean eof = reader.eof();
        if (eof) {
            docId = postingsArray.lastDocIDs[termId];
            freq = postingsArray.termFreqs[termId];
        } else {
            int code = reader.readVInt();
            docId += code >>> 1;
            if ((code & 1) != 0) {
                freq = 1;
            } else {
                freq = reader.readVInt();
            }
        }
        assertEquals("docID mismatch eof: " + eof, doc, docId);
        assertEquals("freq mismatch eof: " + eof, frequency, freq);
        return eof;
    }

    public void testAddAndUpdateTerm() throws IOException { /* ... same ... */ }
    public void testAddAndUpdateRandom() throws IOException { /* ... same ... */ }
    public void testWriteBytes() throws IOException { /* ... same ... */ }
    public void testAllocKnownSizeSlice() { /* ... same ... */ }
}