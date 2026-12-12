package com.stellarith.collections;

import java.util.Iterator;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Graph {
    public static <S, T, G extends List<Node<T>>> G of(
        Iterator<S> src,
        Function<? super S, ? extends T> valueOf,
        Function<? super T, ? extends Iterator<? extends T>> adjFactory,
        Supplier<G> constructor
    ) {
        G graph = constructor.get();
        src.forEachRemaining(s -> graph.push(FunctionalNode.of(
            valueOf.apply(s),
            adjFactory
        )));
        return graph;
    }

    public static <T, G extends List<Node<T>>> G of(
        Iterator<T> src,
        Function<? super T, ? extends Iterator<? extends T>> adjFactory,
        Supplier<G> constructor
    ) {
        return of(src, Function.identity(), adjFactory, constructor);
    }

    public static <T> void bfsPass(
        Node<T> node,
        Predicate<T> earlyExit,
        Visitor<T> visitor,
        List<Node<T>> queue
    ) {
        T cur = node.self();
        visitor.visit(cur);
        if (earlyExit.test(cur)) {
            queue.clear();
            return;
        }

        node.adj().forEachRemaining(otherNode -> {
            T o = otherNode.self();
            if (!visitor.hasVisited(o)) {
                queue.push(otherNode);
            }
        });
    }

    @SuppressWarnings("ConstantConditions")
    public static <T, G extends Iterator<Node<T>>> void bfs(
        G graph,
        Predicate<T> earlyExit,
        Visitor<T> visitor
    ) {
        DoublyLinkedList<Node<T>> queue = new DoublyLinkedList<>();
        Node<T> srcNode = graph.next();
        queue.push(srcNode);

        while (!queue.isEmpty()) {
            Node<T> cur = queue.popFront();
            bfsPass(cur, earlyExit, visitor, queue);
        }
    }

    public static <T, L extends List<T>, G extends Iterator<Node<T>>> L bfs(
        G graph,
        Predicate<T> filter,
        Visitor<T> visitor,
        Supplier<L> constructor
    ) {
        L list = constructor.get();
        bfs(
            graph, t -> {
                if (filter.test(t)) {
                    list.push(t);
                }
                return false;
            }, visitor
        );
        return list;
    }

    @SuppressWarnings("ConstantConditions")
    public static <T, G extends Iterator<Node<T>>> void dfs(
        G graph,
        Predicate<T> earlyExit,
        Visitor<T> visitor
    ) {
        List<Node<T>> queue = new Vec<>();
        Node<T> srcNode = graph.next();
        queue.push(srcNode);

        while (!queue.isEmpty()) {
            Node<T> cur = queue.pop();
            bfsPass(cur, earlyExit, visitor, queue);
        }
    }

    public static <T, L extends List<T>, G extends Iterator<Node<T>>> L dfs(
        G graph,
        Predicate<T> filter,
        Visitor<T> visitor,
        Supplier<L> constructor
    ) {
        L list = constructor.get();
        dfs(
            graph, t -> {
                if (filter.test(t)) {
                    list.push(t);
                }
                return false;
            }, visitor
        );
        return list;
    }

    public interface Node<T> {
        T self();

        Iterator<Node<T>> adj();
    }

    private record FunctionalNode<T>(
        T value,
        Function<? super T, ? extends Iterator<? extends T>> neighbors
    ) implements Node<T>
    {

        private static <T> Node<T> of(
            T value,
            Function<? super T, ? extends Iterator<? extends T>> neighbors
        ) {
            return new FunctionalNode<>(value, neighbors);
        }

        @Override
        public T self() {
            return this.value;
        }

        @Override
        public Iterator<Node<T>> adj() {
            Iterator<? extends T> it = neighbors.apply(value);
            return new Iterator<>() {
                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public Node<T> next() {
                    return new FunctionalNode<>(it.next(), neighbors);
                }
            };
        }
    }
}
