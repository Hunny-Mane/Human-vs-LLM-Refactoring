package org.apache.commons.io.input;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileSystemNotFoundException;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/**
 * Tests {@link BrokenInputStream}.
 */
public class BrokenInputStreamTest {

    static final class CustomException extends Exception {
        private static final long serialVersionUID = 1L;
    }

    static Stream<Class<? extends Throwable>> parameters() {
        return Stream.of(
                IOException.class,
                FileNotFoundException.class,
                FileSystemNotFoundException.class,
                RuntimeException.class,
                IllegalArgumentException.class,
                IllegalStateException.class,
                Error.class,
                ExceptionInInitializerError.class,
                CustomException.class
        );
    }

    private static BrokenInputStream createBrokenInputStream(final Throwable exception) {
        return exception instanceof IOException ? new BrokenInputStream((IOException) exception) : new BrokenInputStream(exception);
    }

    private void testStream(final Class<? extends Throwable> clazz, final java.util.function.Consumer<BrokenInputStream> action) throws Exception {
        final Throwable exception = clazz.getDeclaredConstructor().newInstance();
        try (BrokenInputStream stream = createBrokenInputStream(exception)) {
            assertEquals(exception, assertThrows(clazz, () -> action.accept(stream)));
        }
    }

    @ParameterizedTest
    @MethodSource("parameters")
    public void testAvailable(final Class<? extends Throwable> clazz) throws Exception {
        testStream(clazz, BrokenInputStream::available);
    }

    @ParameterizedTest
    @MethodSource("parameters")
    public void testClose(final Class<? extends Throwable> clazz) throws Exception {
        testStream(clazz, BrokenInputStream::close);
    }

    @Test
    public void testInstance() {
        assertNotNull(BrokenInputStream.INSTANCE);
    }

    @ParameterizedTest
    @MethodSource("parameters")
    public void testRead(final Class<? extends Throwable> clazz) throws Exception {
        final Throwable exception = clazz.getDeclaredConstructor().newInstance();
        try (BrokenInputStream stream = createBrokenInputStream(exception)) {
            assertEquals(exception, assertThrows(clazz, stream::read));
            assertEquals(exception, assertThrows(clazz, () -> stream.read(new byte[1])));
            assertEquals(exception, assertThrows(clazz, () -> stream.read(new byte[1], 0, 1)));
        }
    }

    @ParameterizedTest
    @MethodSource("parameters")
    public void testReset(final Class<? extends Throwable> clazz) throws Exception {
        testStream(clazz, BrokenInputStream::reset);
    }

    @ParameterizedTest
    @MethodSource("parameters")
    public void testSkip(final Class<? extends Throwable> clazz) throws Exception {
        testStream(clazz, s -> s.skip(1));
    }

    @Test
    public void testTryWithResources() {
        final IOException thrown = assertThrows(IOException.class, () -> {
            try (InputStream newStream = new BrokenInputStream()) {
                newStream.read();
            }
        });
        assertEquals("Broken input stream", thrown.getMessage());

        final Throwable[] suppressed = thrown.getSuppressed();
        assertEquals(1, suppressed.length);
        assertEquals(IOException.class, suppressed[0].getClass());
        assertEquals("Broken input stream", suppressed[0].getMessage());
    }
}