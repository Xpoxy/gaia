package com.stellarith.collections;

public abstract class Collection<K, V> implements Cloneable {
    public abstract int length();

    public boolean isEmpty() {
        return this.length() < 1;
    }

    public abstract V get(K key);

    public abstract void insert(K key, V value);

    public abstract V remove(K key);

    public abstract void clear();

    @Override
    @SuppressWarnings("unchecked")
    public Collection<K, V> clone() {
        try {
            return (Collection<K, V>) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError();
        }
    }
}
