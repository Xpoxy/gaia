package com.stellarith.collections;

import com.stellarith.range.NonNegative;

import java.util.Comparator;

public class PriorityQueue<T> extends DoublyLinkedList<T> {
    private final Comparator<? super T> comparator;

    public PriorityQueue(Comparator<? super T> comparator) {
        this.comparator = comparator;
    }

    @Override
    public void push(T value) throws OutOfMemoryError {
        this.add(value);
    }

    public void add(T value) {
        int i = this.length();
        super.push(value);

        while (i > 0) {
            int parent = (i - 1) / 2;
            T parentValue = this.getNonNegative(parent);
            if (this.comparator.compare(value, parentValue) >= 0) {
                break;
            }
            this.setNonNegative(i, parentValue);
            i = parent;
        }
        this.setNonNegative(i, value);
    }

    public T poll() {
        if (this.length() == 0) {
            return null;
        }

        T result = this.getNonNegative(0);
        T last = this.getNonNegative(this.length() - 1);
        super.pop();
        if (this.length() == 0) {
            return result;
        }

        int i = 0;
        while (2 * i + 1 < this.length()) {
            int child = 2 * i + 1;
            if (child + 1 < this.length() &&
                this.comparator.compare(
                    this.getNonNegative(child + 1),
                    this.getNonNegative(child)
                ) < 0) {
                child++;
            }
            if (this.comparator.compare(last, this.getNonNegative(child)) <=
                0) {
                break;
            }
            this.setNonNegative(i, this.getNonNegative(child));
            i = child;
        }
        this.setNonNegative(i, last);
        return result;
    }

    public boolean isEmpty() {
        return this.length() == 0;
    }

    private T getNonNegative(int index) {
        return super.get(new NonNegative<>(index));
    }

    private void setNonNegative(int index, T value) {
        super.set(new NonNegative<>(index), value);
    }
}