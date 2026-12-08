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

    private static TermsHashPerField createNewHash(AtomicInteger newCalled, AtomicInteger addCalled) {
        IntBlockPool intBlockPool = new IntBlockPool();
        ByteBlockPool byteBlockPool = new ByteBlockPool(new ByteBlockPool.DirectAllocator());
        ByteBlockPool termBlockPool = new ByteBlockPool(new ByteBlockPool.DirectAllocator());

        return new TermsHashPerField(
                1,
                intBlockPool,
                byteBlockPool,
                termBlockPool,
                Counter.newCounter(),
                null,
                "testfield",
                IndexOptions.DOCS_AND_FREQS) {

            private FreqProxTermsWriterPerField.FreqProxPostingsArray freqProxPostingsArray;

            @Override
            void newTerm(int termID, int docID) {
                newCalled.incrementAndGet();
                FreqProxTermsWriterPerField.FreqProxPostingsArray postings = freqProxPostingsArray;
                postings.lastDocIDs[termID] = docID;
                postings.lastDocCodes[termID] = docID << 1;
                postings.termFreqs[termID] = 1;
            }

            @Override
            void addTerm(int termID, int docID) {
                addCalled.incrementAndGet();
                FreqProxTermsWriterPerField.FreqProxPostingsArray postings = freqProxPostingsArray;
                if (docID != postings.lastDocIDs[termID]) {
                    if (1 == postings.termFreqs[termID]) {
                        writeVInt(0, postings.lastDocCodes[termID] | 1);
                    } else {
                        writeVInt(0, postings.lastDocCodes[termID]);
                        writeVInt(0, postings.termFreqs[termID]);
                    }
                    postings.termFreqs[termID] = 1;
                    postings.lastDocCodes[termID] = (docID - postings.lastDocIDs[termID]) << 1;
                    postings.lastDocIDs[termID] = docID;
                } else {
                    postings.termFreqs[termID] = Math.addExact(postings.termFreqs[termID], 1);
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
        };
    }

    boolean assertDocAndFreq(
            ByteSliceReader reader,
            FreqProxTermsWriterPerField.FreqProxPostingsArray postingsArray,
            int prevDoc,
            int termId,
            int doc,
            int frequency)
            throws IOException {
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

    public void testAddAndUpdateTerm() throws IOException {
        AtomicInteger newCalled = new AtomicInteger(0);
        AtomicInteger addCalled = new AtomicInteger(0);
        TermsHashPerField hash = createNewHash(newCalled, addCalled);
        hash.start(null, true);

        hash.add(newBytesRef("start"), 0);
        hash.add(newBytesRef("foo"), 0);
        hash.add(newBytesRef("bar"), 0);
        hash.finish();
        hash.add(newBytesRef("bar"), 1);
        hash.add(newBytesRef("foobar"), 1);
        hash.add(newBytesRef("bar"), 1);
        hash.add(newBytesRef("bar"), 1);
        hash.add(newBytesRef("foobar"), 1);
        hash.add(newBytesRef("verylongfoobarbaz"), 1);
        hash.finish();
        hash.add(newBytesRef("verylongfoobarbaz"), 2);
        hash.add(newBytesRef("boom"), 2);
        hash.finish();
        hash.add(newBytesRef("verylongfoobarbaz"), 3);
        hash.add(newBytesRef("end"), 3);
        hash.finish();

        assertEquals(7, newCalled.get());
        assertEquals(6, addCalled.get());
        final ByteSliceReader reader = new ByteSliceReader();
        
        int[][] testCases = {
            {0, 0, 0, 1, 1}, // tid, prevDoc, doc, freq, eofExpected
            {1, 0, 0, 1, 1},
            {2, 0, 0, 1, 0},
            {2, 2, 1, 3, 1},
            {3, 0, 1, 2, 1},
            {4, 0, 1, 1, 0},
            {4, 1, 2, 1, 0},
            {4, 2, 3, 1, 1},
            {5, 0, 2, 1, 1},
            {6, 0, 3, 1, 1}
        };

        for (int[] tc : testCases) {
            hash.initReader(reader, tc[0], 0);
            boolean eof = assertDocAndFreq(reader, (FreqProxTermsWriterPerField.FreqProxPostingsArray) hash.postingsArray, tc[1], tc[0], tc[2], tc[3]);
            assertEquals(tc[4] == 1, eof);
        }
    }

    public void testAddAndUpdateRandom() throws IOException {
        AtomicInteger newCalled = new AtomicInteger(0);
        AtomicInteger addCalled = new AtomicInteger(0);
        TermsHashPerField hash = createNewHash(newCalled, addCalled);
        hash.start(null, true);
        class Posting {
            int termId = -1;
            final TreeMap<Integer, Integer> docAndFreq = new TreeMap<>();
        }
        Map<BytesRef, Posting> postingMap = new HashMap<>();
        int numStrings = 1 + random().nextInt(200);
        for (int i = 0; i < numStrings; i++) {
            String randomString = RandomStrings.randomRealisticUnicodeOfCodepointLengthBetween(random(), 1, 10);
            postingMap.putIfAbsent(newBytesRef(randomString), new Posting());
        }
        List<BytesRef> bytesRefs = Arrays.asList(postingMap.keySet().toArray(new BytesRef[0]));
        Collections.sort(bytesRefs);
        int numDocs = 1 + random().nextInt(200);
        int termOrd = 0;
        for (int i = 0; i < numDocs; i++) {
            int numTerms = 1 + random().nextInt(200);
            for (int j = 0; j < numTerms; j++) {
                BytesRef ref = RandomPicks.randomFrom(random(), bytesRefs);
                Posting posting = postingMap.get(ref);
                if (posting.termId == -1) {
                    posting.termId = termOrd++;
                }
                posting.docAndFreq.merge(i, 1, Integer::sum);
                hash.add(ref, i);
            }
            hash.finish();
        }
        List<Posting> values = postingMap.values().stream().filter(x -> x.termId != -1).collect(Collectors.toList());
        Collections.shuffle(values, random());
        final ByteSliceReader reader = new ByteSliceReader();
        for (Posting p : values) {
            hash.initReader(reader, p.termId, 0);
            boolean eof = false;
            int prefDoc = 0;
            for (Map.Entry<Integer, Integer> entry : p.docAndFreq.entrySet()) {
                assertFalse("the reader must not be EOF here", eof);
                eof = assertDocAndFreq(reader, (FreqProxTermsWriterPerField.FreqProxPostingsArray) hash.postingsArray, prefDoc, p.termId, entry.getKey(), entry.getValue());
                prefDoc = entry.getKey();
            }
            assertTrue("the last posting must be EOF on the reader", eof);
        }
    }

    public void testWriteBytes() throws IOException {
        for (int i = 0; i < 100; i++) {
            TermsHashPerField hash = createNewHash(new AtomicInteger(), new AtomicInteger());
            hash.start(null, true);
            hash.add(newBytesRef("start"), 0);
            int size = TestUtil.nextInt(random(), 50000, 100000);
            byte[] randomData = new byte[size];
            random().nextBytes(randomData);
            int offset = 0;
            while (offset < randomData.length) {
                int writeLength = Math.min(randomData.length - offset, TestUtil.nextInt(random(), 1, 200));
                hash.writeBytes(0, randomData, offset, writeLength);
                offset += writeLength;
            }
            ByteSliceReader reader = new ByteSliceReader();
            reader.init(hash.bytePool, 0, hash.bytePool.byteOffset + hash.bytePool.byteUpto);
            for (byte expected : randomData) {
                assertEquals(expected, reader.readByte());
            }
        }
    }

    public void testAllocKnownSizeSlice() {
        Counter bytesUsed = Counter.newCounter();
        ByteBlockPool blockPool = new ByteBlockPool(new ByteBlockPool.DirectTrackingAllocator(bytesUsed));
        blockPool.nextBuffer();
        ByteSlicePool slicePool = new ByteSlicePool(blockPool);
        for (int i = 0; i < 100; i++) {
            int size = random().nextBoolean() ? TestUtil.nextInt(random(), 100, 1000) : TestUtil.nextInt(random(), 50000, 100000);
            byte[] randomData = new byte[size];
            random().nextBytes(randomData);

            int upto = slicePool.newSlice(ByteSlicePool.FIRST_LEVEL_SIZE);
            for (int offset = 0; offset < size; ) {
                if ((blockPool.buffer[upto] & 16) == 0) {
                    blockPool.buffer[upto++] = randomData[offset++];
                } else {
                    int offsetAndLength = slicePool.allocKnownSizeSlice(blockPool.buffer, upto);
                    int sliceLength = offsetAndLength & 0xff;
                    upto = offsetAndLength >> 8;
                    assertNotEquals(0, blockPool.buffer[upto + sliceLength - 1]);
                    assertEquals(0, blockPool.buffer[upto]);
                    int writeLength = Math.min(sliceLength - 1, size - offset);
                    System.arraycopy(randomData, offset, blockPool.buffer, upto, writeLength);
                    offset += writeLength;
                    upto += writeLength;
                }
            }
        }
    }
}