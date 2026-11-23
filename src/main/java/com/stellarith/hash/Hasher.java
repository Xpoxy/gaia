package com.stellarith.hash;

public interface Hasher<T> {
    int hash(T value);
    boolean eq(T lhs, T rhs);
}
