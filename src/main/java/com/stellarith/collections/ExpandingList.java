package com.stellarith.collections;

import com.stellarith.range.Positive;

public abstract class ExpandingList<T> extends List<T> {
    public abstract int capacity();

    /// Amount of elements that can be added to this list until it expands.
    public int spaceLeft() {
        return this.capacity() - this.length();
    }

    protected boolean needExpand(int manyElements) {
        return this.length() > this.capacity() - manyElements;
    }

    protected boolean needExpand() {
        return this.needExpand(1);
    }

    @Override
    public abstract void push(T[] values, Positive<Integer> many);

    @Override
    public abstract <I extends Iterable<T>> void push(
        I stream,
        Positive<Integer> many
    );
}
