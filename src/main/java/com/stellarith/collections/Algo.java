package com.stellarith.collections;

import com.stellarith.hash.Hasher;
import com.stellarith.range.NonNegative;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Algo {
    public static <T> void bfsConnected(
        List<List<T>> adj,
        Hasher<T> hasher,
        Predicate<T> earlyExit
    ) {
        Map<T, Boolean> visited = new HashMap<>(hasher);

        List<T> src = adj.get(NonNegative.of(0));
        DoublyLinkedList<List<T>> queue = new DoublyLinkedList<>();
        visited.insert(src.get(NonNegative.of(0)), true);
        queue.push(src);

        while (!queue.isEmpty()) {
            List<T> curAdj = queue.popFront();
            T cur = curAdj.get(NonNegative.of(0));
            if (earlyExit.test(cur)) {
                return;
            }

            for (int i = 1;
                 i < curAdj.length();
                 i++
            ) {
                T other = curAdj.get(NonNegative.of(i));
                if (!visited.containsKey(other)) {
                    visited.insert(other, true);
                    //                    queue.push(); idk
                }
            }
        }

        //        boolean[] visited = new boolean[adj.length()];
        //        DoublyLinkedList<T> res = new DoublyLinkedList<>();
        //
        //        int src = 0;
        //        DoublyLinkedList<Integer> q = new DoublyLinkedList<>();
        //        visited[src] = true;
        //        q.push(src);
        //
        //        while (!q.isEmpty()) {
        //            int curr = q.popFront();
        //            if (earlyExit.test(curr)) {
        //                return;
        //            }
        //
        //            for (T x : adj.get(NonNegative.of(curr))) {
        //                if (!visited[x]) {
        //                    visited[x] = true;
        //                    q.add(x);
        //                }
        //            }
        //        }
    }

    public static <T> void bfsConnected(
        List<List<T>> adj,
        Hasher<T> hasher,
        Consumer<T> call
    ) {
        bfsConnected(
            adj, hasher, (t) -> {
                call.accept(t);
                return false;
            }
        );
    }

    public static <T, L extends List<T>> L bfsConnected(
        List<List<T>> adj,
        Hasher<T> hasher,
        Predicate<T> filter,
        Supplier<L> constructor
    ) {
        L list = constructor.get();
        bfsConnected(
            adj, hasher, v -> {
                if (filter.test(v)) {
                    list.push(v);
                }
                return false;
            }
        );
        return list;
    }
}
