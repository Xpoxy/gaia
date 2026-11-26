package com.stellarith.collections;

import com.stellarith.hash.Hasher;
import com.stellarith.math.NumberTheory;
import org.jetbrains.annotations.NotNull;

public class HashMap<K, V> {
    private static final float LOAD_FACTOR = 0.7f;
    private static final int INITIAL_CAPACITY = 53;
    private final Hasher<K> hasher;
    private int bucketsLength;
    private int threshold;
    private Bucket<K, V>[] buckets;
    private int length;

    @SuppressWarnings("unchecked")
    public HashMap(Hasher<K> hasher, int capacity) {
        this.hasher = hasher;
        this.bucketsLength = 0;
        this.threshold = (int) (capacity * LOAD_FACTOR);
        this.buckets = new Bucket[capacity];
        this.length = 0;
    }

    public HashMap(Hasher<K> hasher) {
        this(hasher, INITIAL_CAPACITY);
    }

    private static <K, V> boolean place(
        Bucket<K, V>[] buckets,
        int index,
        Entry<K, V> entry
    ) {
        var has = buckets[index];
        if (has == null) {
            has = new Bucket.Single<>(entry);
            buckets[index] = has;
            return true;
        } else {
            buckets[index] = has.insert(entry);
            return false;
        }
    }

    /// Maximum amount of buckets this map can hold.
    public int capacity() {
        return this.buckets.length;
    }

    /// Amount of elements inside this map.
    public int length() {
        return this.length;
    }

    private int indexOf(K key, int capacity) {
        int h = this.hasher.hash(key);
        // make sure h lies inside [0, capacity]:
        h ^= (h >>> 16);
        return h & (capacity - 1);
    }

    private int indexOf(K key) {
        return indexOf(key, this.capacity());
    }

    private Bucket<K, V> getBucket(K key) {
        return this.buckets[this.indexOf(key)];
    }

    /// Whether this map contains `key` or not.
    @SuppressWarnings("unused")
    public boolean contains(K key) {
        return switch (this.getBucket(key)) {
            case null -> false;
            case Bucket.Single<K, V> _s -> true;
            case Bucket.Many<K, V> m -> m.contains(key);
        };
    }

    /// Gets the entry of `key`. Returns `null` if `key` doesn't exist on the
    /// map.
    public Entry<K, V> getEntry(K key) {
        return switch (this.getBucket(key)) {
            case null -> null;
            case Bucket.Single<K, V>(var e) -> e;
            case Bucket.Many<K, V> m -> m.findEntry(key);
        };
    }

    /// Gets the value of `key`. Returns `null` if `key` doesn't exist on the
    /// map.
    public V get(K key) {
        Entry<K, V> e = this.getEntry(key);
        if (e != null) {
            return e.value();
        }
        return null;
    }

    private boolean needExpand() {
        return this.bucketsLength > this.threshold;
    }

    private void rehash(
        Bucket<K, V>[] buckets,
        Entry<K, V> entry,
        int capacity
    ) {
        if (entry == null) {
            return;
        }
        int ind = this.indexOf(entry.key(), capacity);
        place(buckets, ind, entry);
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
                case Bucket.Single<K, V>(var e) ->
                    rehash(newBuckets, e, newCap);
                case Bucket.Many<K, V> m -> {
                    for (Entry<K, V> e : m.entries) {
                        rehash(newBuckets, e, newCap);
                    }
                }
            }
        }
        this.buckets = newBuckets;
    }

    /// Adds the pair `key`, `value` to the map.
    public void insert(K key, V value) {
        if (this.needExpand()) {
            this.expand();
        }
        int ind = this.indexOf(key);
        Entry<K, V> e = new Entry<>(key, value);
        if (place(this.buckets, ind, e)) {
            this.bucketsLength++;
        }
        this.length++;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("{ ");
        for (Bucket<K, V> bucket : this.buckets) {
            if (bucket == null) {
                continue;
            }
            bucket.writeString(builder);
            builder.append(", ");
        }
        builder.setLength(builder.length() - (this.bucketsLength > 0 ? 2 : 1));
        builder.append(" }");
        return builder.toString();
    }

    private sealed interface Bucket<K, V> {
        Bucket<K, V> insert(Entry<K, V> entry);

        void writeString(StringBuilder builder);

        record Single<K, V>(Entry<K, V> entry) implements Bucket<K, V> {
            @Override
            public Bucket<K, V> insert(Entry<K, V> entry) {
                Vec<Entry<K, V>> entries = new Vec<>(2);
                entries.push(this.entry);
                entries.push(entry);
                return new Bucket.Many<>(entries);
            }

            @Override
            public void writeString(StringBuilder builder) {
                this.entry().writeString(builder);
            }
        }

        record Many<K, V>(Vec<Entry<K, V>> entries) implements Bucket<K, V> {
            public boolean contains(K key) {
                for (Entry<K, V> entry : entries) {
                    if (entry.key() == key) {
                        return true;
                    }
                }
                return false;
            }

            public Entry<K, V> findEntry(K key) {
                for (Entry<K, V> entry : entries) {
                    if (entry.key() == key) {
                        return entry;
                    }
                }
                return null;
            }

            @Override
            public Bucket<K, V> insert(Entry<K, V> entry) {
                this.entries.push(entry);
                return this;
            }

            @Override
            public void writeString(StringBuilder builder) {
                for (Entry<K, V> entry : this.entries) {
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

    /// An entry on a hash map.
    public record Entry<K, V>(
        K key,
        V value
    )
    {
        public void writeString(StringBuilder builder) {
            builder.append(this.key());
            builder.append(": ");
            builder.append(this.value());
        }

        @NotNull
        @Override
        public String toString() {
            StringBuilder builder = new StringBuilder();
            this.writeString(builder);
            return builder.toString();
        }
    }
}
