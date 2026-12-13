package com.stellarith.collections;

import java.util.function.Function;
import org.jetbrains.annotations.NotNull;

/// Two values of types `K` and `V`.
public record Pair<K, V>(
    K key,
    V value
)
{
    public static <K, V> Pair<K, V> of(K key, V value) {
        return new Pair<>(key, value);
    }

    public K left() {
        return key;
    }

    public V right() {
        return value;
    }

    public Pair<V, K> reverse() {
        return new Pair<>(this.right(), this.left());
    }

    public <U> Pair<K, U> map(Function<V, U> mapper) {
        return new Pair<>(this.key(), mapper.apply(this.value()));
    }

    public void writeString(StringBuilder builder) {
        builder.append(this.key());
        builder.append(": ");
        builder.append(this.value());
    }

    @NotNull
    @Override
    public String toString() {
        return this.key() + ": " + this.value();
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Pair(Object key1, Object value1)) {
            return key1.equals(this.key()) && value1.equals(this.value());
        }
        return false;
    }
}
