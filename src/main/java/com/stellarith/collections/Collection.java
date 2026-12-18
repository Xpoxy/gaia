package com.stellarith.collections;

public abstract class Collection<K, V> {
    public abstract int length();

    public boolean isEmpty() {
        return this.length() < 1;
    }

    public abstract V get(K key);

    public abstract void insert(K key, V value);

    public abstract V remove(K key);

    public abstract void clear();
}
