package com.stellarith.math;

import com.stellarith.collections.DoublyLinkedList;
import com.stellarith.collections.Graph;
import com.stellarith.collections.HashMap;
import com.stellarith.collections.Pair;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.types.Node;
import com.stellarith.gaia.sim.types.Place;
import com.stellarith.gaia.sim.types.Road;
import com.stellarith.hash.Hashers;

import java.util.Comparator;
import java.util.Iterator;
import java.util.PriorityQueue;
import java.util.function.Predicate;

public class Dijkstra {
    /*
    public static HashMap<String, DoublyLinkedList<String>> getShortestPaths(Graph.Node<Node> start, Registrar reg, Predicate<Node> condition) {
        HashMap<String, Double> distances = new HashMap<>(Hashers.STRING);
        HashMap<String, String> previousNodeOf = new HashMap<>(Hashers.STRING);
        PriorityQueue<Entry> queue = new PriorityQueue<>(Comparator.comparingDouble(Entry::distance));

        distances.insert(start.self().getId(), 0.0);
        queue.add(new Entry(start, 0.0));

        while (!queue.isEmpty()) {
            Entry curr = queue.poll();
            Node u = curr.node().self();

            if (curr.distance() > distances.get(u.getId())) continue;

            Iterator<Graph.Node<Node>> iter = curr.node().adj();
            while (iter.hasNext()) {
                Graph.Node<Node> next = iter.next();
                Node v = next.self();

                if (!condition.test(v)) continue;

                Road road = reg.getRoadBetweenNodes(u, v);
                double candidate = curr.distance() + road.getLength();

                if (!distances.containsKey(v.getId()) || candidate < distances.get(v.getId())) {
                    distances.insert(v.getId(), candidate);
                    previousNodeOf.insert(v.getId(), u.getId());
                    queue.add(new Entry(next, candidate));
                }
            }
        }

        HashMap<String, DoublyLinkedList<String>> paths = new HashMap<>(Hashers.STRING);
        Iterator<Pair<String, Double>> iter = distances.iterator();
        while (iter.hasNext()) {
            Pair<String, Double> next = iter.next();
            String target = next.left();
            paths.insert(target, reconstructPath(previousNodeOf, target));
        }
        return paths;
    }
     */

    public static HashMap<Node, Double> getShortestDistances(
        Graph.Node<Node> start,
        Registrar reg
    ) {
        HashMap<Node, Double> distances = new HashMap<>(Place.HASHER);
        PriorityQueue<Entry> queue = new PriorityQueue<>(Comparator.comparingDouble(
            Entry::distance));

        distances.insert(start.self(), 0.0);
        queue.add(new Entry(start, 0.0));

        while (!queue.isEmpty()) {
            Entry curr = queue.poll();
            Node u = curr.node().self();

            if (curr.distance() > distances.get(u)) {
                continue;
            }

            Iterator<Graph.Node<Node>> iter = curr.node().adj();
            while (iter.hasNext()) {
                Graph.Node<Node> next = iter.next();
                Node v = next.self();

                Road road = reg.getRoadBetweenNodes(u, v);
                double candidate = curr.distance() + road.getLength();

                if (!distances.containsKey(v) || candidate < distances.get(v)) {
                    distances.insert(v, candidate);
                    queue.add(new Entry(next, candidate));
                }
            }
        }

        return distances;
    }

    private static DoublyLinkedList<String> reconstructPath(
        HashMap<String, String> previousNodeOf,
        String target
    ) {
        DoublyLinkedList<String> path = new DoublyLinkedList<>();
        for (String node = target;
             node != null;
             node = previousNodeOf.get(node)
        ) {
            path.pushFront(node);
        }
        return path;
    }

    private record Entry(
        Graph.Node<Node> node,
        double distance
    )
    {}
}
