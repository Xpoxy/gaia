package com.stellarith.gaia.sim.types.mut;

import com.stellarith.collections.Graph;
import com.stellarith.collections.HashMap;
import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.PriorityQueue;
import com.stellarith.collections.Visitor;
import com.stellarith.gaia.sim.types.Node;
import com.stellarith.gaia.sim.types.Path;
import com.stellarith.gaia.sim.types.Road;
import com.stellarith.range.NonNegative;
import java.util.Comparator;
import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.function.Predicate;
import org.jetbrains.annotations.Nullable;

public class NodeMut extends PlaceMut<Node> {
    private List<RoadMut> connectedRoads;

    public NodeMut(int generation, Node template) {
        super(generation, template);
        this.connectedRoads = template.cloneConnectedRoadsMut(this.getGeneration());
    }

    @Override
    public void reset() {
        this.connectedRoads = this
            .asImmutable()
            .cloneConnectedRoadsMut(this.getGeneration());
    }

    public Iterator<RoadMut> getConnectedRoads() {
        return this.connectedRoads.iterator();
    }

    public boolean disconnectRoad(RoadMut road) {
        int i = 0;
        for (RoadMut connectedRoad : this.connectedRoads) {
            if (connectedRoad.equals(road)) {
                this.connectedRoads.remove(NonNegative.of(i));
                return true;
            }
            i++;
        }
        return false;
    }

    public Iterator<NodeMut> getConnectedNodes() {
        var roads = this.getConnectedRoads();
        return new Iterator<>() {
            private RoadMut current;
            private boolean endNext;
            private NodeMut next;

            private void advance() {
                while (this.next == null) {
                    if (this.current == null) {
                        if (!roads.hasNext()) {
                            return;
                        }
                        this.current = roads.next();
                        this.endNext = false;
                    }

                    NodeMut candidate;
                    if (!this.endNext) {
                        candidate = (NodeMut) this.current
                            .asImmutable()
                            .getStart()
                            .asMut(NodeMut.this.getGeneration());
                        this.endNext = true;
                    } else {
                        candidate = (NodeMut) this.current
                            .asImmutable()
                            .getEnd()
                            .asMut(NodeMut.this.getGeneration());
                        this.current = null;
                    }

                    if (!candidate.equals(NodeMut.this)) {
                        this.next = candidate;
                    }
                }
            }

            @Override
            public boolean hasNext() {
                this.advance();
                return this.next != null;
            }

            @Override
            public NodeMut next() {
                this.advance();
                if (this.next == null) {
                    throw new NoSuchElementException();
                }
                NodeMut result = this.next;
                this.next = null;
                return result;
            }
        };
    }

    @Nullable
    public AssociationMut<?> getAssociated() {
        return this.asImmutable().getAssociationMut(this.getGeneration());
    }

    public void walkBfs(
        Predicate<NodeMut> earlyExit,
        Visitor<? super NodeMut> visitor
    ) {
        Graph.of(this, NodeMut::getConnectedNodes).bfs(earlyExit, visitor);
    }

    public void walkBfs(Predicate<NodeMut> earlyExit) {
        this.walkBfs(earlyExit, visitor());
    }

    public void walkDfs(
        Predicate<NodeMut> earlyExit,
        Visitor<? super NodeMut> visitor
    ) {
        Graph.of(this, NodeMut::getConnectedNodes).dfs(earlyExit, visitor);
    }

    public void walkDfs(Predicate<NodeMut> earlyExit) {
        this.walkDfs(earlyExit, visitor());
    }

    /// dijkstra
    public HashMap<NodeMut, Path.LinkedBuilder> getShortestDistances() {
        HashMap<NodeMut, Path.LinkedBuilder> builders = new HashMap<>(PlaceMut.HASHER);
        PriorityQueue<Pair<NodeMut, Path.LinkedBuilder>> queue = new PriorityQueue<>(
            Comparator.comparingDouble(p -> p.right().getDistance()));

        Path.LinkedBuilder srcBuilder = new Path.LinkedBuilder(null);
        builders.insert(this, srcBuilder);
        queue.push(Pair.of(this, srcBuilder));

        while (!queue.isEmpty()) {
            Pair<NodeMut, Path.LinkedBuilder> curr = queue.poll();
            NodeMut u = curr.left();

            Path.LinkedBuilder currBuilder = curr.right();
            double currDist = currBuilder.getDistance();
            Path.LinkedBuilder oldBuild = builders.get(u);
            assert oldBuild != null; // can't be null
            double oldDist = oldBuild.getDistance();
            if (currDist > oldDist) {
                continue;
            }

            u.getConnectedRoads().forEachRemaining(r -> {
                Road rImmutable = r.asImmutable();
                Node vImmutable = rImmutable.getOtherEnd(u.asImmutable());
                assert vImmutable != null; // can't be null
                NodeMut v = (NodeMut) vImmutable.asMut(this.getGeneration());

                double candidate = currDist + rImmutable.getLength();
                Path.LinkedBuilder old = builders.get(v);

                if (old == null || candidate < old.getDistance()) {
                    var builder = currBuilder.pushed(rImmutable);
                    builders.insert(v, builder);
                    queue.push(Pair.of(v, builder));
                }
            });
        }

        return builders;
    }

    /// Returns the earliest discovery index reachable from u's subtree. DFS
    /// with edge checks.
    @SuppressWarnings("DataFlowIssue")
    public int tarjan(RoadMut up, HashMap<NodeMut, Integer> disc, int[] time) {
        int index = time[0]++;
        disc.insert(this, index);
        int[] low = {index};

        this.getConnectedRoads().forEachRemaining(r -> {
            if (r.isDestroyed() || r == up) {
                return;
            }
            NodeMut v = (NodeMut) r
                .asImmutable()
                .getOtherEnd(this.asImmutable())
                .asMut(this.getGeneration());
            Integer seenAt = disc.get(v);

            if (seenAt == null) {
                // TODO: make iterative?
                int childLow = v.tarjan(r, disc, time);
                r.touchCritical(childLow > index);
                low[0] = Math.min(low[0], childLow);
            } else {
                if (seenAt <= index) {
                    r.touchCritical(false);
                }
                low[0] = Math.min(low[0], seenAt);
            }
        });

        return low[0];
    }

    /// Touches all roads in the network to determine if they are critical or
    /// not.
    ///
    /// This should touch all roads.
    public void walkCriticalRoads(HashMap<NodeMut, Integer> disc, int[] time) {
        if (disc.get(this) == null) {
            this.tarjan(null, disc, time);
        }
    }
}
