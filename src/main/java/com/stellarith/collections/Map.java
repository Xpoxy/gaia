package com.stellarith.collections;

import java.util.Iterator;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class Map<K, V> extends Collection<K, V>
    implements Iterable<Pair<K, V>>, Filterable<Pair<K, V>, Pair<K, V>>
{
    @Override
    public abstract int length();

    public abstract Pair<K, V> getEntry(K key);

    @Override
    public abstract V get(K key);

    /// Whether this map contains the specific `pair` or not.
    @Override
    public abstract boolean contains(Pair<K, V> pair);

    /// Whether this map contains `key` or not.
    public abstract boolean containsKey(K key);

    /// Whether this map contains `value` or not.
    public abstract boolean containsValue(V value);

    @Override
    public abstract void insert(K key, V value);

    @Override
    public abstract V remove(K key) throws IndexOutOfBoundsException;

    @Override
    public abstract @NotNull Iterator<Pair<K, V>> iterator();

    @Override
    public Optional<Pair<K, V>> find(Predicate<Pair<K, V>> filter) {
        for (Pair<K, V> e : this) {
            if (filter.test(e)) {
                return Optional.of(e);
            }
        }
        return Optional.empty();
    }

    public <Q, U, M extends Map<Q, U>> M map(
        BiFunction<K, V, Pair<Q, U>> mapper,
        Supplier<M> constructor
    ) {
        M map = constructor.get();
        for (Pair<K, V> pair : this) {
            Pair<Q, U> p = mapper.apply(pair.key(), pair.value());
            map.insert(p.key(), p.value());
        }
        return map;
    }

    public <M extends Map<V, K>> M reverse(
        Supplier<M> constructor
    ) {
        M map = constructor.get();
        for (Pair<K, V> pair : this) {
            map.insert(pair.value(), pair.key());
        }
        return map;
    }

    public <U, L extends List<U>> L toList(
        Function<Pair<K, V>, U> mapper,
        Function<Integer, L> constructor
    ) {
        L list = constructor.apply(this.length());
        for (Pair<K, V> pair : this) {
            list.push(mapper.apply(pair));
        }
        return list;
    }

    public <L extends List<Pair<K, V>>> L toList(
        Function<Integer, L> constructor
    ) {
        return this.toList(v -> v, constructor);
    }

    @SuppressWarnings("unchecked")
    public Pair<K, V>[] toArray() {
        Pair<K, V>[] arr = new Pair[this.length()];
        int i = 0;
        for (Pair<K, V> pair : this) {
            arr[i] = pair;
            i++;
        }
        return arr;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("{ ");
        for (Pair<K, V> entry : this) {
            entry.writeString(builder);
            builder.append(", ");
        }
        builder.setLength(builder.length() - (this.length() > 0 ? 2 : 1));
        builder.append(" }");
        return builder.toString();
    }

    @Nullable
    public Pair<K, V> best(BiPredicate<Pair<K, V>, Pair<K, V>> compare) {
        Pair<K, V> best = null;
        for (Pair<K, V> p : this) {
            if (compare.test(best, p)) {
                best = p;
            }
        }
        return best;
    }
}
