package com.stellarith.collections;

import java.util.Optional;
import java.util.function.Predicate;

public interface EndianFilterable<R, T> {
    Optional<R> findLast(Predicate<T> filter);

    default boolean anyEndian(Predicate<T> filter) {
        return this.findLast(filter).isPresent();
    }

    default boolean allEndian(Predicate<T> filter) {
        return this.findLast(filter.negate()).isEmpty();
    }

    default boolean containsEndian(T value) {
        return this.findLast(v -> v.equals(value)).isPresent();
    }
}
