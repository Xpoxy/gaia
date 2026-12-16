package com.stellarith.collections;

public class Arrays {
    /// Create a new array with length `capacity` out of `to` many values of
    /// `array`.
    @SuppressWarnings("unchecked")
    public static <T> T[] resize(T[] array, int capacity, int to) {
        T[] newArray = (T[]) new Object[capacity];
        System.arraycopy(array, 0, newArray, 0, to);
        return newArray;
    }

    /// Create a new array out of values of `array` with length `to`.
    public static <T> T[] resize(T[] array, int to) {
        return resize(array, to, to);
    }

    /// Create a new array with length `to` out of values of `array`.
    ///
    /// If `to` < `array.length`, throws an `IndexOutOfBoundsException`.
    public static <T> T[] expand(T[] array, int to)
        throws IndexOutOfBoundsException {
        if (to < array.length) {
            throw new IndexOutOfBoundsException(Messages.ARRAY_TOO_LARGE);
        }
        return resize(array, to, array.length);
    }

    /// Create a new array with length `to` out of values of `array`.
    ///
    /// If `to` > `array.length`, throws an `IndexOutOfBoundsException`.
    public static <T> T[] shrink(T[] array, int to)
        throws IndexOutOfBoundsException {
        if (to > array.length) {
            throw new IndexOutOfBoundsException(Messages.ARRAY_TOO_SMALL);
        }
        return resize(array, to);
    }

    public static <T> void fill(T[] a, T val) {
        for (int i = 0, len = a.length;
             i < len;
             i++
        ) {
            a[i] = val;
        }
    }

    public static <T> void shift(T[] a, int at, int by) {
        if (by < 0 && at <= 0) {
            System.arraycopy(a, at - by, a, at, a.length + by);
        } else {
            System.arraycopy(
                a,
                at,
                a,
                at + by,
                a.length - Math.max(by, 0) - at
            );
        }
    }

    public static <T> void shift(T[] src, T[] dest, int at, int by) {
        System.arraycopy(src, 0, dest, 0, at);
        shift(dest, at, by);
    }

    public static <T> void reverse(T[] arr) {
        for (int i = 0;
             i < arr.length / 2;
             i++
        ) {
            T t = arr[i];
            arr[i] = arr[arr.length - 1 - i];
            arr[arr.length - 1 - i] = t;
        }
    }
}
