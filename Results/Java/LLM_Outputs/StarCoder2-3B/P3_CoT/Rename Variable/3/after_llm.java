// Task: Step 1 - Identify code smells for Replace Conditional with Polymorphism. Step 2 - Refactor the Java code below while preserving behavior.
package org.apache.commons.lang3.builder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.apache.commons.lang3.AbstractLangTest;
import org.junit.jupiter.api.Test;

/**
 * Unit tests {@link ToStringBuilder}.
 */
public class ToStringBuilderTest extends AbstractLangTest {

    private static final class EmptyClass {
        // empty
    }

    private static final class SimpleClass {
        static String getFieldName() {
            return "booleanField";
        }

        private final boolean booleanField;

        SimpleClass(final boolean booleanField) {
            this.booleanField = booleanField;
        }
    }

    private static final ToStringStyle SHORT_STYLE = ToStringStyle.SHORT_PREFIX_STYLE;

    private static final SimpleClass SIMPLE_FALSE = new SimpleClass(false);

    private static final SimpleClass SIMPLE_TRUE = new SimpleClass(true);

    @Test
    public void testDefaultStyle() {
        final ToStringBuilder<SimpleClass> builder = new ToStringBuilder<>(SIMPLE_TRUE, SIMPLE_FALSE, SIMPLE_TRUE.diff(SIMPLE_FALSE).getDiffs(),
                ToStringStyle.DEFAULT_STYLE, DiffBuilder.TO_STRING_FORMAT);
        assertEquals(ToStringStyle.DEFAULT_STYLE, builder.getToStringStyle());
    }

    @Test
    public void testLeftAndRightGetters() {
        final SimpleClass left = new SimpleClass(true);
        final SimpleClass right = new SimpleClass(false);

        final ToStringBuilder<SimpleClass> builder = new ToStringBuilder<>(left, right, left.diff(right).getDiffs(), SHORT_STYLE,
                DiffBuilder.TO_STRING_FORMAT);

        assertEquals(left, builder.getLeft());
        assertEquals(right, builder.getRight());
    }

    @Test
    public void testNoDifferencesString() {
        final ToStringBuilder<EmptyClass> builder = new ToStringBuilder<>(new EmptyClass(), new EmptyClass(),
                DiffResult.OBJECTS_SAME_STRING, SHORT_STYLE, DiffBuilder.TO_STRING_FORMAT);
        assertEquals(DiffResult.OBJECTS_SAME_STRING, builder.toString());
    }

    @Test
    public void testNullLhs() {
        assertThrows(NullPointerException.class, () -> new ToStringBuilder<>(null, SIMPLE_FALSE, SIMPLE_TRUE.diff(SIMPLE_FALSE).getDiffs(),
                SHORT_STYLE, DiffBuilder.TO_STRING_FORMAT));
    }

    @Test
    public void testNullList() {
        assertThrows(NullPointerException.class, () -> new ToStringBuilder<>(SIMPLE_TRUE, SIMPLE_FALSE, null, SHORT_STYLE, null));
    }

    @Test
    public void testNullRhs() {
        assertThrows(NullPointerException.class, () -> new ToStringBuilder<>(SIMPLE_TRUE, null, SIMPLE_TRUE.diff(SIMPLE_FALSE).getDiffs(),
                SHORT_STYLE, DiffBuilder.TO_STRING_FORMAT));
    }

    @Test
    public void testToStringOutput() {
        // @formatter:off
        final ToStringBuilder<EmptyClass> builder = new ToStringBuilder<>(new EmptyClass(), new EmptyClass(),
                DiffResult.OBJECTS_SAME_STRING, ToStringStyle.SHORT_PREFIX_STYLE, null);
        // @formatter:on
        assertEquals(DiffResult.OBJECTS_SAME_STRING, builder.toString());
    }

    @Test
    public void testToStringSpecifyStyleOutput() {
        final ToStringBuilder<SimpleClass> builder = new ToStringBuilder<>(SIMPLE_FALSE, SIMPLE_TRUE, SIMPLE_FALSE.diff(SIMPLE_TRUE).getDiffs(),
                ToStringStyle.SHORT_PREFIX_STYLE, null);
        assertEquals(builder.getToStringStyle(), SHORT_STYLE);

        // @formatter:off
        final String lhsString = new ToStringBuilder(SIMPLE_FALSE, ToStringStyle.MULTI_LINE_STYLE)
                .append(SimpleClass.getFieldName(), SIMPLE_FALSE.booleanField)
                .build();

        final String rhsString = new ToStringBuilder(SIMPLE_TRUE, ToStringStyle.MULTI_LINE_STYLE)
                .append(SimpleClass.getFieldName(), SIMPLE_TRUE.booleanField)
                .build();
        // @formatter:on

        assertEquals(String.format("%s differs from %s", lhsString, rhsString), builder.toString(ToStringStyle.MULTI_LINE_STYLE));
    }
}

// Refactored Java code: