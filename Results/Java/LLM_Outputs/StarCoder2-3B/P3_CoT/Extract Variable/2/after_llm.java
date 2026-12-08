```
// Task: Step 1 - Identify code smells for Extract Variable. Step 2 - Refactor the Java code below while preserving behavior.
package org.apache.commons.io.input;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

import org.apache.commons.io.IOUtils;

public class BoundedInputStream extends InputStream {

    private final InputStream in;
    private final int max;
    private int count;
    private int remaining;

    public BoundedInputStream(final InputStream in, final int max) {
        this.in = in;
        this.max = max;
        this.count = 0;
        this.remaining = max;
    }

    @Override
    public int read() throws IOException {
        if (remaining == 0) {
            return -1;
        }
        final int b = in.read();
        if (b == -1) {
            return b;
        }
        count++;
        remaining--;
        return b;
    }

    @Override
    public int read(final byte[] b, final int off, final int len) throws IOException {
        if (remaining == 0) {
            return -1;
        }
        final int read = in.read(b, off, len);
        if (read == -1) {
            return read;
        }
        count += read;
        remaining -= read;
        return read;
    }

    @Override
    public int available() throws IOException {
        return in.available();
    }

    @Override
    public void close() throws IOException {
        in.close();
    }

    @Override
    public void mark(final int readlimit) {
        in.mark(readlimit);
    }

    @Override
    public boolean markSupported() {
        return in.markSupported();
    }

    @Override
    public int read(final byte[] b) throws IOException {
        return read(b, 0, b.length);
    }

    @Override
    public int read() throws IOException {
        return read(new byte[1]);
    }

    @Override
    public synchronized void reset() throws IOException {
        in.reset();
    }

    @Override
    public long skip(final long n) throws IOException {
        return in.skip(n);
    }

    @Override
    public void write(final int b) throws IOException {
        in.write(b);
    }

    @Override
    public void write(final byte[] b, final int off, final int len) throws IOException {
        in.write(b, off, len);
    }

    @Override
    public void write(final byte[] b) throws IOException {
        in.write(b);
    }

    @Override
    public void flush() throws IOException {
        in.flush();
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final OutputStream out) throws IOException {
        in.write(b, off, len, out);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2) throws IOException {
        in.write(b, off, len, off2, len2);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final OutputStream out) throws IOException {
        in.write(b, off, len, off2, len2, out);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final OutputStream out) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, out);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final OutputStream out) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, out);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final OutputStream out) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5, out);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final int off6, final int len6) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5, off6, len6);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final int off6, final int len6, final OutputStream out) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5, off6, len6, out);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final int off6, final int len6, final int off7, final int len7) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5, off6, len6, off7, len7);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final int off6, final int len6, final int off7, final int len7, final OutputStream out) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5, off6, len6, off7, len7, out);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final int off6, final int len6, final int off7, final int len7, final int off8, final int len8) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5, off6, len6, off7, len7, off8, len8);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final int off6, final int len6, final int off7, final int len7, final int off8, final int len8, final OutputStream out) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5, off6, len6, off7, len7, off8, len8, out);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final int off6, final int len6, final int off7, final int len7, final int off8, final int len8, final int off9, final int len9) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5, off6, len6, off7, len7, off8, len8, off9, len9);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final int off6, final int len6, final int off7, final int len7, final int off8, final int len8, final int off9, final int len9, final OutputStream out) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5, off6, len6, off7, len7, off8, len8, off9, len9, out);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final int off6, final int len6, final int off7, final int len7, final int off8, final int len8, final int off9, final int len9, final int off10, final int len10) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5, off6, len6, off7, len7, off8, len8, off9, len9, off10, len10);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final int off6, final int len6, final int off7, final int len7, final int off8, final int len8, final int off9, final int len9, final int off10, final int len10, final OutputStream out) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5, off6, len6, off7, len7, off8, len8, off9, len9, off10, len10, out);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final int off6, final int len6, final int off7, final int len7, final int off8, final int len8, final int off9, final int len9, final int off10, final int len10, final int off11, final int len11) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5, off6, len6, off7, len7, off8, len8, off9, len9, off10, len10, off11, len11);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final int off6, final int len6, final int off7, final int len7, final int off8, final int len8, final int off9, final int len9, final int off10, final int len10, final int off11, final int len11, final OutputStream out) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5, off6, len6, off7, len7, off8, len8, off9, len9, off10, len10, off11, len11, out);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final int off6, final int len6, final int off7, final int len7, final int off8, final int len8, final int off9, final int len9, final int off10, final int len10, final int off11, final int len11, final int off12, final int len12) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5, off6, len6, off7, len7, off8, len8, off9, len9, off10, len10, off11, len11, off12, len12);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final int off6, final int len6, final int off7, final int len7, final int off8, final int len8, final int off9, final int len9, final int off10, final int len10, final int off11, final int len11, final int off12, final int len12, final OutputStream out) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5, off6, len6, off7, len7, off8, len8, off9, len9, off10, len10, off11, len11, off12, len12, out);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final int off6, final int len6, final int off7, final int len7, final int off8, final int len8, final int off9, final int len9, final int off10, final int len10, final int off11, final int len11, final int off12, final int len12, final int off13, final int len13) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5, off6, len6, off7, len7, off8, len8, off9, len9, off10, len10, off11, len11, off12, len12, off13, len13);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final int off6, final int len6, final int off7, final int len7, final int off8, final int len8, final int off9, final int len9, final int off10, final int len10, final int off11, final int len11, final int off12, final int len12, final int off13, final int len13, final OutputStream out) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5, off6, len6, off7, len7, off8, len8, off9, len9, off10, len10, off11, len11, off12, len12, off13, len13, out);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final int off6, final int len6, final int off7, final int len7, final int off8, final int len8, final int off9, final int len9, final int off10, final int len10, final int off11, final int len11, final int off12, final int len12, final int off13, final int len13, final int off14, final int len14) throws IOException {
        in.write(b, off, len, off2, len2, off3, len3, off4, len4, off5, len5, off6, len6, off7, len7, off8, len8, off9, len9, off10, len10, off11, len11, off12, len12, off13, len13, off14, len14);
    }

    @Override
    public void write(final byte[] b, final int off, final int len, final int off2, final int len2, final int off3, final int len3, final int off4, final int len4, final int off5, final int len5, final