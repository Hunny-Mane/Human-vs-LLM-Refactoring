package org.apache.commons.lang3.builder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.ObjectUtils;

public class DiffBuilder<T> implements Builder<DiffResult<T>> {

    private static final class SDiff<T> extends Diff<T> {

        private static final long serialVersionUID = 1L;
        private final transient Supplier<T> leftS;
        private final transient Supplier<T> rightS;

        private SDiff(final String fieldName, final Supplier<T> leftS, final Supplier<T> rightS, final Class<T> type) {
            super(fieldName, type);
            this.leftS = leftS;
            this.rightS = rightS;
        }

        @Override
        public T getLeft() {
            return leftS.get();
        }

        @Override
        public T getRight() {
            return rightS.get();
        }

    }
    static final String TO_STRING_FORMAT = "%s differs from %s";

    private final List<Diff<?>> diffs;
    private final boolean objectsEquals;
    private final T left;
    private final T right;
    private final ToStringStyle style;
    private final String toStringFormat;

    public DiffBuilder(final T lhs, final T rhs, final ToStringStyle style) {
        this(lhs, rhs, style, true);
    }

    public DiffBuilder(final T lhs, final T rhs, final ToStringStyle style, final boolean testObjectsEquals) {
        this.left = Objects.requireNonNull(lhs, "lhs");
        this.right = Objects.requireNonNull(rhs, "rhs");
        this.diffs = new ArrayList<>();
        this.toStringFormat = DiffBuilder.TO_STRING_FORMAT;
        this.style = style != null ? style : ToStringStyle.DEFAULT_STYLE;
        this.objectsEquals = testObjectsEquals && Objects.equals(lhs, rhs);
    }

    private <F> DiffBuilder<T> add(final String fieldName, final Supplier<F> left, final Supplier<F> right, final Class<F> type) {
        diffs.add(new SDiff<>(Objects.requireNonNull(fieldName, "fieldName"), left, right, type));
        return this;
    }

    public DiffBuilder<T> append(final String fieldName, final boolean lhs, final boolean rhs) {
        return objectsEquals || lhs == rhs ? this : add(fieldName, () -> lhs, () -> rhs, Boolean.class);
    }

    public DiffBuilder<T> append(final String fieldName, final boolean[] lhs, final boolean[] rhs) {
        return objectsEquals || Arrays.equals(lhs, rhs) ? this : add(fieldName, () -> ArrayUtils.toObject(lhs), () -> ArrayUtils.toObject(rhs), Boolean[].class);
    }

    public DiffBuilder<T> append(final String fieldName, final byte lhs, final byte rhs) {
        return objectsEquals || lhs == rhs ? this : add(fieldName, () -> lhs, () -> rhs, Byte.class);
    }

    public DiffBuilder<T> append(final String fieldName, final byte[] lhs, final byte[] rhs) {
        return objectsEquals || Arrays.equals(lhs, rhs) ? this : add(fieldName, () -> ArrayUtils.toObject(lhs), () -> ArrayUtils.toObject(rhs), Byte[].class);
    }

    public DiffBuilder<T> append(final String fieldName, final char lhs, final char rhs) {
        return objectsEquals || lhs == rhs ? this : add(fieldName, () -> lhs, () -> rhs, Character.class);
    }

    public DiffBuilder<T> append(final String fieldName, final char[] lhs, final char[] rhs) {
        return objectsEquals || Arrays.equals(lhs, rhs) ? this : add(fieldName, () -> ArrayUtils.toObject(lhs), () -> ArrayUtils.toObject(rhs), Character[].class);
    }

    public DiffBuilder<T> append(final String fieldName, final DiffResult<T> diffResult) {
        Objects.requireNonNull(diffResult, "diffResult");
        if (objectsEquals) {
            return this;
        }
        diffResult.getDiffs().forEach(diff -> append(fieldName + "." + diff.getFieldName(), diff.getLeft(), diff.getRight()));
        return this;
    }

    public DiffBuilder<T> append(final String fieldName, final double lhs, final double rhs) {
        return objectsEquals || Double.doubleToLongBits(lhs) == Double.doubleToLongBits(rhs) ? this
                : add(fieldName, () -> lhs, () -> rhs, Double.class);
    }

    public DiffBuilder<T> append(final String fieldName, final double[] lhs, final double[] rhs) {
        return objectsEquals || Arrays.equals(lhs, rhs) ? this : add(fieldName, () -> ArrayUtils.toObject(lhs), () -> ArrayUtils.toObject(rhs), Double[].class);
    }

    public DiffBuilder<T> append(final String fieldName, final float lhs, final float rhs) {
        return objectsEquals || Float.floatToIntBits(lhs) == Float.floatToIntBits(rhs) ? this
                : add(fieldName, () -> lhs, () -> rhs, Float.class);
    }

    public DiffBuilder<T> append(final String fieldName, final float[] lhs, final float[] rhs) {
        return objectsEquals || Arrays.equals(lhs, rhs) ? this : add(fieldName, () -> ArrayUtils.toObject(lhs), () -> ArrayUtils.toObject(rhs), Float[].class);
    }

    public DiffBuilder<T> append(final String fieldName, final int lhs, final int rhs) {
        return objectsEquals || lhs == rhs ? this : add(fieldName, () -> lhs, () -> rhs, Integer.class);
    }

    public DiffBuilder<T> append(final String fieldName, final int[] lhs, final int[] rhs) {
        return objectsEquals || Arrays.equals(lhs, rhs) ? this : add(fieldName, () -> ArrayUtils.toObject(lhs), () -> ArrayUtils.toObject(rhs), Integer[].class);
    }

    public DiffBuilder<T> append(final String fieldName, final long lhs, final long rhs) {
        return objectsEquals || lhs == rhs ? this : add(fieldName, () -> lhs, () -> rhs, Long.class);
    }

    public DiffBuilder<T> append(final String fieldName, final long[] lhs, final long[] rhs) {
        return objectsEquals || Arrays.equals(lhs, rhs) ? this : add(fieldName, () -> ArrayUtils.toObject(lhs), () -> ArrayUtils.toObject(rhs), Long[].class);
    }

    public DiffBuilder<T> append(final String fieldName, final Object lhs, final Object rhs) {
        if (objectsEquals || lhs == rhs) {
            return this;
        }
        final Object objectToTest = lhs != null ? lhs : rhs;
        if (ObjectUtils.isArray(objectToTest)) {
            if (objectToTest instanceof boolean[]) return append(fieldName, (boolean[]) lhs, (boolean[]) rhs);
            if (objectToTest instanceof byte[]) return append(fieldName, (byte[]) lhs, (byte[]) rhs);
            if (objectToTest instanceof char[]) return append(fieldName, (char[]) lhs, (char[]) rhs);
            if (objectToTest instanceof double[]) return append(fieldName, (double[]) lhs, (double[]) rhs);
            if (objectToTest instanceof float[]) return append(fieldName, (float[]) lhs, (float[]) rhs);
            if (objectToTest instanceof int[]) return append(fieldName, (int[]) lhs, (int[]) rhs);
            if (objectToTest instanceof long[]) return append(fieldName, (long[]) lhs, (long[]) rhs);
            if (objectToTest instanceof short[]) return append(fieldName, (short[]) lhs, (short[]) rhs);
            return append(fieldName, (Object[]) lhs, (Object[]) rhs);
        }
        if (Objects.equals(lhs, rhs)) {
            return this;
        }
        return add(fieldName, () -> lhs, () -> rhs, Object.class);
    }

    public DiffBuilder<T> append(final String fieldName, final Object[] lhs, final Object[] rhs) {
        return objectsEquals || Arrays.equals(lhs, rhs) ? this : add(fieldName, () -> lhs, () -> rhs, Object[].class);
    }

    public DiffBuilder<T> append(final String fieldName, final short lhs, final short rhs) {
        return objectsEquals || lhs == rhs ? this : add(fieldName, () -> lhs, () -> rhs, Short.class);
    }

    public DiffBuilder<T> append(final String fieldName, final short[] lhs, final short[] rhs) {
        return objectsEquals || Arrays.equals(lhs, rhs) ? this : add(fieldName, () -> ArrayUtils.toObject(lhs), () -> ArrayUtils.toObject(rhs), Short[].class);
    }

    @Override
    public DiffResult<T> build() {
        return new DiffResult<>(left, right, diffs, style, toStringFormat);
    }
}