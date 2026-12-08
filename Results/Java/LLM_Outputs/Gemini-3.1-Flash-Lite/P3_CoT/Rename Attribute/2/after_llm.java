package org.apache.commons.io.input;

import static org.apache.commons.io.IOUtils.EOF;

import java.io.IOException;
import java.io.InputStream;

import org.apache.commons.io.IOUtils;
import org.apache.commons.io.build.AbstractStreamBuilder;

/**
 * Reads bytes up to a maximum count, if its count goes above that, it stops.
 * <p>
 * This is useful to wrap {@code ServletInputStream}s. The {@code ServletInputStream} will block if you try to read content from it that isn't there, because it
 * doesn't know whether the content hasn't arrived yet or whether the content has finished. So, one of these, initialized with the {@code Content-Length} sent
 * in the {@code ServletInputStream}'s header, will stop it blocking, providing it's been sent with a correct content length.
 * </p>
 *
 * @since 2.0
 */
public class BoundedInputStream extends ProxyInputStream {

    /**
     * Builds a new {@link BoundedInputStream} instance.
     *
     * <h2>Using NIO</h2>
     *
     * <pre>{@code
     * BoundedInputStream s = BoundedInputStream.builder().setPath(Paths.get("MyFile.xml")).setMaxCount(1024).setPropagateClose(false).get();
     * }
     * </pre>
     *
     * <h2>Using IO</h2>
     *
     * <pre>{@code
     * BoundedInputStream s = BoundedInputStream.builder().setFile(new File("MyFile.xml")).setMaxCount(1024).setPropagateClose(false).get();
     * }
     * </pre>
     *
     * @since 2.16.0
     */
    public static class Builder extends AbstractStreamBuilder<BoundedInputStream, Builder> {

        /** The max count of bytes to read. */
        private long maxCount = EOF;

        /** Flag if close should be propagated. */
        private boolean propagateClose = true;

        @SuppressWarnings("resource")
        @Override
        public BoundedInputStream get() throws IOException {
            return new BoundedInputStream(getInputStream(), maxCount, propagateClose);
        }

        /**
         * Sets the maximum number of bytes to return.
         * <p>
         * Default is {@value IOUtils#EOF}.
         * </p>
         *
         * @param maxCount The maximum number of bytes to return.
         * @return this.
         */
        public Builder setMaxCount(final long maxCount) {
            this.maxCount = maxCount;
            return this;
        }

        /**
         * Sets whether the {@link #close()} method should propagate to the underling {@link InputStream}.
         * <p>
         * Default is true.
         * </p>
         *
         * @param propagateClose {@code true} if calling {@link #close()} propagates to the {@code close()} method of the underlying stream or {@code false} if
         *                       it does not.
         * @return this.
         */
        public Builder setPropagateClose(final boolean propagateClose) {
            this.propagateClose = propagateClose;
            return this;
        }

    }

    public static Builder builder() {
        return new Builder();
    }

    /** The max count of bytes to read. */
    private final long maxCount;

    /** Flag if close should be propagated. */
    private boolean propagateClose = true;

    @Deprecated
    public BoundedInputStream(final InputStream in) {
        this(in, EOF);
    }

    @Deprecated
    public BoundedInputStream(final InputStream inputStream, final long maxCount) {
        this(inputStream, maxCount, true);
    }

    @SuppressWarnings("resource")
    private BoundedInputStream(final InputStream inputStream, final long maxCount, final boolean propagateClose) {
        super(new CountingInputStream(inputStream));
        this.maxCount = maxCount;
        this.propagateClose = propagateClose;
    }

    private CountingInputStream getCountingInputStream() {
        return (CountingInputStream) in;
    }

    @Override
    public int available() throws IOException {
        if (isMaxCountReached()) {
            onMaxCountReached(maxCount, getCount());
            return 0;
        }
        return in.available();
    }

    @Override
    public void close() throws IOException {
        if (propagateClose) {
            in.close();
        }
    }

    public long getCount() {
        return getCountingInputStream().getByteCount();
    }

    public long getMaxCount() {
        return maxCount;
    }

    @Deprecated
    public long getMaxLength() {
        return maxCount;
    }

    public long getRemaining() {
        return getMaxCount() - getCount();
    }

    private boolean isMaxCountReached() {
        return maxCount >= 0 && getCount() >= maxCount;
    }

    public boolean isPropagateClose() {
        return propagateClose;
    }

    @Override
    public synchronized void mark(final int readLimit) {
        in.mark(readLimit);
    }

    @Override
    public boolean markSupported() {
        return in.markSupported();
    }

    @SuppressWarnings("unused")
    protected void onMaxCountReached(final long maxCount, final long count) throws IOException {
        // for subclasses
    }

    @Override
    public int read() throws IOException {
        if (isMaxCountReached()) {
            onMaxCountReached(maxCount, getCount());
            return EOF;
        }
        return super.read();
    }

    @Override
    public int read(final byte[] b) throws IOException {
        return read(b, 0, b.length);
    }

    @Override
    public int read(final byte[] b, final int off, final int len) throws IOException {
        if (isMaxCountReached()) {
            onMaxCountReached(maxCount, getCount());
            return EOF;
        }
        return super.read(b, off, (int) toReadLen(len));
    }

    @Override
    public synchronized void reset() throws IOException {
        in.reset();
    }

    @Deprecated
    public void setPropagateClose(final boolean propagateClose) {
        this.propagateClose = propagateClose;
    }

    @Override
    public long skip(final long n) throws IOException {
        return super.skip(toReadLen(n));
    }

    private long toReadLen(final long len) {
        return maxCount >= 0 ? Math.min(len, maxCount - getCount()) : len;
    }

    @Override
    public String toString() {
        return in.toString();
    }
}