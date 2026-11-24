package com.stellarith.hash;

public interface Hasher<T> {
    int hash(T value);
}
