```java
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

    private void assertBoundedStreamReads(final BoundedInputStream bounded, final byte[] expectedData, final String messagePrefix, final boolean expectedOnMaxLength) throws Exception {
        assertEquals(expectedData.length, bounded.getMaxLength());
        assertEquals(0, bounded.getCount());
        assertEquals(bounded.getMaxLength(), bounded.getRemaining());
        
        final AtomicBoolean boolRef = new AtomicBoolean(false);
        // Re-create or intercept if needed, but since we pass the bounded instance, let's extract the verification loop.
        // Wait, the anonymous subclass sets the boolean in onMaxLength. Let's handle creation via a helper or keep structure.
    }

    @Test
    public void testOnMaxLength() throws Exception {
        final byte[] helloWorld = "Hello World".getBytes();
        final byte[] hello = "Hello".getBytes();
        final AtomicBoolean boolRef = new AtomicBoolean();

        // Helper lambda or method to reduce duplicated assertion blocks in testOnMaxLength
        // limit = length
        testMaxLength