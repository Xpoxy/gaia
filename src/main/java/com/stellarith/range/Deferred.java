package com.stellarith.range;

import java.util.Optional;

/// Container for a value to be calculated in async time.
public class Deferred<T> extends Defaulted<T> {
    private boolean calculated;

    protected Deferred(T value) {
        super(value);
        this.calculated = false;
    }

    public static <T> Deferred<T> of(T value) {
        return new Deferred<>(value);
    }

    public boolean isCalculated() {
        return this.calculated;
    }

    @Override
    public void setValue(T value) {
        super.setValue(value);
        this.calculated = true;
    }

    @Override
    public void revert() {
        super.revert();
        this.calculated = false;
    }

    /// Returns empty if this value is yet to be calculated.
    public Optional<T> asOptional() {
        if (!this.isCalculated()) {
            return Optional.empty();
        }
        return Optional.of(this.getValue());
    }
}
