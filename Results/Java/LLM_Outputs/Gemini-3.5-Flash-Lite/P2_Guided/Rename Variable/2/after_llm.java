/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.commons.io.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;

import org.junit.jupiter.api.Test;

/**
 * Tests {@link NullInputStream}.
 */
public class NullInputStreamTest {

    private static final class TestNullInputStream extends NullInputStream {
        public TestNullInputStream(final int size) {
            super(size);
        }

        public TestNullInputStream(final int size, final boolean markSupported, final boolean throwEofException) {
            super(size, markSupported, throwEofException);
        }

        @Override
        protected int processByte() {
            return (int) getPosition() - 1;
        }

        @Override
        protected void processBytes(final byte[] destinationBytes, final int arrayOffset, final int length) {
            final int startPos = (int) getPosition() - length;
            for (int i = arrayOffset; i < length; i++) {
                destinationBytes[i] = (byte) (startPos + i);
            }
        }

    }

    // Use the same message as in java.io.InputStream.reset() in OpenJDK 8.0.275-1.
    private static final String MARK_RESET_NOT_SUPPORTED = "mark/reset not supported";

    @Test
    public void testEOFException() throws Exception {
        try (InputStream inputStream = new TestNullInputStream(2, false, true)) {
            assertEquals(0, inputStream.read(), "Read 1");
            assertEquals(1, inputStream.read(), "Read 2");
            assertThrows(EOFException.class, () -> inputStream.read());
        }
    }

    @Test
    public void testMarkAndReset() throws Exception {
        int currentPosition = 0;
        final int readLimit = 10;
        try (InputStream inputStream = new TestNullInputStream(100, true, false)) {

            assertTrue(inputStream.markSupported(), "Mark Should be Supported");

            // No Mark
            final IOException noMarkException = assertThrows(IOException.class, inputStream::reset);
            assertEquals("No position has been marked", noMarkException.getMessage(), "No Mark IOException message");

            for (; currentPosition < 3; currentPosition++) {
                assertEquals(currentPosition, inputStream.read(), "Read Before Mark [" + currentPosition + "]");
            }

            // Mark
            inputStream.mark(readLimit);

            // Read further
            for (int i = 0; i < 3; i++) {
                assertEquals(currentPosition + i, inputStream.read(), "Read After Mark [" + i + "]");
            }

            // Reset
            inputStream.reset();

            // Read From marked position
            for (int i = 0; i < readLimit + 1; i++) {
                assertEquals(currentPosition + i, inputStream.read(), "Read After Reset [" + i + "]");
            }

            // Reset after read limit passed
            final IOException resetException = assertThrows(IOException.class, inputStream::reset, "Read limit exceeded, expected IOException");
            assertEquals("Marked position [" + currentPosition + "] is no longer valid - passed the read limit [" + readLimit + "]", resetException.getMessage(),
                    "Read limit IOException message");
        }
    }

    @Test
    public void testMarkNotSupported() throws Exception {
        final InputStream inputStream = new TestNullInputStream(100, false, true);
        assertFalse(inputStream.markSupported(), "Mark Should NOT be Supported");

        final UnsupportedOperationException markException = assertThrows(UnsupportedOperationException.class, () -> inputStream.mark(5));
        assertEquals(MARK_RESET_NOT_SUPPORTED, markException.getMessage(), "mark() error message");

        final UnsupportedOperationException resetException = assertThrows(UnsupportedOperationException.class, inputStream::reset);
        assertEquals(MARK_RESET_NOT_SUPPORTED, resetException.getMessage(), "reset() error message");
        inputStream.close();
    }

    @Test
    public void testRead() throws Exception {
        final int streamSize = 5;
        final InputStream inputStream = new TestNullInputStream(streamSize);
        for (int i = 0; i < streamSize; i++) {
            assertEquals(streamSize - i, inputStream.available(), "Check Size [" + i + "]");
            assertEquals(i, inputStream.read(), "Check Value [" + i + "]");
        }
        assertEquals(0, inputStream.available(), "Available after contents all read");

        // Check available is zero after End of file
        assertEquals(-1, inputStream.read(), "End of File");
        assertEquals(0, inputStream.available(), "Available after End of File");

        // Test reading after the end of file
        final IOException ioException = assertThrows(IOException.class, inputStream::read);
        assertEquals("Read after end of file", ioException.getMessage());

        // Close - should reset
        inputStream.close();
        assertEquals(streamSize, inputStream.available(), "Available after close");
    }

    @Test
    public void testReadByteArray() throws Exception {
        final byte[] bufferBytes = new byte[10];
        final InputStream inputStream = new TestNullInputStream(15);

        // Read into array
        final int firstReadCount = inputStream.read(bufferBytes);
        assertEquals(bufferBytes.length, firstReadCount, "Read 1");
        for (int i = 0; i < firstReadCount; i++) {
            assertEquals(i, bufferBytes[i], "Check Bytes 1");
        }

        // Read into array
        final int secondReadCount = inputStream.read(bufferBytes);
        assertEquals(5, secondReadCount, "Read 2");
        for (int i = 0; i < secondReadCount; i++) {
            assertEquals(firstReadCount + i, bufferBytes[i], "Check Bytes 2");
        }

        // End of File
        final int thirdReadCount = inputStream.read(bufferBytes);
        assertEquals(-1, thirdReadCount, "Read 3 (EOF)");

        // Test reading after the end of file
        final IOException ioException = assertThrows(IOException.class, () -> inputStream.read(bufferBytes));
        assertEquals("Read after end of file", ioException.getMessage());

        // reset by closing
        inputStream.close();

        // Read into array using offset & length
        final int targetOffset = 2;
        final int targetLength = 4;
        final int fifthReadCount = inputStream.read(bufferBytes, targetOffset, targetLength);
        assertEquals(targetLength, fifthReadCount, "Read 5");
        for (int i = targetOffset; i < targetLength; i++) {
            assertEquals(i, bufferBytes[i], "Check Bytes 2");
        }
    }

    @Test
    public void testSkip() throws Exception {
        try (InputStream inputStream = new TestNullInputStream(10, true, false)) {
            assertEquals(0, inputStream.read(), "Read 1");
            assertEquals(1, inputStream.read(), "Read 2");
            assertEquals(5, inputStream.skip(5), "Skip 1");
            assertEquals(7, inputStream.read(), "Read 3");
            assertEquals(2, inputStream.skip(5), "Skip 2"); // only 2 left to skip
            assertEquals(-1, inputStream.skip(5), "Skip 3 (EOF)"); // End of file

            final IOException ioException = assertThrows(IOException.class, () -> inputStream.skip(5), "Expected IOException for skipping after end of file");
            assertEquals("Skip after end of file", ioException.getMessage(), "Skip after EOF IOException message");
        }
    }
}