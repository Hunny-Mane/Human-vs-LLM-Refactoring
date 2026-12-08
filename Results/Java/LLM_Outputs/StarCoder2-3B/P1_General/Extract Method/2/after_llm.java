// Task: Review the Java code below and refactor any code smells while preserving behavior.
package org.apache.commons.io.input;

import static org.apache.commons.io.IOUtils.EOF;

import java.io.IOException;
import java.io.InputStream;

/**
 * A closed InputStream that returns EOF on read().
 */
public class ClosedInputStream extends InputStream {

     /**
      * Singleton instance.
      */
     public static final ClosedInputStream CLOSED_INPUT_STREAM = new ClosedInputStream();

     /**
      * Singleton instance.
      */
     public static final ClosedInputStream INSTANCE = new ClosedInputStream();

     /**
      * Returns EOF.
      *
      * @return EOF
      */
     @Override
     public int read() throws IOException {
         return EOF;
     }

     /**
      * Returns EOF.
      *
      * @param b  the buffer to read into
      * @return EOF
      */
     @Override
     public int read(final byte[] b) throws IOException {
         return EOF;
     }

     /**
      * Returns EOF.
      *
      * @param b  the buffer to read into
      * @param off  the offset into the buffer
      * @param len  the length of the buffer
      * @return EOF
      */
     @Override
     public int read(final byte[] b, final int off, final int len) throws IOException {
         return EOF;
     }

     /**
      * Returns EOF.
      *
      * @return EOF
      */
     @Override
     public int available() throws IOException {
         return EOF;
     }

     /**
      * Throws an IOException.
      *
      * @throws IOException  always
      */
     @Override
     public void close() throws IOException {
         throw new IOException("closed");
     }

     /**
      * Throws an IOException.
      *
      * @param  timeout  ignored
      * @throws IOException  always
      */
     @Override
     public void close(final int timeout) throws IOException {
         throw new IOException("closed");
     }

     /**
      * Throws an IOException.
      *
      * @throws IOException  always
      */
     @Override
     public void mark(final int readlimit) {
         throw new IOException("closed");
     }

     /**
      * Throws an IOException.
      *
      * @throws IOException  always
      */
     @Override
     public void reset() throws IOException {
         throw new IOException("closed");
     }

     /**
      * Throws an IOException.
      *
      * @return  always false
      */
     @Override
     public boolean markSupported() {
         return false;
     }

}

// Refactored Java code: