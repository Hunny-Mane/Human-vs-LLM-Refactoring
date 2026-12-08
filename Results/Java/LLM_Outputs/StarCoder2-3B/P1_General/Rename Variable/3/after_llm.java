```
t.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.apache.commons.lang3.AbstractLangTest;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link StringUtils}.
 */
public class StringUtilsTest extends AbstractLangTest {

    @Test
    public void testEmptyArray() {
        final String[] array  = {};
        assertEquals(StringUtils.EMPTY, StringUtils.join(array));
    }

    @Test
    public void testNullArray() {
        assertThrows(NullPointerException.class, () -> StringUtils.join(null));
    }

    @Test
    public void testNullArrayElement() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array));
    }

    @Test
    public void testNullArrayElementWithPrefix() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null));
    }

    @Test
    public void testNullArrayElementWithSuffix() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffix() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiter() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscape() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar() {
        final String[] array  = { null };
        assertThrows(NullPointerException.class, () -> StringUtils.join(array, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null));
    }

    @Test
    public void testNullArrayElementWithPrefixAndSuffixAndDelimiterAndEscapeAndEscapeCharAndQuoteCharAndQuoteCharAndQuoteCharAndQuoteChar