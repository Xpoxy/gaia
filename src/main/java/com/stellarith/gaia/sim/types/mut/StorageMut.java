package com.stellarith.gaia.sim.types.mut;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Vec;
import com.stellarith.collections.Visitor;
import com.stellarith.gaia.sim.types.Path;
import com.stellarith.gaia.sim.types.Road;
import com.stellarith.gaia.sim.types.Storage;
import com.stellarith.gaia.sim.types.Visuality;
import com.stellarith.range.Deferred;
import com.stellarith.range.NonNegative;
import com.stellarith.util.Opt;
import org.jetbrains.annotations.Nullable;

public class StorageMut extends AssociationMut<Storage> {
    private final Deferred<Network> distributionNetwork;

    public StorageMut(int generation, Storage template) {
        super(generation, template);
        this.distributionNetwork = Deferred.of(null);
    }

    @Override
    public void reset() {
        this.distributionNetwork.revert();
    }

    public void updateIsolatedDistricts(Visitor<? super NodeMut> visitor) {
        this.getNode().walkBfs(
            node -> {
                if (node.getAssociated() instanceof DistrictMut district) {
                    district.touchIsolated(false);
                }
                return false;
            }, visitor
        );
    }

    public void updateIsolatedDistricts() {
        this.updateIsolatedDistricts(NodeMut.visitor());
    }

    /// Prim's algo: BUG IN THE DOC HERE, the doc counts link length instead of
    /// unique roads
    private double buildDistributionNetwork() {
        double linkTotal = 0;
        List<StorageMut> storages = new Vec<>();
        var nodes = new Vec<NodeMut>();
        for (Pair<NodeMut, Path.LinkedBuilder> pair : this
            .getNode()
            .getShortestDistances()) {
            NodeMut node = pair.left();
            var assoc = node.getAssociated();
            if (assoc instanceof StorageMut storage) {
                storages.push(storage);
                nodes.push(node);
            } else if (assoc instanceof EvacuationZoneMut zone &&
                       zone.hasPopulation()) {
                nodes.push(node);
            }
        }

        int n = nodes.length();
        var index = new HashMap<NodeMut, Integer>(NodeMut.HASHER);
        for (int i = 0;
             i < n;
             i++
        ) {
            index.insert(nodes.get(NonNegative.of(i)), i);
        }

        boolean[] connected = new boolean[n];
        Path.LinkedBuilder[] best = new Path.LinkedBuilder[n];
        int[] parent = new int[n];
        List<Path.Edge> edges = new Vec<>();
        HashMap<Road, Boolean> used = new HashMap<>(Road.HASHER);
        var network = new Path.LinkedBuilder(null);

        int current = 0;
        for (int added = 1;
             added < n;
             added++
        ) {
            connected[current] = true;

            for (Pair<NodeMut, Path.LinkedBuilder> pair : nodes
                .get(NonNegative.of(current))
                .getShortestDistances()) {
                Integer i = index.get(pair.left());
                if (i != null &&
                    !connected[i] &&
                    (best[i] == null ||
                     pair.right().getDistance() < best[i].getDistance())) {
                    best[i] = pair.right();
                    parent[i] = current;
                }
            }

            int next = -1;
            for (int i = 0;
                 i < n;
                 i++
            ) {
                if (!connected[i] &&
                    best[i] != null &&
                    (next == -1 ||
                     best[i].getDistance() < best[next].getDistance())) {
                    next = i;
                }
            }
            if (next == -1) {
                break;
            }
            Path path = best[next].build();
            edges.push(new Path.Edge(
                nodes.get(NonNegative.of(parent[next])).asImmutable(),
                nodes.get(NonNegative.of(next)).asImmutable(),
                path
            ));
            linkTotal += best[next].getDistance();

            var roads = best[next].build().roads();
            while (roads != null && roads.hasNext()) {
                Road road = roads.next();
                if (used.get(road) == null) {
                    used.insert(road, true);
                    network = network.pushed(road);
                }
            }
            current = next;
        }

        Path whole = network.build();
        for (StorageMut storage : storages) {
            storage.setDistributionNetwork(new Network(edges, whole));
        }
        return linkTotal;
    }

    public double touchDistributionNetwork() {
        // DO NOT UNCOMMENT THIS I DONT FUCKING KNOW WHY THIS IS A BUG BUT
        // IT INTRODUCES THE WEIRDEST FUCKING BUG EVER FUCK THIS SHIT
        //        if (this.distributionNetwork.isCalculated()) {
        //            return;
        //        }
        return this.buildDistributionNetwork();
    }

    @Nullable
    public Network getDistributionNetwork() {
        return this.distributionNetwork.asOptional().orElse(null);
    }

    private void setDistributionNetwork(Network path) {
        this.distributionNetwork.setValue(path);
    }

    @Nullable
    public Path getDistributionPath() {
        return Opt.mapOr(
            this.distributionNetwork.asOptional().orElse(null),
            Network::whole,
            null
        );
    }

    @Override
    public byte updateVisualsOnHover() {
        return Visuality.ROADS;
    }

    @Override
    public byte updateVisualsOnSelect() {
        return Visuality.ROADS;
    }

    public record Network(
        List<Path.Edge> edges,
        Path whole
    ) {}
}
