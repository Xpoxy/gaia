package com.stellarith.collections;

public class Arrays {
    /// Create a new array out of values of `array` with length `to`.
    @SuppressWarnings("unchecked")
    public static <T> T[] resize(T[] array, int capacity, int to) {
        T[] newArray = (T[]) new Object[capacity];
        System.arraycopy(array, 0, newArray, 0, to);
        return newArray;
    }

    public static <T> T[] resize(T[] array, int to) {
        return resize(array, to, to);
    }

    public static <T> T[] expand(T[] array, int to) {
        if (to < array.length) {
            throw new IndexOutOfBoundsException(Messages.ARRAY_TOO_LARGE);
        }
        return resize(array, to, array.length);
    }

    public static <T> T[] shrink(T[] array, int to) {
        if (to > array.length) {
            throw new IndexOutOfBoundsException(Messages.ARRAY_TOO_SMALL);
        }
        return resize(array, to);
    }
}
