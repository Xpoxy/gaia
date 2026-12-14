package com.stellarith.gaia.sim.types;

import com.stellarith.collections.Graph;
import com.stellarith.collections.List;
import com.stellarith.collections.Vec;
import com.stellarith.collections.Visitor;
import com.stellarith.gaia.sim.registry.RegistrarAlreadyLockedException;
import com.stellarith.gaia.sim.registry.RegistrarNotLockedException;
import com.stellarith.math.Vector2;
import com.stellarith.range.NonNegative;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Predicate;
import java.util.function.Supplier;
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

    public static Visitor<Node> visitor() {
        Visitor<Place> v = Place.baseVisitor();
        return new Visitor<>() {
            @Override
            public void visit(Node o) {
                v.visit(o);
            }

            @Override
            public boolean hasVisited(Node o) {
                return v.hasVisited(o);
            }
        };
    }

    public void associate(Association place) {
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
        this.connectedRoads = (List<Road>) this.initialConnectedRoads.clone();
    }

    public int buildRoad(Road road) {
        if (this.initialConnectedRoads != null) {
            throw new RuntimeException(new RegistrarAlreadyLockedException());
        }
        return this.connectRoad(road);
    }

    public void finalizeBuildingRoads() {
        if (this.initialConnectedRoads != null) {
            throw new RuntimeException(new RegistrarAlreadyLockedException());
        }
        this.initialConnectedRoads = (List<Road>) this.connectedRoads.clone();
    }

    public int connectRoad(Road road) {
        this.connectedRoads.push(road);
        return this.connectedRoads.length() - 1;
    }

    public void disconnectRoad(NonNegative<Integer> index) {
        this.connectedRoads.remove(index);
    }

    public boolean isConnectedTo(Road road) {
        for (Road connectedRoad : this.connectedRoads) {
            if (connectedRoad.equals(road)) {
                return true;
            }
        }
        return false;
    }

    @Deprecated
    public boolean disconnectRoad(Road road) {
        int i = 0;
        for (Road connectedRoad : this.connectedRoads) {
            if (connectedRoad.equals(road)) {
                this.disconnectRoad(NonNegative.of(i));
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

    public void walkBfs(Predicate<Node> earlyExit) {
        Graph.of(this, Node::getConnectedNodes).bfs(earlyExit, visitor());
    }

    public void walkDfs(Predicate<Node> earlyExit) {
        Graph.of(this, Node::getConnectedNodes).dfs(earlyExit, visitor());
    }
}