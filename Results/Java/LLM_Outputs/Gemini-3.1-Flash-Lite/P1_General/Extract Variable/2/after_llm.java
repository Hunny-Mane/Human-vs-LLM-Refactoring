package org.apache.commons.io.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.util.concurrent.atomic.AtomicBoolean;

import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link BoundedInputStream}.
 */
public class BoundedInputStreamTest {

    private void compare(final String msg, final byte[] expected, final byte[] actual) {
        assertEquals(expected.length, actual.length, msg + " length");
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], actual[i], msg + " byte[" + i + "]");
        }
    }

    private void assertBoundedStreamState(final BoundedInputStream bounded, final long expectedMax, final long expectedCount, final String msg) {
        assertEquals(expectedMax, bounded.getMaxLength(), msg + " MaxLength");
        assertEquals(expectedCount, bounded.getCount(), msg + " Count");
        assertEquals(expectedMax - expectedCount, bounded.getRemaining(), msg + " Remaining");
    }

    @Test
    public void testOnMaxLength() throws Exception {
        final byte[] helloWorld = "Hello World".getBytes();
        final byte[] hello = "Hello".getBytes();
        final AtomicBoolean boolRef = new AtomicBoolean();

        // limit = length
        testOnMaxLengthScenario(helloWorld, helloWorld.length, true, boolRef);

        // limit > length
        testOnMaxLengthScenario(helloWorld, helloWorld.length + 1, false, boolRef);

        // limit < length
        testOnMaxLengthScenario(helloWorld, hello.length, true, boolRef);
    }

    private void testOnMaxLengthScenario(final byte[] data, final long limit, final boolean expectedBool, final AtomicBoolean boolRef) throws Exception {
        boolRef.set(false);
        final BoundedInputStream bounded = new BoundedInputStream(new ByteArrayInputStream(data), limit) {
            @Override
            protected void onMaxLength(final long max, final long readCount) {
                boolRef.set(true);
            }
        };

        assertBoundedStreamState(bounded, limit, 0, "Initial state");
        
        int readCount = 0;
        int expectedReadLimit = (int) Math.min(data.length, limit);
        for (int i = 0; i < expectedReadLimit; i++) {
            assertEquals(data[i], bounded.read(), "byte[" + i + "]");
            readCount++;
            assertBoundedStreamState(bounded, limit, readCount, "During read");
        }
        
        assertEquals(-1, bounded.read(), "End of stream");
        assertBoundedStreamState(bounded, limit, readCount, "Final state");
        assertEquals(expectedBool, boolRef.get(), "onMaxLength trigger state");
    }

    @Test
    public void testReadArray() throws Exception {
        final byte[] helloWorld = "Hello World".getBytes();
        final byte[] hello = "Hello".getBytes();

        compare("limit = -1", helloWorld, IOUtils.toByteArray(new BoundedInputStream(new ByteArrayInputStream(helloWorld))));
        compare("limit = 0", IOUtils.EMPTY_BYTE_ARRAY, IOUtils.toByteArray(new BoundedInputStream(new ByteArrayInputStream(helloWorld), 0)));
        compare("limit = length", helloWorld, IOUtils.toByteArray(new BoundedInputStream(new ByteArrayInputStream(helloWorld), helloWorld.length)));
        compare("limit > length", helloWorld, IOUtils.toByteArray(new BoundedInputStream(new ByteArrayInputStream(helloWorld), helloWorld.length + 1)));
        compare("limit < length", hello, IOUtils.toByteArray(new BoundedInputStream(new ByteArrayInputStream(helloWorld), helloWorld.length - 6)));
    }

    @Test
    public void testReadSingle() throws Exception {
        final byte[] helloWorld = "Hello World".getBytes();
        final byte[] hello = "Hello".getBytes();

        assertReadSingle(helloWorld, helloWorld.length, "limit = length");
        assertReadSingle(helloWorld, helloWorld.length + 1, "limit > length");
        assertReadSingle(helloWorld, hello.length, "limit < length");
    }

    private void assertReadSingle(final byte[] data, final long limit, final String msg) throws Exception {
        final BoundedInputStream bounded = new BoundedInputStream(new ByteArrayInputStream(data), limit);
        int expectedReadLimit = (int) Math.min(data.length, limit);
        for (int i = 0; i < expectedReadLimit; i++) {
            assertEquals(data[i], bounded.read(), msg + " byte[" + i + "]");
        }
        assertEquals(-1, bounded.read(), msg + " end");
    }
}