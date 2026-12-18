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
public class Vec<T> extends ExpandingList<T> {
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

    public Vec(Vec<T> contents) {
        this.length = contents.length();
        this.contents = contents.contents.clone();
    }

    @SuppressWarnings("unchecked")
    public Vec(int capacity) {
        this((T[]) new Object[capacity], 0);
    }

    public Vec() {
        this(0);
    }

    private static int calculateNewCap(int capacity, int least) {
        int required = capacity + least;
        if (required <= capacity) {
            return capacity;
        }
        if (required > Integer.MAX_VALUE - 8) {
            throw new OutOfMemoryError(Messages.VEC_TOO_LARGE);
        }

        int newCap = Math.max(required, Math.max(4, capacity * 2));
        newCap = Math.min(newCap, Integer.MAX_VALUE - 8);

        return newCap;
    }

    @SuppressWarnings("unchecked")
    private void shift(int at, int offset) {
        if (offset > 0) {
            if (this.needExpand(offset)) {
                int newCap = calculateNewCap(this.capacity(), offset);
                T[] newContents = (T[]) new Object[newCap];
                Arrays.shift(this.contents, newContents, at, offset);
                this.contents = newContents;
            } else {
                Arrays.shift(this.contents, at, offset);
            }
        } else {
            Arrays.shift(this.contents, at, offset);
        }
        this.length += offset;
    }

    /// Amount of elements inside this vector.
    @Override
    public int length() {
        return this.length;
    }

    @Override
    public T get(NonNegative<Integer> index) throws IndexOutOfBoundsException {
        return this.contents[index.getValue()];
    }

    @Override
    public void set(NonNegative<Integer> index, T value)
        throws IndexOutOfBoundsException {
        this.contents[index.getValue()] = value;
    }

    /// Inserts `value` at `index`, shifting all elements once.
    @Override
    public void insert(NonNegative<Integer> index, T value)
        throws IndexOutOfBoundsException {
        int at = index.getValue();
        int len = this.length();
        if (at == len) {
            this.push(value);
            return;
        } else if (at > len) {
            throw new IndexOutOfBoundsException();
        }

        this.shift(at, 1);
        this.contents[at] = value;
    }

    @Override
    public @Nullable T pop() {
        int len = this.length();
        if (len < 1) {
            return null;
        }
        this.length--;
        return this.contents[len - 1];
    }

    @Override
    public T remove(NonNegative<Integer> index) {
        int at = index.getValue();
        int len = this.length();
        if (at >= len) {
            throw new IndexOutOfBoundsException();
        } else if (at == len - 1) {
            return this.pop();
        }
        T value = this.contents[at];
        this.shift(at + 1, -1);
        return value;
    }

    /// Clears all elements of this vector.
    @Override
    public void clear() {
        this.truncate(NonNegative.of(0));
    }

    /// Maximum amount of elements this vector can hold before expanding.
    @Override
    public int capacity() {
        return this.contents.length;
    }

    protected void expand(int least) throws OutOfMemoryError {
        int cap = this.capacity();
        int newCap = calculateNewCap(cap, least);
        if (cap != newCap) {
            this.contents = Arrays.expand(this.contents, newCap);
        }
    }

    protected void expand() {
        this.expand(1);
    }

    @SuppressWarnings("unchecked")
    protected void expandShifted(int at, int least, int offset)
        throws IndexOutOfBoundsException {
        int len = this.length();
        if (at >= len) {
            throw new IndexOutOfBoundsException();
        }
        if (offset > least) {
            throw new IndexOutOfBoundsException();
        }
        int cap = this.capacity();
        int newCap = calculateNewCap(cap, least);
        if (cap != newCap) {
            T[] newContents = (T[]) new Object[newCap];
            System.arraycopy(
                this.contents,
                at,
                newContents,
                at + offset,
                this.contents.length - at
            );
            this.contents = newContents;
        }
    }

    protected void expandShifted(int at, int by) {
        this.expandShifted(at, by, by);
    }

    protected void expandShifted(int at) {
        this.expandShifted(at, 1, 1);
    }

    /// Adds the `value` to the back of this vector.
    @Override
    public void push(T value) throws OutOfMemoryError {
        if (this.needExpand()) {
            this.expand();
        }
        this.contents[this.length] = value;
        this.length++;
    }

    /// Adds `many` elements from `values` to the back of this vector.
    @Override
    public void push(T[] values, Positive<Integer> many)
        throws OutOfMemoryError {
        int manyValue = many.getValue();
        if (this.needExpand(manyValue)) {
            this.expand(manyValue);
        }
        System.arraycopy(values, 0, this.contents, this.length, manyValue);
        this.length += manyValue;
    }

    @Override
    public <I extends Iterable<T>> void push(I stream, Positive<Integer> many) {
        int manyValue = many.getValue();
        if (this.needExpand(manyValue)) {
            this.expand(manyValue);
        }
        int i = 0;
        int len = this.length();
        for (T ele : stream) {
            this.contents[i + len] = ele;
            i++;
            if (i >= manyValue) {
                break;
            }
        }
        this.length += manyValue;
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

    @Override
    public Optional<Integer> findLast(Predicate<T> filter) {
        int len = this.length();
        for (int i = 0;
             i < len;
             i++
        ) {
            if (filter.test(this.contents[len - i - 1])) {
                return Optional.of(len - i - 1);
            }
        }
        return Optional.empty();
    }

    @Override
    public T[] toArray() {
        return Arrays.shrink(this.contents, this.length());
    }

    @Override
    public Vec<T> clone() {
        return new Vec<>(this);
    }
}
