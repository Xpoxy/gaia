package com.stellarith.range;

public abstract class Constrained<T extends Number & Comparable<T>> {
    private T value;

    public Constrained(T value) throws IllegalArgumentException {
        this.setValue(value);
    }

    public T getValue() {
        return this.value;
    }

    public void setValue(T value) throws IllegalArgumentException {
        if (!this.accepts(value.doubleValue())) {
            throw new IllegalArgumentException(value + this.violationMessage());
        }
        this.value = value;
    }

    protected abstract boolean accepts(double value);

    protected abstract String violationMessage();

    @Override
    public String toString() {
        return this.value.toString();
    }
}
