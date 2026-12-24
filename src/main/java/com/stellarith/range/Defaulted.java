package com.stellarith.range;

public class Defaulted<T> {
    private final T def;
    private T value;

    protected Defaulted(T def, T value) {
        this.def = def;
        this.value = value;
    }

    protected Defaulted(T value) {
        this(value, value);
    }

    public static <T> Defaulted<T> of(T def, T value) {
        return new Defaulted<>(def, value);
    }

    public static <T> Defaulted<T> of(T value) {
        return new Defaulted<>(value, value);
    }

    public T getValue() {
        return this.value;
    }

    public void setValue(T value) {
        this.value = value;
    }

    public T getDefault() {
        return this.def;
    }

    public void revert() {
        this.value = this.def;
    }

    @Override
    public String toString() {
        return this.value.toString();
    }
}
