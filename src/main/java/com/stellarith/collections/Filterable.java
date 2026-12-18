package com.stellarith.collections;

import java.util.Optional;
import java.util.function.BiPredicate;
import java.util.function.Predicate;

public interface Filterable<R, T> {
    Optional<R> find(Predicate<T> filter);

    default boolean any(Predicate<T> filter) {
        return this.find(filter).isPresent();
    }

    default boolean all(Predicate<T> filter) {
        return this.find(filter.negate()).isEmpty();
    }

    default boolean contains(T value) {
        return this.find(v -> v.equals(value)).isPresent();
    }
}
