```
t.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystemNotFoundException;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
/**
 * Tests {@link BrokenOutputStream}.
*/
public class BrokenOutputStreamTest {

    static final class CustomeException extends Exception {

        private static final long serialVersionUID = 1L;

    }

    static Stream<Class<? extends Throwable>> parameters() {
        // @formatter:off
        return Stream.of(
                IOException.class,
                FileNotFoundException.class,
                FileSystemNotFoundException.class,
                RuntimeException.class,
                IllegalArgumentException.class,
                IllegalStateException.class,
                Error.class,
                ExceptionInInitializerError.class,
                CustomeException.class
        );
        // @formatter:on
    }

    private static BrokenOutputStream createBrokenOutputStream(final Throwable exception) {
        if (exception instanceof IOException) {
            return new BrokenOutputStream((IOException) exception);
        }
        return new BrokenOutputStream(exception);
    }

    @ParameterizedTest
    @MethodSource("org.apache.commons.io.BrokenTestFactories#parameters")
    public void testClose(final Class<Exception> clazz) throws Exception {
        final Throwable exception = clazz.newInstance();
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = createBrokenOutputStream(exception);
        assertEquals(exception, assertThrows(clazz, () -> stream.close()));
    }

    @Test
    public void testInstance() {
        assertNotNull(BrokenOutputStream.INSTANCE);
    }

    @ParameterizedTest
    @MethodSource("org.apache.commons.io.BrokenTestFactories#parameters")
    public void testWrite(final Class<Exception> clazz) throws Exception {
        final Throwable exception = clazz.newInstance();
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = createBrokenOutputStream(exception);
        assertEquals(exception, assertThrows(clazz, () -> stream.write(0)));
        assertEquals(exception, assertThrows(clazz, () -> stream.write(new byte[1])));
        assertEquals(exception, assertThrows(clazz, () -> stream.write(new byte[1], 0, 1)));
    }

    @Test
    public void testWriteBoolean() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeBoolean(true);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteByte() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeByte(0);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteChar() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeChar(0);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteDouble() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeDouble(0);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteFloat() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeFloat(0);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteInt() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeInt(0);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteLong() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeLong(0);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteShort() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeShort(0);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTF() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTF("0");
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFString() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString("0");
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNull() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullChar() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString("");
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNull() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullChar() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNull() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullChar() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNull() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullChar() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNull() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullChar() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNull() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullChar() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNull() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullChar() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNull() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullChar() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNull() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullChar() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNull() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullChar() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNull() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullChar() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNull() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullChar() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNull() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullChar() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNull() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullChar() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNull() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullChar() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNull() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullChar() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);
        assertEquals(0, stream.size());
    }

    @Test
    public void testWriteUTFStringWithNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNullCharAndNull() throws Exception {
        @SuppressWarnings("resource")
        final BrokenOutputStream stream = new BrokenOutputStream();
        stream.writeUTFString(null, null, null, null, null, null, null, null, null,