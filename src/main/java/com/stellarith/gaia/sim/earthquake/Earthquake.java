package com.stellarith.gaia.sim.earthquake;

import com.stellarith.collections.Graph;
import com.stellarith.collections.HashMap;
import com.stellarith.collections.PriorityQueue;
import com.stellarith.collections.Vec;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.types.Association;
import com.stellarith.gaia.sim.types.District;
import com.stellarith.gaia.sim.types.Node;
import com.stellarith.gaia.sim.types.Place;
import com.stellarith.gaia.sim.types.Road;
import com.stellarith.math.Vector2;
import com.stellarith.range.NonNegative;
import java.util.Comparator;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @param position point in space
 */

public record Earthquake(
    Vector2 position,
    double magnitude
)
{
    public void diagnose(Registrar reg) {
        HashMap<Node, Integer> seen = new HashMap<>(Place.HASHER);
        int[] time = {0};
        int[] count = new int[3];   // road ends, destroyed ends, one-way ends
        int nodeCount = 0;
        int components = 0;

        var nodes = reg.getNodes();
        while (nodes.hasNext()) {
            Node u = nodes.next().value();
            nodeCount++;

            if (seen.get(u) == null) {
                components++;
                dfs(
                    u,
                    null,
                    seen,
                    time
                );   // prints and marks again, which is harmless here
            }

            u.getConnectedRoads().forEachRemaining(r -> {
                count[0]++;
                if (r.isDestroyed()) {
                    count[1]++;
                }

                boolean[] found = {false};
                r.getOtherEnd(u).getConnectedRoads().forEachRemaining(back -> {
                    if (back == r) {
                        found[0] = true;
                    }
                });
                if (!found[0]) {
                    count[2]++;
                }
            });
        }

        System.out.println("nodes=" +
                           nodeCount +
                           " visited=" +
                           time[0] +
                           " components=" +
                           components);
        System.out.println("roadEnds=" +
                           count[0] +
                           " destroyedEnds=" +
                           count[1] +
                           " oneWayEnds=" +
                           count[2]);
    }

    public void markCriticalRoads(Registrar reg) {
        HashMap<Node, Integer> disc = new HashMap<>(Place.HASHER);
        int[] time = {0};
        var nodes = reg.getNodes();

        while (nodes.hasNext()) {
            Node start = nodes.next().value();
            if (disc.get(start) == null) {
                dfs(start, null, disc, time);
            }
        }
    }

    // Returns the earliest discovery index reachable from u's subtree
    @SuppressWarnings("DataFlowIssue")
    private int dfs(Node u, Road up, HashMap<Node, Integer> disc, int[] time) {
        int index = time[0]++;
        disc.insert(u, index);
        int[] low = {index};

        u.getConnectedRoads().forEachRemaining(r -> {
            if (r.isDestroyed() || r == up) {
                return;
            }
            Node v = r.getOtherEnd(u);
            Integer seenAt = disc.get(v);

            if (seenAt == null) {
                int childLow = dfs(v, r, disc, time);
                if (childLow > index) {
                    r.markCritical();
                    System.out.println("found critical road");
                }
                low[0] = Math.min(low[0], childLow);
            } else {
                low[0] = Math.min(low[0], seenAt);
            }
        });

        return low[0];
    }

    public int getBlockedRoadCount(Registrar reg) {
        AtomicInteger count = new AtomicInteger(0);
        reg.getRoads().forEachRemaining(pair -> {
            Road road = pair.value();
            if (road.isDestroyed()) {
                count.getAndIncrement();
            }
        });
        return count.get();
    }

    public int getTotalEvacuatedPopulation(Registrar reg) {
        AtomicInteger totalPop = new AtomicInteger(0);
        reg
            .getEvacuationZones()
            .forEachRemaining(pair -> totalPop.addAndGet(pair
                .value()
                .getPopulation()));
        return totalPop.get();
    }

    public int getTotalUnevacuatedPopulation(Registrar reg) {
        AtomicInteger totalPop = new AtomicInteger(0);
        reg
            .getDistricts()
            .forEachRemaining(pair -> totalPop.addAndGet(pair
                .value()
                .getPopulation()));
        return totalPop.get() - getTotalEvacuatedPopulation(reg);
    }

    public int getIsolatedDistrictCount(Registrar reg) {
        AtomicInteger count = new AtomicInteger(0);
        reg.getDistricts().forEachRemaining(pair -> {
            District district = pair.value();
            if (district.isIsolated()) {
                count.getAndIncrement();
            }
        });
        return count.get();
    }

    public EarthquakeSummary summarize(Registrar reg) {
        return new EarthquakeSummary(
            getBlockedRoadCount(reg),
            getTotalEvacuatedPopulation(reg),
            getTotalUnevacuatedPopulation(reg),
            0.0,
            getIsolatedDistrictCount(reg),
            0,
            0.0,
            0
        );
    }

    private record Step(
        Node node,
        Road via,
        int from
    ) {}

    public record EarthquakeSummary(
        int blockedRoadCount,
        int totalEvacuatedPopulation,
        int totalUnevacuatedPopulation,
        double totalAssignedPathDistance,
        int isolatedDistrictCount,
        int criticalRoadCount,
        double totalDistributionPathDistance,
        int distributionPathCount
    ) {}
}
