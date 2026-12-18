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
