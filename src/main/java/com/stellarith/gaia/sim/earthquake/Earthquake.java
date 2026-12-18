package com.stellarith.gaia.sim.earthquake;

import com.stellarith.collections.Vec;
import com.stellarith.gaia.gui.Application;
import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.types.District;
import com.stellarith.gaia.sim.types.Path;
import com.stellarith.gaia.sim.types.Place;
import com.stellarith.gaia.sim.types.Road;
import com.stellarith.hash.Hasher;
import com.stellarith.hash.Hashers;
import com.stellarith.i18n.Translator;
import com.stellarith.math.Vector2;
import com.stellarith.range.NonNegative;
import com.stellarith.util.Opt;
import java.lang.ref.Reference;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * @param position point in space
 */
public record Earthquake(
    Vector2 position,
    double magnitude
)
{
    public static final Hasher<Earthquake> HASHER = new Hasher<>() {
        @Override
        public int hash(Earthquake value) {
            return Hashers.STRING.hash(value.position.toString() +
                                       value.magnitude);
        }

        @Override
        public boolean similar(Earthquake lhs, Earthquake rhs) {
            return lhs.magnitude == rhs.magnitude &&
                   lhs.position.equals(rhs.position);
        }
    };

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

    public static int getCriticalRoadCount(Registrar reg) {
        AtomicInteger count = new AtomicInteger(0);
        reg.getRoads().forEachRemaining(pair -> {
            Road road = pair.value();
            if (road.isCritical()) {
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
            getCriticalRoadCount(reg),
            getTotalAssignedPathDistance(reg),
            0.0,
            0
        );
    }

    private static double getTotalAssignedPathDistance(Registrar reg) {
        AtomicReference<Double> i = new AtomicReference<>(0.0);
        reg.getDistricts().forEachRemaining(p -> {
            var evac = p.value().getEvacuationPath();
            if (evac == null) {
                return;
            }
            double newValue = i.get() + evac.getDistance();
            i.set(newValue);
        });
        return i.get();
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
            Vec<Summary> sums = new Vec<>();
            sim.getStruckQuakes().forEachRemaining(q -> sums.push(q.value()));
            win.getSimView().updateSummary(sums);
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
    )
    {
        public String toPretty() {
            Translator t = Application.getTranslator();
            return String.join(
                "\n",
                t.translate("earthquake.blocked_road_count") +
                ": " +
                blockedRoadCount,
                t.translate("earthquake.total_evacuated_population") +
                ": " +
                totalEvacuatedPopulation,
                t.translate("earthquake.total_unevacuated_population") +
                ": " +
                totalUnevacuatedPopulation,
                t.translate("earthquake.total_isolated_population") +
                ": " +
                totalIsolatedPopulation,
                t.translate("earthquake.isolated_district_count") +
                ": " +
                isolatedDistrictCount,
                t.translate("earthquake.critical_road_count") +
                ": " +
                criticalRoadCount,
                t.translate("earthquake.total_assigned_path_distance") +
                ": " +
                totalAssignedPathDistance,
                t.translate("earthquake.total_distribution_path_distance") +
                ": " +
                totalDistributionPathDistance,
                t.translate("earthquake.distribution_path_count") +
                ": " +
                distributionPathCount
            );
        }
    }
}
