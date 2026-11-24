package com.stellarith.range;

import java.util.function.Function;

public class Positive<T extends Number & Comparable<T>> extends Constrained<T> {
    public Positive(T value) throws IllegalArgumentException {
        super(value);
    }

    public static <T extends Number & Comparable<T>> Positive<T> of(T value)
        throws IllegalArgumentException {
        return new Positive<T>(value);
    }

    @Override
    protected boolean accepts(double value) {
        return value > 0.0;
    }

    @Override
    protected String violationMessage() {
        return Messages.VALUE_IS_NOT_POSITIVE;
    }

    public <U extends Number & Comparable<U>> Positive<U> map(Function<T, U> factory) {
        return Positive.of(factory.apply(this.getValue()));
    }
}
