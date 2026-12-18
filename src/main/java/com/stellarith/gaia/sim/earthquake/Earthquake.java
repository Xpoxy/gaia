package com.stellarith.gaia.sim.earthquake;

import com.stellarith.gaia.gui.Application;
import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.types.District;
import com.stellarith.gaia.sim.types.Road;
import com.stellarith.math.Vector2;
import com.stellarith.range.NonNegative;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * @param position point in space
 */
public record Earthquake(
    Vector2 position,
    double magnitude
)
{
    public static int getBlockedRoadCount(Registrar reg) {
        AtomicInteger count = new AtomicInteger(0);
        reg.getRoads().forEachRemaining(pair -> {
            Road road = pair.value();
            if (road.isDestroyed()) {
                count.getAndIncrement();
            }
        });
        return count.get();
    }

    public static int getTotalEvacuatedPopulation(Registrar reg) {
        AtomicInteger totalPop = new AtomicInteger(0);
        reg
            .getEvacuationZones()
            .forEachRemaining(pair -> totalPop.addAndGet(pair
                .value()
                .getPopulation()));
        return totalPop.get();
    }

    public static int getTotalUnevacuatedPopulation(Registrar reg) {
        AtomicInteger totalPop = new AtomicInteger(0);
        reg
            .getDistricts()
            .forEachRemaining(pair -> totalPop.addAndGet(pair
                .value()
                .getPopulation()));
        return totalPop.get() - getTotalEvacuatedPopulation(reg);
    }

    public static int getIsolatedDistrictCount(Registrar reg) {
        AtomicInteger count = new AtomicInteger(0);
        reg.getDistricts().forEachRemaining(pair -> {
            District district = pair.value();
            if (district.isIsolated()) {
                count.getAndIncrement();
            }
        });
        return count.get();
    }

    public static Summary summarize(Registrar reg) {
        return new Summary(
            getBlockedRoadCount(reg),
            getTotalEvacuatedPopulation(reg),
            getTotalUnevacuatedPopulation(reg),
            getTotalIsolatedPopulation(reg),
            getIsolatedDistrictCount(reg),
            // TODO
            0,
            0.0,
            0.0,
            0
        );
    }

    public static void promptAndStrike(Simulation sim, int min, int max) {
        var win = Application.getSimWindow();
        win.askForRangedInteger(min, max).ifPresent(id -> win.askForBoolean(
            Application.getTranslator().translate("earthquake.ask_reset_first"),
            false
        ).ifPresent(resetFirst -> {
            if (resetFirst) {
                sim.reset();
            }

            sim.strike(sim.getLeyLineQuake(id));
            sim.blockOnJobs();
            win.getSimView().updateVisuals();
        }));
    }

    public static int getTotalIsolatedPopulation(Registrar registrar) {
        AtomicInteger i = new AtomicInteger();
        registrar.getDistricts().forEachRemaining(p -> {
            var dist = p.value();
            if (dist.isIsolated()) {
                i.addAndGet(dist.getPopulation());
            }
        });
        return i.get();
    }

    public record Summary(
        int blockedRoadCount,
        int totalEvacuatedPopulation,
        int totalUnevacuatedPopulation,
        int totalIsolatedPopulation,
        int isolatedDistrictCount,
        int criticalRoadCount,
        double totalAssignedPathDistance,
        double totalDistributionPathDistance,
        int distributionPathCount
    ) {}
}
