package com.stellarith.collections;

import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.types.Node;
import com.stellarith.gaia.sim.types.Road;
import com.stellarith.hash.Hasher;
import com.stellarith.hash.Hashers;
import com.stellarith.math.Dijkstra;
import java.util.Comparator;
import java.util.Iterator;
import java.util.PriorityQueue;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class Graph {
    public static <S, T> Node<T> of(
        S src,
        Function<? super S, ? extends T> valueOf,
        Function<? super T, ? extends Iterator<? extends T>> adjFactory
    ) {
        return FunctionalNode.of(valueOf.apply(src), adjFactory);
    }

    public static <T> Node<T> of(
        T src,
        Function<? super T, ? extends Iterator<? extends T>> adjFactory
    ) {
        return of(src, Function.identity(), adjFactory);
    }

    private static final class FunctionalNode<T> extends Node<T> {
        private final T value;
        private final Function<? super T, ? extends Iterator<? extends T>> neighbors;

        private FunctionalNode(
            T value,
            Function<? super T, ? extends Iterator<? extends T>> neighbors
        ) {
            this.value = value;
            this.neighbors = neighbors;
        }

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

        public T value() {
            return value;
        }

        public Function<? super T, ? extends Iterator<? extends T>> neighbors() {
            return neighbors;
        }
    }

    public static abstract class Node<T> {
        public abstract T self();

        public abstract Iterator<Node<T>> adj();

        public void searchPass(
            Predicate<T> earlyExit,
            Visitor<? super T> visitor,
            List<Node<T>> checkNext
        ) {
            T cur = this.self();
            if (earlyExit.test(cur)) {
                checkNext.clear();
                return;
            }

            this.adj().forEachRemaining(otherNode -> {
                T o = otherNode.self();
                if (!visitor.hasVisited(o)) {
                    visitor.visit(o);
                    checkNext.push(otherNode);
                }
            });
        }

        @SuppressWarnings("ConstantConditions")
        public void bfs(Predicate<T> earlyExit, Visitor<? super T> visitor) {
            DoublyLinkedList<Node<T>> queue = new DoublyLinkedList<>();
            visitor.visit(this.self());
            queue.push(this);

            while (!queue.isEmpty()) {
                queue.popFront().searchPass(earlyExit, visitor, queue);
            }
        }

        public <L extends List<T>> L bfs(
            Predicate<T> filter,
            Visitor<? super T> visitor,
            Supplier<L> constructor
        ) {
            L list = constructor.get();
            this.bfs(
                t -> {
                    if (filter.test(t)) {
                        list.push(t);
                    }
                    return false;
                }, visitor
            );
            return list;
        }

        public void bfs(Consumer<T> each, Visitor<? super T> visitor) {
            this.bfs(
                t -> {
                    each.accept(t);
                    return false;
                }, visitor
            );
        }

        @SuppressWarnings("ConstantConditions")
        public void dfs(Predicate<T> earlyExit, Visitor<? super T> visitor) {
            List<Node<T>> queue = new Vec<>();
            visitor.visit(this.self());
            queue.push(this);

            while (!queue.isEmpty()) {
                queue.pop().searchPass(earlyExit, visitor, queue);
            }
        }

        public <L extends List<T>> L dfs(
            Predicate<T> filter,
            Visitor<? super T> visitor,
            Supplier<L> constructor
        ) {
            L list = constructor.get();
            this.dfs(
                t -> {
                    if (filter.test(t)) {
                        list.push(t);
                    }
                    return false;
                }, visitor
            );
            return list;
        }

        public void dfs(Consumer<T> each, Visitor<? super T> visitor) {
            this.dfs(
                t -> {
                    each.accept(t);
                    return false;
                }, visitor
            );
        }

        public HashMap<? super T, Double> dijkstra(
            Hasher<? super T> hasher,
            BiFunction<T, T, Double> weightFactory
        ) {
            HashMap<? super T, Double> weights = new HashMap<>(hasher);
            PriorityQueue<Pair<Node<T>, Double>> queue = new PriorityQueue<>(
                Comparator.comparingDouble(Pair::right));

            weights.insert(this.self(), 0.0);
            queue.add(Pair.of(this, 0.0));

            while (!queue.isEmpty()) {
                Pair<Node<T>, Double> curr = queue.poll();
                T u = curr.left().self();

                if (curr.right() > weights.get(u)) {
                    continue;
                }

                Iterator<Node<T>> iter = curr.left().adj();
                while (iter.hasNext()) {
                    Node<T> next = iter.next();
                    T v = next.self();

                    double candidate = curr.right() + weightFactory.apply(u, v);

                    Double old = weights.get(v);
                    if (old == null || candidate < old) {
                        weights.insert(v, candidate);
                        queue.add(Pair.of(next, candidate));
                    }
                }
            }

            return weights;
        }
    }
}
