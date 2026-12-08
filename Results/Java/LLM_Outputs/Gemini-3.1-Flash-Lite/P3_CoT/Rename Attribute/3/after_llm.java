package org.apache.commons.lang3.builder;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.ObjectUtils;

public class DiffBuilder<T> implements Builder<DiffResult<T>> {

    private static final class SupplierDiff<T> extends Diff<T> {

        private static final long serialVersionUID = 1L;
        private final transient Supplier<T> leftSupplier;
        private final transient Supplier<T> rightSupplier;

        private SupplierDiff(final String fieldName, final Supplier<T> leftSupplier, final Supplier<T> rightSupplier, final Class<T> type) {
            super(fieldName, type);
            this.leftSupplier = leftSupplier;
            this.rightSupplier = rightSupplier;
        }

        @Override
        public T getLeft() {
            return leftSupplier.get();
        }

        @Override
        public T getRight() {
            return rightSupplier.get();
        }

    }
    static final String TO_STRING_FORMAT = "%s differs from %s";

    private final List<Diff<?>> diffs;
    private final boolean skipComparison;
    private final T left;
    private final T right;
    private final ToStringStyle style;
    private final String toStringFormat;

    public DiffBuilder(final T lhs, final T rhs, final ToStringStyle style) {
        this(lhs, rhs, style, true);
    }

    public DiffBuilder(final T lhs, final T rhs, final ToStringStyle style, final boolean testTriviallyEqual) {
        this.left = Objects.requireNonNull(lhs, "lhs");
        this.right = Objects.requireNonNull(rhs, "rhs");
        this.diffs = new ArrayList<>();
        this.toStringFormat = DiffBuilder.TO_STRING_FORMAT;
        this.style = style != null ? style : ToStringStyle.DEFAULT_STYLE;
        // Don't compare any fields if objects equal
        this.skipComparison = testTriviallyEqual && Objects.equals(lhs, rhs);
    }

    private <F> DiffBuilder<T> add(final String fieldName, final Supplier<F> left, final Supplier<F> right, final Class<F> type) {
        diffs.add(new SupplierDiff<>(Objects.requireNonNull(fieldName, "fieldName"), left, right, type));
        return this;
    }

    public DiffBuilder<T> append(final String fieldName, final boolean lhs, final boolean rhs) {
        return skipComparison || lhs == rhs ? this : add(fieldName, () -> Boolean.valueOf(lhs), () -> Boolean.valueOf(rhs), Boolean.class);
    }

    public DiffBuilder<T> append(final String fieldName, final boolean[] lhs, final boolean[] rhs) {
        return skipComparison || Arrays.equals(lhs, rhs) ? this : add(fieldName, () -> ArrayUtils.toObject(lhs), () -> ArrayUtils.toObject(rhs), Boolean[].class);
    }

    public DiffBuilder<T> append(final String fieldName, final byte lhs, final byte rhs) {
        return skipComparison || lhs == rhs ? this : add(fieldName, () -> Byte.valueOf(lhs), () -> Byte.valueOf(rhs), Byte.class);
    }

    public DiffBuilder<T> append(final String fieldName, final byte[] lhs, final byte[] rhs) {
        return skipComparison || Arrays.equals(lhs, rhs) ? this : add(fieldName, () -> ArrayUtils.toObject(lhs), () -> ArrayUtils.toObject(rhs), Byte[].class);
    }

    public DiffBuilder<T> append(final String fieldName, final char lhs, final char rhs) {
        return skipComparison || lhs == rhs ? this : add(fieldName, () -> Character.valueOf(lhs), () -> Character.valueOf(rhs), Character.class);
    }

    public DiffBuilder<T> append(final String fieldName, final char[] lhs, final char[] rhs) {
        return skipComparison || Arrays.equals(lhs, rhs) ? this : add(fieldName, () -> ArrayUtils.toObject(lhs), () -> ArrayUtils.toObject(rhs), Character[].class);
    }

    public DiffBuilder<T> append(final String fieldName, final DiffResult<T> diffResult) {
        Objects.requireNonNull(diffResult, "diffResult");
        if (skipComparison) {
            return this;
        }
        diffResult.getDiffs().forEach(diff -> append(fieldName + "." + diff.getFieldName(), diff.getLeft(), diff.getRight()));
        return this;
    }

    public DiffBuilder<T> append(final String fieldName, final double lhs, final double rhs) {
        return skipComparison || Double.doubleToLongBits(lhs) == Double.doubleToLongBits(rhs) ? this
                : add(fieldName, () -> Double.valueOf(lhs), () -> Double.valueOf(rhs), Double.class);
    }

    public DiffBuilder<T> append(final String fieldName, final double[] lhs, final double[] rhs) {
        return skipComparison || Arrays.equals(lhs, rhs) ? this : add(fieldName, () -> ArrayUtils.toObject(lhs), () -> ArrayUtils.toObject(rhs), Double[].class);
    }

    public DiffBuilder<T> append(final String fieldName, final float lhs, final float rhs) {
        return skipComparison || Float.floatToIntBits(lhs) == Float.floatToIntBits(rhs) ? this
                : add(fieldName, () -> Float.valueOf(lhs), () -> Float.valueOf(rhs), Float.class);
    }

    public DiffBuilder<T> append(final String fieldName, final float[] lhs, final float[] rhs) {
        return skipComparison || Arrays.equals(lhs, rhs) ? this : add(fieldName, () -> ArrayUtils.toObject(lhs), () -> ArrayUtils.toObject(rhs), Float[].class);
    }

    public DiffBuilder<T> append(final String fieldName, final int lhs, final int rhs) {
        return skipComparison || lhs == rhs ? this : add(fieldName, () -> Integer.valueOf(lhs), () -> Integer.valueOf(rhs), Integer.class);
    }

    public DiffBuilder<T> append(final String fieldName, final int[] lhs, final int[] rhs) {
        return skipComparison || Arrays.equals(lhs, rhs) ? this : add(fieldName, () -> ArrayUtils.toObject(lhs), () -> ArrayUtils.toObject(rhs), Integer[].class);
    }

    public DiffBuilder<T> append(final String fieldName, final long lhs, final long rhs) {
        return skipComparison || lhs == rhs ? this : add(fieldName, () -> Long.valueOf(lhs), () -> Long.valueOf(rhs), Long.class);
    }

    public DiffBuilder<T> append(final String fieldName, final long[] lhs, final long[] rhs) {
        return skipComparison || Arrays.equals(lhs, rhs) ? this : add(fieldName, () -> ArrayUtils.toObject(lhs), () -> ArrayUtils.toObject(rhs), Long[].class);
    }

    public DiffBuilder<T> append(final String fieldName, final Object lhs, final Object rhs) {
        if (skipComparison || lhs == rhs) {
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
        add(fieldName, () -> lhs, () -> rhs, Object.class);
        return this;
    }

    public DiffBuilder<T> append(final String fieldName, final Object[] lhs, final Object[] rhs) {
        return skipComparison || Arrays.equals(lhs, rhs) ? this : add(fieldName, () -> lhs, () -> rhs, Object[].class);
    }

    public DiffBuilder<T> append(final String fieldName, final short lhs, final short rhs) {
        return skipComparison || lhs == rhs ? this : add(fieldName, () -> Short.valueOf(lhs), () -> Short.valueOf(rhs), Short.class);
    }

    public DiffBuilder<T> append(final String fieldName, final short[] lhs, final short[] rhs) {
        return skipComparison || Arrays.equals(lhs, rhs) ? this : add(fieldName, () -> ArrayUtils.toObject(lhs), () -> ArrayUtils.toObject(rhs), Short[].class);
    }

    @Override
    public DiffResult<T> build() {
        return new DiffResult<>(left, right, diffs, style, toStringFormat);
    }
}