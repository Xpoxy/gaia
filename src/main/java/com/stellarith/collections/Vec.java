package com.stellarith.collections;

import com.stellarith.range.NonNegative;
import com.stellarith.range.Positive;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class Vec<T> implements Iterable<T> {
    private int length;
    private T[] contents;

    public Vec(T[] contents) {
        this.length = contents.length;
        this.contents = contents.clone();
    }

    @SuppressWarnings("unchecked")
    public Vec(int capacity) {
        this((T[]) new Object[capacity]);
    }

    public Vec() {
        this(0);
    }

    public int length() {
        return this.length;
    }

    public int capacity() {
        return this.contents.length;
    }

    public int spaceLeft() {
        return this.capacity() - this.length;
    }

    private void expand(int least) {
        int required = this.length + least;
        if (required <= this.contents.length) {
            return;
        }
        if (required > Integer.MAX_VALUE - 8) {
            throw new OutOfMemoryError(Messages.VEC_TOO_LARGE);
        }

        int newCap = Math.max(required, Math.max(4, this.contents.length * 2));
        newCap = Math.min(newCap, Integer.MAX_VALUE - 8);
        this.contents = Arrays.expand(this.contents, newCap);
    }

    private void expand() {
        this.expand(1);
    }

    private boolean needExpand() {
        return this.length() >= this.capacity();
    }

    public void push(T value) {
        if (this.needExpand()) {
            this.expand();
        }
        this.contents[this.length] = value;
        this.length++;
    }

    public void push(T[] values, Positive<Integer> many) {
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

    public void push(T[] values) {
        this.push(values, Positive.of(values.length));
    }

    public void push(Vec<T> values, Positive<Integer> many) {
        this.push(values.contents, many);
    }

    public void fit() {
        this.contents = Arrays.shrink(this.contents, this.length);
    }

    public void truncate(NonNegative<Integer> to) {
        this.length = to.getValue();
    }

    public void clear() {
        this.truncate(NonNegative.of(0));
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("[");
        builder.append(this.length());
        builder.append("]{ ");
        for (int i = 0;
             i < this.length();
             i++
        ) {
            builder.append(this.contents[i]);
            builder.append(", ");
        }
        builder.setLength(builder.length() - (this.length() > 0 ? 2 : 1));
        builder.append(" }");
        return builder.toString();
    }

    @Override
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
