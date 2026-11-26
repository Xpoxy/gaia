package com.stellarith;

public class Math {
    public static <T extends Number & Comparable<T>> boolean isPrime(T value) {
        long l = value.longValue();
        if (l % 2 == 0) {
            return false;
        }
        if (l % 3 == 0) {
            return false;
        }
        for (int i = 5;
             i < java.lang.Math.sqrt(l);
             i += 2
        ) {
            if (l % i == 0) {
                return false;
            }
        }
        return true;
    }

    public static long nextPrime(long start) {
        if (start % 2 == 0) {
            start++;
        }
        while (!isPrime(start)) {
            start += 2;
        }
        return start;
    }

    public static int nextPrime(int start) {
        return (int) nextPrime((long) start);
    }
}
