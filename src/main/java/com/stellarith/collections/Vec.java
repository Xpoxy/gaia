package com.stellarith.collections;

import com.stellarith.range.NonNegative;
import com.stellarith.range.Positive;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.function.Predicate;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/// A growable array of objects of type `T`.
public class Vec<T> implements Iterable<T> {
    private int length;
    private T[] contents;

    public Vec(T[] contents, int length) {
        this.length = length;
        this.contents = contents.clone();
    }

    public Vec(T[] contents) {
        this.length = contents.length;
        this.contents = contents.clone();
    }

    @SuppressWarnings("unchecked")
    public Vec(int capacity) {
        this((T[]) new Object[capacity], 0);
    }

    public Vec() {
        this(0);
    }

    /// Amount of elements inside this vector.
    public int length() {
        return this.length;
    }

    /// Maximum amount of elements this vector can hold before expanding.
    public int capacity() {
        return this.contents.length;
    }

    /// Amount of elements that can be added to this vector until it expands.
    public int spaceLeft() {
        return this.capacity() - this.length;
    }

    public T get(NonNegative<Integer> index) throws IndexOutOfBoundsException {
        return this.contents[index.getValue()];
    }

    @Nullable
    public T getOrNull(NonNegative<Integer> index) {
        int indexValue = index.getValue();
        if (indexValue >= this.length()) {
            return null;
        }
        return this.contents[indexValue];
    }

    public void set(NonNegative<Integer> index, T value)
        throws IndexOutOfBoundsException {
        this.contents[index.getValue()] = value;
    }

    public boolean trySet(NonNegative<Integer> index, T value) {
        int indexValue = index.getValue();
        if (indexValue >= this.length()) {
            return false;
        }
        this.contents[indexValue] = value;
        return true;
    }

    private void expand(int least) throws OutOfMemoryError {
        int cap = this.capacity();
        int required = cap + least;
        if (required <= cap) {
            return;
        }
        if (required > Integer.MAX_VALUE - 8) {
            throw new OutOfMemoryError(Messages.VEC_TOO_LARGE);
        }

        int newCap = Math.max(required, Math.max(4, cap * 2));
        newCap = Math.min(newCap, Integer.MAX_VALUE - 8);
        this.contents = Arrays.expand(this.contents, newCap);
    }

    private void expand() {
        this.expand(1);
    }

    private boolean needExpand() {
        return this.length() >= this.capacity();
    }

    /// Adds the `value` to the back of this vector.
    public void push(T value) throws OutOfMemoryError {
        if (this.needExpand()) {
            this.expand();
        }
        this.contents[this.length] = value;
        this.length++;
    }

    /// Adds `many` elements from `values` to the back of this vector.
    public void push(T[] values, Positive<Integer> many)
        throws OutOfMemoryError {
        if (this.needExpand()) {
            this.expand(values.length);
        }
        System.arraycopy(
            values,
            0,
            this.contents,
            this.length,
            many.getValue()
        );
        this.length += many.getValue();
    }

    /// Adds all elements of `values` to the back of this vector.
    public void push(T[] values) throws OutOfMemoryError {
        this.push(values, Positive.of(values.length));
    }

    /// Adds `many` elements from `values` to the back of this vector.
    public void push(Vec<T> values, Positive<Integer> many)
        throws OutOfMemoryError {
        this.push(values.contents, many);
    }

    ///  Adds all elements of `values` to the back of this vector.
    public void push(Vec<T> values) throws OutOfMemoryError {
        this.push(values.contents, Positive.of(values.length()));
    }

    /// Resizes the vector to fit its length many elements.
    public void fit() {
        this.contents = Arrays.shrink(this.contents, this.length);
    }

    /// Cuts off elements from the back of this vector to have `to` many
    /// elements.
    public void truncate(NonNegative<Integer> to) {
        this.length = to.getValue();
    }

    /// Clears all elements of this vector.
    public void clear() {
        this.truncate(NonNegative.of(0));
    }

    public Optional<Integer> findFirst(Predicate<T> filter) {
        for (int i = 0;
             i < this.contents.length;
             i++
        ) {
            if (filter.test(this.contents[i])) {
                return Optional.of(i);
            }
        }
        return Optional.empty();
    }

    @Nullable
    public T findFirstValue(Predicate<T> filter) {
        return this
            .findFirst(filter)
            .map(i -> this.get(NonNegative.of(i)))
            .orElse(null);
    }

    public boolean any(Predicate<T> filter) {
        return this.findFirst(filter).isPresent();
    }

    public boolean all(Predicate<T> filter) {
        return this.findFirst(filter.negate()).isEmpty();
    }

    public boolean contains(T value) {
        return this.findFirst(v -> v.equals(value)).isPresent();
    }

    public T swapRemove(NonNegative<Integer> index)
        throws IndexOutOfBoundsException {
        int len = this.length();
        int indexValue = index.getValue();
        if (indexValue >= len) {
            throw new IndexOutOfBoundsException();
        }

        T value = this.contents[indexValue];
        if (len < 2) {
            this.clear();
            return value;
        }

        this.contents[indexValue] = this.contents[len - 1];
        this.length--;
        return value;
    }

    @Nullable
    public T swapRemoveFirst(Predicate<T> filter) {
        for (int i = 0;
             i < this.contents.length;
             i++
        ) {
            if (filter.test(this.contents[i])) {
                return this.swapRemove(NonNegative.of(i));
            }
        }
        return null;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("[ ");
        for (int i = 0;
             i < this.length();
             i++
        ) {
            builder.append(this.contents[i]);
            builder.append(", ");
        }
        builder.setLength(builder.length() - (this.length() > 0 ? 2 : 1));
        builder.append(" ]");
        return builder.toString();
    }

    @Override
    @NotNull
    public Iterator<T> iterator() {
        return new Iterator<>() {
            private int cursor = 0;

            @Override
            public boolean hasNext() {
                return cursor < Vec.this.length;
            }

            @Override
            public T next() {
                if (cursor >= Vec.this.length) {
                    throw new NoSuchElementException();
                }
                return Vec.this.contents[cursor++];
            }
        };
    }
}
