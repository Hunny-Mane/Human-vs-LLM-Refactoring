t.assertEquals(expected, actual);
    }
}
package org.apache.commons.io.build;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.apache.commons.io.IOUtils;
import org.apache.commons.io.RandomAccessFileMode;
import org.apache.commons.io.RandomAccessFiles;
import org.apache.commons.io.input.CharSequenceInputStream;
import org.apache.commons.io.input.CharSequenceReader;
import org.apache.commons.io.input.ReaderInputStream;
import org.apache.commons.io.output.WriterOutputStream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AbstractOriginTest {

    @Test
    public void testByteArrayOrigin() throws IOException {
        final byte[] expected = new byte[] { 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09 };
        final AbstractOrigin<byte[], AbstractOrigin<byte[], ByteArrayOrigin>> origin = new ByteArrayOrigin(expected);
        final byte[] actual = origin.get();
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testCharSequenceOrigin() throws IOException {
        final CharSequence expected = "Hello World!";
        final AbstractOrigin<CharSequence, AbstractOrigin<CharSequence, CharSequenceOrigin>> origin = new CharSequenceOrigin(expected);
        final CharSequence actual = origin.get();
        assertEquals(expected, actual);
    }

    @Test
    public void testFileOrigin() throws IOException {
        final FileOrigin origin = new FileOrigin(Paths.get("src/test/resources/org/apache/commons/io/build/AbstractOriginTest.java"));
        final Path path = origin.getPath();
        assertNotNull(path);
        assertTrue(path.toFile().exists());
    }

    @Test
    public void testInputStreamOrigin() throws IOException {
        final InputStream expected = new InputStream() {
            @Override
            public int read() throws IOException {
                return 0;
            }
        };
        final AbstractOrigin<InputStream, AbstractOrigin<InputStream, InputStreamOrigin>> origin = new InputStreamOrigin(expected);
        final InputStream actual = origin.get();
        assertNotNull(actual);
    }

    @Test
    public void testOutputStreamOrigin() throws IOException {
        final OutputStream expected = new OutputStream() {
            @Override
            public void write(final int b) throws IOException {
            }
        };
        final AbstractOrigin<OutputStream, AbstractOrigin<OutputStream, OutputStreamOrigin>> origin = new OutputStreamOrigin(expected);
        final OutputStream actual = origin.get();
        assertNotNull(actual);
    }

    @Test
    public void testPathOrigin() throws IOException {
        final Path expected = Paths.get("src/test/resources/org/apache/commons/io/build/AbstractOriginTest.java");
        final AbstractOrigin<Path, AbstractOrigin<Path, PathOrigin>> origin = new PathOrigin(expected);
        final Path actual = origin.get();
        assertEquals(expected, actual);
    }

    @Test
    public void testReaderOrigin() throws IOException {
        final Reader expected = new Reader() {
            @Override
            public int read(final char[] cbuf, final int off, final int len) throws IOException {
                return 0;
            }

            @Override
            public void close() throws IOException {
            }
        };
        final AbstractOrigin<Reader, AbstractOrigin<Reader, ReaderOrigin>> origin = new ReaderOrigin(expected);
        final Reader actual = origin.get();
        assertNotNull(actual);
    }

    @Test
    public void testURIOrigin() throws IOException {
        final URI expected = URI.create("file:///src/test/resources/org/apache/commons/io/build/AbstractOriginTest.java");
        final AbstractOrigin<URI, AbstractOrigin<URI, URIOrigin>> origin = new URIOrigin(expected);
        final URI actual = origin.get();
        assertEquals(expected, actual);
    }

    @Test
    public void testWriterOrigin() throws IOException {
        final Writer expected = new Writer() {
            @Override
            public void write(final char[] cbuf, final int off, final int len) throws IOException {
            }

            @Override
            public void close() throws IOException {
            }
        };
        final AbstractOrigin<Writer, AbstractOrigin<Writer, WriterOrigin>> origin = new WriterOrigin(expected);
        final Writer actual = origin.get();
        assertNotNull(actual);
    }

    @Test
    public void testByteArrayOriginGetByteArray() throws IOException {
        final byte[] expected = new byte[] { 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09 };
        final AbstractOrigin<byte[], AbstractOrigin<byte[], ByteArrayOrigin>> origin = new ByteArrayOrigin(expected);
        final byte[] actual = origin.getByteArray();
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testByteArrayOriginGetByteArrayLongInt() throws IOException {
        final byte[] expected = new byte[] { 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09 };
        final AbstractOrigin<byte[], AbstractOrigin<byte[], ByteArrayOrigin>> origin = new ByteArrayOrigin(expected);
        final byte[] actual = origin.getByteArray(0, 10);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testByteArrayOriginGetByteArrayLongIntLong() throws IOException {
        final byte[] expected = new byte[] { 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09 };
        final AbstractOrigin<byte[], AbstractOrigin<byte[], ByteArrayOrigin>> origin = new ByteArrayOrigin(expected);
        final byte[] actual = origin.getByteArray(0, 10, 10);
        assertArrayEquals(expected, actual);
    }

    @Test
    public void testByteArrayOriginGetCharSequence() throws IOException {
        final byte[] expected = new byte[] { 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09 };
        final AbstractOrigin<byte[], AbstractOrigin<byte[], ByteArrayOrigin>> origin = new ByteArrayOrigin(expected);
        final CharSequence actual = origin.getCharSequence(Charset.defaultCharset());
        assertEquals(expected, actual);
    }

    @Test
    public void testByteArrayOriginGetInputStream() throws IOException {
        final byte[] expected = new byte[] { 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09 };
        final AbstractOrigin<byte[], AbstractOrigin<byte[], ByteArrayOrigin>> origin = new ByteArrayOrigin(expected);
        final InputStream actual = origin.getInputStream();
        assertArrayEquals(expected, IOUtils.toByteArray(actual));
    }

    @Test
    public void testByteArrayOriginGetInputStreamOpenOptionArray() throws IOException {
        final byte[] expected = new byte[] { 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09 };
        final AbstractOrigin<byte[], AbstractOrigin<byte[], ByteArrayOrigin>> origin = new ByteArrayOrigin(expected);
        final InputStream actual = origin.getInputStream(OpenOption.READ);
        assertArrayEquals(expected, IOUtils.toByteArray(actual));
    }

    @Test
    public void testByteArrayOriginGetOutputStream() throws IOException {
        final byte[] expected = new byte[] { 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09 };
        final AbstractOrigin<byte[], AbstractOrigin<byte[], ByteArrayOrigin>> origin = new ByteArrayOrigin(expected);
        final OutputStream actual = origin.getOutputStream();
        IOUtils.write(expected, actual);
    }

    @Test
    public void testByteArrayOriginGetOutputStreamOpenOptionArray() throws IOException {
        final byte[] expected = new byte[] { 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09 };
        final AbstractOrigin<byte[], AbstractOrigin<byte[], ByteArrayOrigin>> origin = new ByteArrayOrigin(expected);
        final OutputStream actual = origin.getOutputStream(OpenOption.WRITE);
        IOUtils.write(expected, actual);
    }

    @Test
    public void testByteArrayOriginGetPath() throws IOException {
        final byte[] expected = new byte[] { 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09 };
        final AbstractOrigin<byte[], AbstractOrigin<byte[], ByteArrayOrigin>> origin = new ByteArrayOrigin(expected);
        final Path actual = origin.getPath();
        assertNotNull(actual);
    }

    @Test
    public void testByteArrayOriginGetReader() throws IOException {
        final byte[] expected = new byte[] { 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09 };
        final AbstractOrigin<byte[], AbstractOrigin<byte[], ByteArrayOrigin>> origin = new ByteArrayOrigin(expected);
        final Reader actual = origin.getReader(Charset.defaultCharset());
        assertArrayEquals(expected, IOUtils.toByteArray(actual));
    }

    @Test
    public void testByteArrayOriginGetReaderOpenOptionArray() throws IOException {
        final byte[] expected = new byte[] { 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09 };
        final AbstractOrigin<byte[], AbstractOrigin<byte[], ByteArrayOrigin>> origin = new ByteArrayOrigin(expected);
        final Reader actual = origin.getReader(Charset.defaultCharset(), OpenOption.READ);
        assertArrayEquals(expected, IOUtils.toByteArray(actual));
    }

    @Test
    public void testByteArrayOriginSize() throws IOException {
        final byte[] expected = new byte[] { 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09 };
        final AbstractOrigin<byte[], AbstractOrigin<byte[], ByteArrayOrigin>> origin = new ByteArrayOrigin(expected);
        final long actual = origin.size();
        assertEquals(expected.length, actual);
    }

    @Test
    public void testCharSequenceOriginGetByteArray() throws IOException {
        final CharSequence expected = "Hello World!";
        final AbstractOrigin<CharSequence, AbstractOrigin<CharSequence, CharSequenceOrigin>> origin = new CharSequenceOrigin(expected);
        final byte[] actual = origin.getByteArray();
        assertArrayEquals(expected.toString().getBytes(Charset.defaultCharset()), actual);
    }

    @Test
    public void testCharSequenceOriginGetCharSequence() throws IOException {
        final CharSequence expected = "Hello World!";
        final AbstractOrigin<CharSequence, AbstractOrigin<CharSequence, CharSequenceOrigin>> origin = new CharSequenceOrigin(expected);
        final CharSequence actual = origin.getCharSequence(Charset.defaultCharset());
        assertEquals(expected, actual);
    }

    @Test
    public void testCharSequenceOriginGetInputStream() throws IOException {
        final CharSequence expected = "Hello World!";
        final AbstractOrigin<CharSequence, AbstractOrigin<CharSequence, CharSequenceOrigin>> origin = new CharSequenceOrigin(expected);
        final InputStream actual = origin.getInputStream();
        assertArrayEquals(expected.toString().getBytes(Charset.defaultCharset()), IOUtils.toByteArray(actual));
    }

    @Test
    public void testCharSequenceOriginGetInputStreamOpenOptionArray() throws IOException {
        final CharSequence expected = "Hello World!";
        final AbstractOrigin<CharSequence, AbstractOrigin<CharSequence, CharSequenceOrigin>> origin = new CharSequenceOrigin(expected);
        final InputStream actual = origin.getInputStream(OpenOption.READ);
        assertArrayEquals(expected.toString().getBytes(Charset.defaultCharset()), IOUtils.toByteArray(actual));
    }

    @Test
    public void testCharSequenceOriginGetReader() throws IOException {
        final CharSequence expected = "Hello World!";
        final AbstractOrigin<CharSequence, AbstractOrigin<CharSequence, CharSequenceOrigin>> origin = new CharSequenceOrigin(expected);
        final Reader actual = origin.getReader(Charset.defaultCharset());
        assertArrayEquals(expected.toString().getBytes(Charset.defaultCharset()), IOUtils.toByteArray(actual));
    }

    @Test
    public void testCharSequenceOriginGetReaderOpenOptionArray() throws IOException {
        final CharSequence expected = "Hello World!";
        final AbstractOrigin<CharSequence, AbstractOrigin<CharSequence, CharSequenceOrigin>> origin = new CharSequenceOrigin(expected);
        final Reader actual = origin.getReader(Charset.defaultCharset(), OpenOption.READ);
        assertArrayEquals(expected.toString().getBytes(Charset.defaultCharset()), IOUtils.toByteArray(actual));
    }

    @Test
    public void testCharSequenceOriginSize() throws IOException {
        final CharSequence expected = "Hello World!";
        final AbstractOrigin<CharSequence, AbstractOrigin<CharSequence, CharSequenceOrigin>> origin = new CharSequenceOrigin(expected);
        final long actual = origin.size();
        assertEquals(expected.toString().length(), actual);
    }

    @Test
    public void testFileOriginGetFile() throws IOException {
        final FileOrigin origin = new FileOrigin(Paths.get("src/test/resources/org/apache/commons/io/build/AbstractOriginTest.java"));
        final File actual = origin.getFile();
        assertTrue(actual.exists());
    }

    @Test
    public void testFileOriginGetPath() throws IOException {
        final FileOrigin origin = new FileOrigin(Paths.get("src/test/resources/org/apache/commons/io/build/AbstractOriginTest.java"));
        final Path actual = origin.getPath();
        assertNotNull(actual);
    }

    @Test
    public void testInputStreamOriginGetByteArray() throws IOException {
        final InputStream expected = new InputStream() {
            @Override
            public int read() throws IOException {
                return 0;
            }
        };
        final AbstractOrigin<InputStream, AbstractOrigin<InputStream, InputStreamOrigin>> origin = new InputStreamOrigin(expected);
        final byte[] actual = origin.getByteArray();
        assertNotNull(actual);
    }

    @Test
    public void testInputStreamOriginGetByteArrayLongInt() throws IOException {
        final InputStream expected = new InputStream() {
            @Override
            public int read() throws IOException {
                return 0;
            }
        };
        final AbstractOrigin<InputStream, AbstractOrigin<InputStream, InputStreamOrigin>> origin = new InputStreamOrigin(expected);
        final byte[] actual = origin.getByteArray(0, 10);
        assertNotNull(actual);
    }

    @Test
    public void testInputStreamOriginGetByteArrayLongIntLong() throws IOException {
        final InputStream expected = new InputStream() {
            @Override
            public int read() throws IOException {
                return 0;
            }
        };
        final AbstractOrigin<InputStream, AbstractOrigin<InputStream, InputStreamOrigin>> origin = new InputStreamOrigin(expected);
        final byte[] actual = origin.getByteArray(0, 10, 10);
        assertNotNull(actual);
    }

    @Test
    public void testInputStreamOriginGetCharSequence() throws IOException {
        final InputStream expected = new InputStream() {
            @Override
            public int read() throws IOException {
                return 0;
            }
        };
        final AbstractOrigin<InputStream, AbstractOrigin<InputStream, InputStreamOrigin>> origin = new InputStreamOrigin(expected);
        final CharSequence actual = origin.getCharSequence(Charset.defaultCharset());
        assertNotNull(actual);
    }

    @Test
    public void testInputStreamOriginGetInputStream() throws IOException {
        final InputStream expected = new InputStream() {
            @Override
            public int read() throws IOException {
                return 0;
            }
        };
        final AbstractOrigin<InputStream, AbstractOrigin<InputStream, InputStreamOrigin>> origin = new InputStreamOrigin(expected);
        final InputStream actual = origin.getInputStream();
        assertNotNull(actual);
    }

    @Test
    public void testInputStreamOriginGetInputStreamOpenOptionArray() throws IOException {
        final InputStream expected = new InputStream() {
            @Override
            public int read() throws IOException {
                return 0;
            }
        };
        final AbstractOrigin<InputStream, AbstractOrigin<InputStream, InputStreamOrigin>> origin = new InputStreamOrigin(expected);
        final InputStream actual = origin.getInputStream(OpenOption.READ);
        assertNotNull(actual);
    }

    @Test
    public void testInputStreamOriginGetOutputStream() throws IOException {
        final InputStream expected = new InputStream() {
            @Override
            public int read() throws IOException {
                return 0;
            }
        };
        final AbstractOrigin<InputStream, AbstractOrigin<InputStream, InputStreamOrigin>> origin = new InputStreamOrigin(expected);
        final OutputStream actual = origin.getOutputStream();
        assertNotNull(actual);
    }

    @Test
    public void testInputStreamOriginGetOutputStreamOpenOptionArray() throws IOException {
        final InputStream expected = new InputStream() {
            @Override
            public int read() throws IOException {
                return 0;
            }
        };
        final AbstractOrigin<InputStream, AbstractOrigin<InputStream, InputStreamOrigin>> origin = new InputStreamOrigin(expected);
        final OutputStream actual = origin.getOutputStream(OpenOption.WRITE);
        assertNotNull(actual);
    }

    @Test
    public void testInputStreamOriginGetPath() throws IOException {
        final InputStream expected = new InputStream() {
            @Override
            public int read() throws IOException {
                return 0;
            }
        };
        final AbstractOrigin<InputStream, AbstractOrigin<InputStream, InputStreamOrigin>> origin = new InputStreamOrigin(expected);
        final Path actual = origin.getPath();
        assertNotNull(actual);
    }

    @Test
    public void testInputStreamOriginGetReader() throws IOException {
        final InputStream expected = new InputStream() {
            @Override
            public int read() throws IOException {
                return 0;
            }
        };
        final AbstractOrigin<InputStream, AbstractOrigin<InputStream, InputStreamOrigin>> origin = new InputStreamOrigin(expected);
        final Reader actual = origin.getReader(Charset.defaultCharset());
        assertNotNull(actual);
    }

    @Test
    public void testInputStreamOriginGetReaderOpenOptionArray() throws IOException {
        final InputStream expected = new InputStream() {
            @Override
            public int read() throws IOException {
                return 0;
            }
        };
        final AbstractOrigin<InputStream, AbstractOrigin<InputStream, InputStreamOrigin>> origin = new InputStreamOrigin(expected);
        final Reader actual = origin.getReader(Charset.defaultCharset(), OpenOption.READ);
        assertNotNull(actual);
    }

    @Test
    public void testInputStreamOriginSize() throws IOException {
        final InputStream expected = new InputStream() {
            @Override
            public int read() throws IOException {
                return 0;
            }
        };
        final AbstractOrigin<InputStream, AbstractOrigin<InputStream, InputStreamOrigin>> origin = new InputStreamOrigin(expected);
        final long actual = origin.size();
        assertEquals(0, actual);
    }