package com.stellarith.gaia.sim.types;

import com.stellarith.collections.Graph;
import com.stellarith.collections.HashMap;
import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Vec;
import com.stellarith.collections.Visitor;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.registry.RegistrarAlreadyLockedException;
import com.stellarith.gaia.sim.registry.RegistrarNotLockedException;
import com.stellarith.math.Vector2;
import com.stellarith.range.NonNegative;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import com.stellarith.collections.PriorityQueue;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Node extends Place {
    private final Vector2 position;
    private List<Road> connectedRoads;
    private List<Road> initialConnectedRoads;
    @Nullable
    private Association associated;

    public Node(
        String id,
        Vector2 position,
        Supplier<List<Road>> connectedRoadsConstructor
    ) {
        super(id);
        this.position = position;
        this.connectedRoads = connectedRoadsConstructor.get();
        this.initialConnectedRoads = null;
        this.associated = null;
    }

    public Node(String id, Vector2 position) {
        this(id, position, Vec::new);
    }

    public Node(String id, double latitude, double longitude) {
        this(id, new Vector2(latitude, longitude));
    }

    public void associate(Association place) {
        if (this.associated != null) {
            throw new RuntimeException(new Association.OccupiedException());
        }
        this.associated = place;
    }

    @Nullable
    public Association getAssociated() {
        return this.associated;
    }

    @Override
    public Vector2 getPosition() {
        return this.position;
    }

    @Override
    public void reset() {
        this.connectedRoads = this.initialConnectedRoads.clone();
    }

    public void buildRoad(Road road) {
        if (this.initialConnectedRoads != null) {
            throw new RuntimeException(new RegistrarAlreadyLockedException());
        }
        this.connectRoad(road);
    }

    public void finalizeBuildingRoads() {
        if (this.initialConnectedRoads != null) {
            throw new RuntimeException(new RegistrarAlreadyLockedException());
        }
        this.initialConnectedRoads = (List<Road>) this.connectedRoads.clone();
    }

    public void connectRoad(Road road) {
        this.connectedRoads.push(road);
        this.connectedRoads.length();
    }

    public boolean isConnectedTo(Road road) {
        for (Road connectedRoad : this.connectedRoads) {
            if (connectedRoad.equals(road)) {
                return true;
            }
        }
        return false;
    }

    public boolean disconnectRoad(Road road) {
        int i = 0;
        for (Road connectedRoad : this.connectedRoads) {
            if (connectedRoad.equals(road)) {
                this.connectedRoads.remove(NonNegative.of(i));
                return true;
            }
            i++;
        }
        return false;
    }

    public Iterator<Road> getConnectedRoads() {
        if (this.initialConnectedRoads == null) {
            throw new RuntimeException(new RegistrarNotLockedException());
        }
        return this.connectedRoads.iterator();
    }

    public int getConnectedRoadCount() {
        return this.connectedRoads.length();
    }

    public Iterator<Node> getConnectedNodes() {
        var roads = this.getConnectedRoads();
        return new Iterator<>() {
            private Road current;
            private boolean endNext;
            private Node next;

            private void advance() {
                while (next == null) {
                    if (current == null) {
                        if (!roads.hasNext()) {
                            return;
                        }
                        current = roads.next();
                        endNext = false;
                    }

                    Node candidate;
                    if (!endNext) {
                        candidate = current.getStart();
                        endNext = true;
                    } else {
                        candidate = current.getEnd();
                        current = null;
                    }

                    if (!candidate.equals(Node.this)) {
                        next = candidate;
                    }
                }
            }

            @Override
            public boolean hasNext() {
                advance();
                return next != null;
            }

            @Override
            public Node next() {
                advance();
                if (next == null) {
                    throw new NoSuchElementException();
                }
                Node result = next;
                next = null;
                return result;
            }
        };
    }

    public void walkBfs(
        Predicate<Node> earlyExit,
        Visitor<? super Node> visitor
    ) {
        Graph.of(this, Node::getConnectedNodes).bfs(earlyExit, visitor);
    }

    public void walkBfs(Predicate<Node> earlyExit) {
        this.walkBfs(earlyExit, visitor());
    }

    public void walkDfs(
        Predicate<Node> earlyExit,
        Visitor<? super Node> visitor
    ) {
        Graph.of(this, Node::getConnectedNodes).dfs(earlyExit, visitor);
    }

    public void walkDfs(Predicate<Node> earlyExit) {
        this.walkDfs(earlyExit, visitor());
    }

    /// dijkstra
    public HashMap<Node, Path.LinkedBuilder> getShortestDistances() {
        HashMap<Node, Path.LinkedBuilder> builders = new HashMap<>(Place.HASHER);
        PriorityQueue<Pair<Node, Path.LinkedBuilder>> queue = new PriorityQueue<>(
            Comparator.comparingDouble(p -> p.right().getDistance()));

        Path.LinkedBuilder srcBuilder = new Path.LinkedBuilder(null);
        builders.insert(this, srcBuilder);
        queue.push(Pair.of(this, srcBuilder));

        while (!queue.isEmpty()) {
            Pair<Node, Path.LinkedBuilder> curr = queue.poll();
            Node u = curr.left();

            Path.LinkedBuilder currBuilder = curr.right();
            double currDist = currBuilder.getDistance();
            Path.LinkedBuilder oldBuild = builders.get(u);
            assert oldBuild != null; // can't be null
            double oldDist = oldBuild.getDistance();
            if (currDist > oldDist) {
                continue;
            }

            u.getConnectedRoads().forEachRemaining(r -> {
                Node v = r.getOtherEnd(u);
                assert v != null; // can't be null

                double candidate = currDist + r.getLength();
                Path.LinkedBuilder old = builders.get(v);

                if (old == null || candidate < old.getDistance()) {
                    var builder = currBuilder.push(r);
                    builders.insert(v, builder);
                    queue.push(Pair.of(v, builder));
                }
            });
        }

        return builders;
    }

    /// Returns the earliest discovery index reachable from u's subtree
    @SuppressWarnings("DataFlowIssue")
    public int tarjan(Road up, HashMap<Node, Integer> disc, int[] time) {
        int index = time[0]++;
        disc.insert(this, index);
        int[] low = {index};

        this.getConnectedRoads().forEachRemaining(r -> {
            if (r.isDestroyed() || r == up) {
                return;
            }
            Node v = r.getOtherEnd(this);
            Integer seenAt = disc.get(v);

            if (seenAt == null) {
                // TODO: make iterative
                int childLow = v.tarjan(r, disc, time);
                if (childLow > index) {
                    r.markCritical();
                }
                low[0] = Math.min(low[0], childLow);
            } else {
                low[0] = Math.min(low[0], seenAt);
            }
        });

        return low[0];
    }

    public void markCriticalRoads(HashMap<Node, Integer> disc, int[] time) {
        if (disc.get(this) == null) {
            this.tarjan(null, disc, time);
        }
    }

    @NotNull
    @Override
    public List<Pair<String, Supplier<Object>>> getInfoFields() {
        var map = super.getInfoFields();
        map.push(Pair.of("node.position", this::getPosition));
        map.push(Pair.of("node.connection_count", this::getConnectedRoadCount));
        return map;
    }
}