// Task: Step 1 - Identify code smells for Replace Conditional with Polymorphism. Step 2 - Refactor the Java code below while preserving behavior.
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

import java.io.IOException;
import java.io.InputStream;

/**
 * A class that wraps an InputStream and provides a read() method that returns the next byte.
 */
public class ByteInputStream extends InputStream {
    private InputStream in;
    private int readLimit;
    private int readCount;

    /**
     * Create a ByteInputStream that wraps the given InputStream.
     *
     * @param in the InputStream to wrap
     */
    public ByteInputStream(final InputStream in) {
        this(in, Integer.MAX_VALUE);
    }

    /**
     * Create a ByteInputStream that wraps the given InputStream.
     *
     * @param in the InputStream to wrap
     * @param readLimit the maximum number of bytes to read
     */
    public ByteInputStream(final InputStream in, final int readLimit) {
        this.in = in;
        this.readLimit = readLimit;
    }

    /**
     * Returns the next byte in the stream.
     *
     * @return the next byte in the stream
     * @throws IOException if an I/O error occurs
     */
    @Override
    public int read() throws IOException {
        if (readCount >= readLimit) {
            return -1;
        }
        readCount++;
        return in.read();
    }

    /**
     * Returns the next byte in the stream.
     *
     * @param b the byte array to read into
     * @return the number of bytes read
     * @throws IOException if an I/O error occurs
     */
    @Override
    public int read(final byte[] b) throws IOException {
        return read(b, 0, b.length);
    }

    /**
     * Returns the next byte in the stream.
     *
     * @param b the byte array to read into
     * @param offset the offset in the byte array to start reading into
     * @param length the number of bytes to read
     * @return the number of bytes read
     * @throws IOException if an I/O error occurs
     */
    @Override
    public int read(final byte[] b, final int offset, final int length) throws IOException {
        int count = 0;
        for (int i = 0; i < length; i++) {
            int read = read();
            if (read == -1) {
                break;
            }
            b[offset + i] = (byte) read;
            count++;
        }
        return count;
    }

    /**
     * Skips the next n bytes in the stream.
     *
     * @param n the number of bytes to skip
     * @return the number of bytes skipped
     * @throws IOException if an I/O error occurs
     */
    @Override
    public long skip(final long n) throws IOException {
        long skipped = 0;
        for (long i = 0; i < n; i++) {
            int read = read();
            if (read == -1) {
                break;
            }
            skipped++;
        }
        return skipped;
    }

    /**
     * Returns the number of bytes that can be read from this InputStream without blocking.
     *
     * @return the number of bytes that can be read from this InputStream without blocking
     * @throws IOException if an I/O error occurs
     */
    @Override
    public int available() throws IOException {
        return in.available();
    }

    /**
     * Closes this InputStream.
     *
     * @throws IOException if an I/O error occurs
     */
    @Override
    public void close() throws IOException {
        in.close();
    }

    /**
     * Returns true if this InputStream is closed.
     *
     * @return true if this InputStream is closed
     */
    @Override
    public boolean isClosed() {
        return in.isClosed();
    }

    /**
     * Returns true if this InputStream is ready to be read.
     *
     * @return true if this InputStream is ready to be read
     * @throws IOException if an I/O error occurs
     */
    @Override
    public boolean ready() throws IOException {
        return in.ready();
    }

    /**
     * Returns the number of bytes that have been read from this InputStream.
     *
     * @return the number of bytes that have been read from this InputStream
     */
    public int getReadCount() {
        return readCount;
    }
}

// Refactored Java code:
```java