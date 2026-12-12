package com.stellarith.collections;

import java.util.Iterator;
import java.util.function.Function;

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
}
