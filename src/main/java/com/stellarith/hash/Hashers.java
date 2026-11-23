package com.stellarith.hash;

public class Hashers {
    public static final Hasher<Integer> INTEGER = new Hasher<>() {
        public int hash(Integer v) {
            return v;
        }

        public boolean eq(Integer a, Integer b) {
            return a.equals(b);
        }
    };
}
