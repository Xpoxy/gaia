package com.stellarith.collections;

import java.util.Iterator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class Iterators {
    private Iterators() {
    }

    public static <A, B> Iterator<B> map(
        Iterator<A> it,
        Function<? super A, ? extends B> f
    ) {
        return new Iterator<>() {
            @Override
            public boolean hasNext() {
                return it.hasNext();
            }

            @Override
            public B next() {
                return f.apply(it.next());
            }
        };
    }

    public static <T, L extends List<T>> L collect(
        Iterator<T> it,
        Predicate<T> filter,
        Supplier<L> constructor
    ) {
        L list = constructor.get();
        it.forEachRemaining(v -> {
            if (filter.test(v)) {
                list.push(v);
            }
        });
        return list;
    }

    public static <T, L extends List<T>> L collect(
        Iterator<T> it,
        Supplier<L> constructor
    ) {
        L list = constructor.get();
        it.forEachRemaining(list::push);
        return list;
    }
}
