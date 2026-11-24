package com.stellarith.range;

import java.util.function.Function;

public class NonZero<T extends Number & Comparable<T>> extends Constrained<T> {
    public NonZero(T value) throws IllegalArgumentException {
        super(value);
    }

    @Override
    protected boolean accepts(double value) {
        return value != 0.0;
    }

    @Override
    protected String violationMessage() {
        return Messages.VALUE_IS_ZERO;
    }

    public <U extends Number & Comparable<U>> NonZero<U> map(Function<T, U> factory) {
        return NonZero.of(factory.apply(this.getValue()));
    }

    public static <T extends Number & Comparable<T>> NonZero<T> of(T value)
        throws IllegalArgumentException {
        return new NonZero<T>(value);
    }
}
