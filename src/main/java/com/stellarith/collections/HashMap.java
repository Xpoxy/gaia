package com.stellarith.collections;

import com.stellarith.hash.Hasher;
import com.stellarith.math.NumberTheory;
import com.stellarith.range.NonNegative;
import java.util.Iterator;
import java.util.NoSuchElementException;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class HashMap<K, V> extends Map<K, V> {
    private static final float LOAD_FACTOR = 0.7f;
    private static final int INITIAL_CAPACITY = 53;
    private final Hasher<K> hasher;
    private int threshold;
    private Bucket<K, V>[] buckets;
    private int length;

    @SuppressWarnings("unchecked")
    public HashMap(Hasher<? super K> hasher, int capacity) {
        this.hasher = (Hasher<K>) hasher;
        this.threshold = (int) (capacity * LOAD_FACTOR);
        this.buckets = new Bucket[capacity];
        this.length = 0;
    }

    public HashMap(Hasher<? super K> hasher) {
        this(hasher, INITIAL_CAPACITY);
    }

    private static <K, V> boolean place(
        Bucket<K, V>[] buckets,
        @NotNull Hasher<K> hasher,
        int index,
        @NotNull Pair<K, V> entry
    ) {
        Bucket<K, V> has = buckets[index];
        if (has == null) {
            buckets[index] = new Bucket.Single<>(entry);
            return true;
        }
        int lenBefore = has.length();
        buckets[index] = has.insert(hasher, entry);
        return lenBefore != buckets[index].length();
    }

    private static <K, V> V pop(
        Bucket<K, V>[] buckets,
        int index,
        @NotNull K key
    ) {
        Bucket<K, V> has = buckets[index];
        if (has == null) {
            return null;
        }
        var result = has.remove(key);
        buckets[index] = result.right();
        return result.left();
    }

    /// Maximum amount of buckets this map can hold.
    public int capacity() {
        return this.buckets.length;
    }

    /// Amount of elements inside this map.
    @Override
    public int length() {
        return this.length;
    }

    private int indexOf(@NotNull K key, int capacity) {
        int h = this.hasher.hash(key);
        // make sure h lies inside [0, capacity]:
        h ^= (h >>> 16);
        return h & (capacity - 1);
    }

    private int indexOf(@NotNull K key) {
        return indexOf(key, this.capacity());
    }

    private Bucket<K, V> getBucket(@NotNull K key) {
        return this.buckets[this.indexOf(key)];
    }

    @Override
    public boolean contains(Pair<K, V> pair) {
        return switch (this.getBucket(pair.key())) {
            case null -> false;
            case Bucket.Single<K, V>(var e) ->
                this.hasher.similar(e.key(), pair.key()) &&
                e.value().equals(pair.value());
            case Bucket.Many<K, V> m -> m.contains(this.hasher, pair);
        };
    }

    @Override
    @SuppressWarnings("unused")
    public boolean containsKey(@NotNull K key) {
        return switch (this.getBucket(key)) {
            case null -> false;
            case Bucket.Single<K, V>(var e) ->
                this.hasher.similar(e.key(), key);
            case Bucket.Many<K, V> m -> m.containsKey(this.hasher, key);
        };
    }

    @Override
    public boolean containsValue(V value) {
        for (Pair<K, V> pair : this) {
            if (pair.value().equals(value)) {
                return true;
            }
        }
        return false;
    }

    /// Gets the entry of `key`. Returns `null` if `key` doesn't exist on the
    /// map.
    @Override
    public Pair<K, V> getEntry(@NotNull K key) {
        return switch (this.getBucket(key)) {
            case null -> null;
            case Bucket.Single<K, V>(Pair<K, V> e) ->
                this.hasher.similar(e.key(), key) ? e : null;
            case Bucket.Many<K, V> m -> m.findEntry(this.hasher, key);
        };
    }

    /// Gets the value of `key`. Returns `null` if `key` doesn't exist on the
    /// map.
    @Override
    @Nullable
    public V get(@NotNull K key) {
        Pair<K, V> e = this.getEntry(key);
        if (e != null) {
            return e.value();
        }
        return null;
    }

    public void set(@NotNull K key, @NotNull V value) {
        this.remove(key);
        this.insert(key, value);
    }

    private boolean needExpand() {
        return this.length() > this.threshold;
    }

    private void rehash(
        Bucket<K, V>[] buckets,
        @NotNull Pair<K, V> entry,
        int capacity
    ) {
        int ind = this.indexOf(entry.key(), capacity);
        place(buckets, this.hasher, ind, entry);
    }

    @SuppressWarnings("unchecked")
    private void expand() {
        int newCap = NumberTheory.nextPrime(this.capacity() * 2);
        this.threshold = (int) (newCap * LOAD_FACTOR);
        Bucket<K, V>[] newBuckets = new Bucket[newCap];
        for (Bucket<K, V> bucket : this.buckets) {
            switch (bucket) {
                case null -> {
                }
                case Bucket.Single<K, V>(Pair<K, V> e) -> {
                    rehash(newBuckets, e, newCap);
                }
                case Bucket.Many<K, V> m -> {
                    for (Pair<K, V> e : m.entries) {
                        rehash(newBuckets, e, newCap);
                    }
                }
            }
        }
        this.buckets = newBuckets;
    }

    @Override
    @Nullable
    public V remove(@NotNull K key) {
        int ind = this.indexOf(key);
        V value = pop(this.buckets, ind, key);
        if (value != null) {
            this.length--;
        }
        return value;
    }

    @Override
    public void clear() {
        Arrays.fill(this.buckets, null);
        this.length = 0;
    }

    /// Adds the pair `key`, `value` to the map. Returns the old value.
    @Override
    public void insert(@NotNull K key, V value) {
        if (this.needExpand()) {
            this.expand();
        }
        int ind = this.indexOf(key);
        Pair<K, V> e = new Pair<>(key, value);
        if (place(this.buckets, this.hasher, ind, e)) {
            this.length++;
        }
    }

    @Override
    @NotNull
    public Iterator<Pair<K, V>> iterator() {
        return new Iterator<>() {
            private int found = 0;
            private int cursor = 0;
            private int manyCursor = 0;

            @Override
            public boolean hasNext() {
                return this.found < HashMap.this.length;
            }

            @Override
            public Pair<K, V> next() {
                if (this.found >= HashMap.this.length) {
                    throw new NoSuchElementException();
                }

                Bucket<K, V> bucket = HashMap.this.buckets[this.cursor];
                while (bucket == null || this.manyCursor >= bucket.length()) {
                    this.manyCursor = 0;
                    bucket = HashMap.this.buckets[++this.cursor];
                }

                this.manyCursor++;
                this.found++;
                return switch (bucket) {
                    case Bucket.Single(Pair<K, V> e) -> e;
                    case Bucket.Many(Vec<Pair<K, V>> es) ->
                        es.get(NonNegative.of(this.manyCursor - 1));
                };
            }
        };
    }

    private sealed interface Bucket<K, V> {
        int length();

        Bucket<K, V> insert(
            @NotNull Hasher<K> hasher,
            @NotNull Pair<K, V> entry
        );

        Pair<@Nullable V, @Nullable Bucket<K, V>> remove(K key);

        void writeString(StringBuilder builder);

        record Single<K, V>(
            @NotNull
            Pair<K, V> entry
        ) implements Bucket<K, V>
        {
            @Override
            public Bucket<K, V> insert(
                @NotNull Hasher<K> hasher,
                @NotNull Pair<K, V> entry
            ) {
                if (hasher.similar(this.entry.key(), entry.key())) {
                    return new Bucket.Single<>(entry);
                }
                Vec<Pair<K, V>> entries = new Vec<>(2);
                entries.push(this.entry);
                entries.push(entry);
                return new Bucket.Many<>(entries);
            }

            @Override
            public int length() {
                return 1;
            }

            @Override
            public Pair<V, Bucket<K, V>> remove(K key) {
                return new Pair<>(this.entry.value(), null);
            }

            @Override
            public void writeString(StringBuilder builder) {
                this.entry().writeString(builder);
            }
        }

        record Many<K, V>(
            @NotNull
            Vec<Pair<K, V>> entries
        ) implements Bucket<K, V>
        {
            public boolean contains(Hasher<K> hasher, Pair<K, V> pair) {
                return this.entries.any(e -> hasher.similar(
                    pair.key(),
                    e.key()
                ) && e.value().equals(pair.value()));
            }

            public boolean containsKey(Hasher<K> hasher, K key) {
                return this.entries.any(e -> hasher.similar(e.key(), key));
            }

            public boolean containsValue(V value) {
                return this.entries.any(e -> e.value().equals(value));
            }

            public Pair<K, V> findEntry(Hasher<K> hasher, K key) {
                return this.entries.findValue(e -> hasher.similar(
                    e.key(),
                    key
                ));
            }

            @Override
            public int length() {
                return this.entries.length();
            }

            @Override
            public Bucket<K, V> insert(
                @NotNull Hasher<K> hasher,
                @NotNull Pair<K, V> entry
            ) {
                for (int i = 0;
                     i < this.entries.length();
                     i++
                ) {
                    NonNegative<Integer> in = NonNegative.of(i);
                    var e = this.entries.get(in);
                    if (hasher.similar(e.key(), entry.key())) {
                        this.entries.set(in, entry);
                        return this;
                    }
                }
                this.entries.push(entry);
                return this;
            }

            @Override
            @NotNull
            public Pair<V, Bucket<K, V>> remove(K key) {
                Pair<K, V> removed = this.entries.swapRemoveFirst(e -> e
                    .key()
                    .equals(key));
                if (removed == null) {
                    return new Pair<>(null, this);
                }
                if (this.entries.length() < 2) {
                    return new Pair<>(
                        removed.value(),
                        new Bucket.Single<>(this.entries.get(NonNegative.of(0)))
                    );
                }
                return new Pair<>(removed.value(), this);
            }

            @Override
            public void writeString(StringBuilder builder) {
                for (Pair<K, V> entry : this.entries) {
                    if (entry == null) {
                        continue;
                    }
                    entry.writeString(builder);
                    builder.append(", ");
                }
                builder.setLength(builder.length() - 2);
            }
        }
    }
}
