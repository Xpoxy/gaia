package com.stellarith.math;

public class NumberTheory {
    public static double logBaseTwo(double n) {
        return Math.log(n) / Math.log(2);
    }

    /// Whether `value` is even or not.
    public static <T extends Number> boolean isEven(T value) {
        long l = value.longValue();
        return l % 2 == 0;
    }

    private static <T extends Number> boolean isOddNumberPrime(T value) {
        long l = value.longValue();
        if (l % 3 == 0) {
            return false;
        }
        for (int i = 5;
             i <= java.lang.Math.sqrt(l);
             i += 2
        ) {
            if (l % i == 0) {
                return false;
            }
        }
        return true;
    }

    /// Returns whether `value` is prime or not.
    public static <T extends Number> boolean isPrime(T value) {
        if (isEven(value)) {
            return false;
        }
        return isOddNumberPrime(value);
    }

    /// Returns `start` if it is prime. Returns the first prime number after
    /// `start` otherwise.
    public static long nextPrime(long start) {
        if (isEven(start)) {
            start++;
        }
        while (!isOddNumberPrime(start)) {
            start += 2;
        }
        return start;
    }

    /// Returns `start` it is prime. Returns the first prime number after
    /// `start` otherwise.
    public static int nextPrime(int start) {
        return (int) nextPrime((long) start);
    }
}
