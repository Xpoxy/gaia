package com.stellarith.collections;

import com.stellarith.range.NonNegative;
import com.stellarith.range.Positive;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public abstract class List<T> extends Collection<NonNegative<Integer>, T>
    implements Cloneable,
               Iterable<T>,
               Filterable<Integer, T>,
               EndianFilterable<Integer, T>
{
    @Override
    public abstract T get(NonNegative<Integer> index)
        throws IndexOutOfBoundsException;

    @Nullable
    public T tryGet(NonNegative<Integer> index) {
        try {
            return this.get(index);
        } catch (Exception _ignored) {
            return null;
        }
    }

    public abstract void set(NonNegative<Integer> index, T value)
        throws IndexOutOfBoundsException;

    public boolean trySet(NonNegative<Integer> index, T value) {
        try {
            this.set(index, value);
        } catch (Exception _ignored) {
            return false;
        }
        return true;
    }

    /// Adds the `value` to the back of this list.
    public abstract void push(T value) throws OutOfMemoryError;

    public T pop() {
        return this.remove(NonNegative.of(this.length() - 1));
    }

    /// Adds `many` elements from `values` to the back of this list.
    public void push(T[] values, Positive<Integer> many) {
        int i = 0;
        int manyValue = many.getValue();
        for (T value : values) {
            this.push(value);
            i++;
            if (i >= manyValue) {
                return;
            }
        }
    }

    /// Adds all elements of `values` to the back of this list.
    public void push(T[] values) throws OutOfMemoryError {
        this.push(values, Positive.of(values.length));
    }

    /// Adds `many` elements from `stream` to the back of this list.
    public <I extends Iterable<T>> void push(I stream, Positive<Integer> many)
        throws OutOfMemoryError {
        int i = 0;
        int manyValue = many.getValue();
        for (T ele : stream) {
            this.push(ele);
            i++;
            if (i >= manyValue) {
                return;
            }
        }
    }

    ///  Adds all elements of `list` to the back of this list.
    public void push(List<T> list) throws OutOfMemoryError {
        this.push(list, Positive.of(list.length()));
    }

    @Nullable
    public T last() {
        if (this.isEmpty()) {
            return null;
        }
        return this.get(NonNegative.of(this.length() - 1));
    }

    @Nullable
    public T first() {
        if (this.isEmpty()) {
            return null;
        }
        return this.get(NonNegative.of(0));
    }

    @Override
    public abstract @NotNull Iterator<T> iterator();

    @Override
    public Optional<Integer> find(Predicate<T> filter) {
        int i = 0;
        for (T e : this) {
            if (filter.test(e)) {
                return Optional.of(i);
            }
            i++;
        }
        return Optional.empty();
    }

    @Nullable
    public T findValue(Predicate<T> filter) {
        return this
            .find(filter)
            .map(i -> this.get(NonNegative.of(i)))
            .orElse(null);
    }

    public abstract Optional<Integer> findLast(Predicate<T> filter);

    @Nullable
    public T findLastValue(Predicate<T> filter) {
        return this
            .findLast(filter)
            .map(i -> this.get(NonNegative.of(i)))
            .orElse(null);
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("[ ");
        for (T t : this) {
            builder.append(t);
            builder.append(", ");
        }
        builder.setLength(builder.length() - (this.length() > 0 ? 2 : 1));
        builder.append(" ]");
        return builder.toString();
    }

    public void bubbleSort(@NotNull Comparator<? super T> cmp) {
        int end = this.length();
        boolean swapped = true;
        while (swapped && end > 1) {
            swapped = false;
            int lastSwap = 0;
            for (int i = 1;
                 i < end;
                 i++
            ) {
                T left = this.get(NonNegative.of(i - 1));
                T right = this.get(NonNegative.of(i));
                if (cmp.compare(left, right) > 0) {
                    this.set(NonNegative.of(i - 1), right);
                    this.set(NonNegative.of(i), left);
                    swapped = true;
                    lastSwap = i;
                }
            }
            end = lastSwap;
        }
    }

    @SuppressWarnings("unchecked")
    public void mergeSort(@NotNull Comparator<? super T> cmp) {
        int n = this.length();
        if (n < 2) {
            return;
        }

        T[] src = (T[]) new Object[n];
        T[] dst = (T[]) new Object[n];
        for (int i = 0;
             i < n;
             i++
        ) {
            src[i] = this.get(NonNegative.of(i));
        }

        for (long size = 1;
             size < n;
             size *= 2
        ) {
            for (long lo = 0;
                 lo < n;
                 lo += 2 * size
            ) {
                int mid = (int) Math.min(lo + size, n);
                int hi = (int) Math.min(lo + 2 * size, n);

                int left = (int) lo;
                int right = mid;
                for (int out = (int) lo;
                     out < hi;
                     out++
                ) {
                    if (left < mid &&
                        (right >= hi ||
                         cmp.compare(src[left], src[right]) <= 0)) {
                        dst[out] = src[left++];
                    } else {
                        dst[out] = src[right++];
                    }
                }
            }

            T[] tmp = src;
            src = dst;
            dst = tmp;
        }

        for (int i = 0;
             i < n;
             i++
        ) {
            this.set(NonNegative.of(i), src[i]);
        }
    }

    @Override
    public abstract List<T> clone();

    public <U> List<U> map(
        Function<T, U> mapper,
        Supplier<List<U>> constructor
    ) {
        List<U> list = constructor.get();
        for (T t : this) {
            list.push(mapper.apply(t));
        }
        return list;
    }

    @Nullable
    public T best(BiPredicate<T, T> compare) {
        T best = this.get(NonNegative.of(0));
        for (int i = 1;
             i < this.length();
             i++
        ) {
            var t = this.get(NonNegative.of(i));
            if (compare.test(best, t)) {
                best = t;
            }
        }
        return best;
    }

    public T[] toArray(T[] array) {
        for (int i = 0;
             i < Math.min(array.length, this.length());
             i++
        ) {
            array[i] = this.get(NonNegative.of(i));
        }
        return array;
    }

    public T[] toArray(Function<Integer, T[]> constructor) {
        return this.toArray(constructor.apply(this.length()));
    }

    public String joinString(CharSequence sequence) {
        StringJoiner joiner = new StringJoiner(sequence);
        for (T t : this) {
            joiner.add(t.toString());
        }
        return joiner.toString();
    }
}
