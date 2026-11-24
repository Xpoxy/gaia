package com.stellarith.range;

import java.util.function.Function;

public class NonNegative<T extends Number & Comparable<T>>
    extends Constrained<T>
{
    public NonNegative(T value) throws IllegalArgumentException {
        super(value);
    }

    public static <T extends Number & Comparable<T>> NonNegative<T> of(T value)
        throws IllegalArgumentException {
        return new NonNegative<T>(value);
    }

    @Override
    protected boolean accepts(double value) {
        return value >= 0.0;
    }

    @Override
    protected String violationMessage() {
        return Messages.VALUE_IS_NEGATIVE;
    }

    public <U extends Number & Comparable<U>> NonNegative<U> map(Function<T, U> factory) {
        return NonNegative.of(factory.apply(this.getValue()));
    }
}
