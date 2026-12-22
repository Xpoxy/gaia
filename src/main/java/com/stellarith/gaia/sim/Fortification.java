package com.stellarith.gaia.sim;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Vec;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.types.Road;
import com.stellarith.gaia.sim.types.mut.RoadMut;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Fortification {
    private Fortification() {
    }

    public static int progressCount(
        int fortificationCount,
        HashMap<Road, List<Earthquake.Summary>> closedRoads
    ) {
        return fortificationCount * closedRoads.length();
    }

    public static List<Road> runFortifications(
        Simulation simulation,
        int fortificationCount,
        int threadCount,
        HashMap<Road, List<Earthquake.Summary>> closedRoads,
        Runnable onProgress,
        Runnable onFinish
    ) {
        List<Road> selected = new Vec<>();

        HashMap<Earthquake, Integer> current = new HashMap<>(Earthquake.HASHER);
        HashMap<Earthquake, HashMap<Road, Integer>> afterCache = new HashMap<>(
            Earthquake.HASHER);

        for (var closedRoad : closedRoads) {
            for (var p : closedRoad.value()) {
                current.insert(p.getEarthquake(), p.totalIsolatedPopulation());
            }
        }

        ExecutorService executor = Executors.newFixedThreadPool(Math.max(
            1,
            threadCount
        ));
        try {
            for (int round = 0;
                 round < fortificationCount;
                 round++
            ) {
                List<CompletableFuture<Candidate>> futures = new Vec<>();

                for (var closedRoad : closedRoads) {
                    Road r = closedRoad.key();
                    if (selected.contains(r)) {
                        continue;
                    }
                    var summaries = closedRoad.value();
                    futures.push(CompletableFuture.supplyAsync(
                        () -> evaluate(
                            simulation,
                            r,
                            summaries,
                            selected,
                            current,
                            afterCache
                        ), executor
                    ));
                    onProgress.run();
                }

                Road best = null;
                int bestEarn = 0;

                List<Candidate> results = new Vec<>();
                for (var future : futures) {
                    results.push(future.join());
                }

                for (var result : results) {
                    Road r = result.road();
                    for (var s : result.fresh()) {
                        var cache = afterCache.get(s.earthquake());
                        if (cache == null) {
                            cache = new HashMap<>(Road.HASHER);
                            afterCache.insert(s.earthquake(), cache);
                        }
                        cache.insert(r, s.after());
                    }

                    int earn = result.earn();
                    if (earn > 0 &&
                        (earn > bestEarn ||
                         (earn == bestEarn &&
                          r.getId().compareTo(best.getId()) < 0))) {
                        best = r;
                        bestEarn = earn;
                    }
                }

                if (best == null) {
                    break;
                }

                selected.push(best);

                for (var closedRoad : closedRoads) {
                    if (closedRoad.key() != best) {
                        continue;
                    }
                    for (var summary : closedRoad.value()) {
                        Earthquake e = summary.getEarthquake();
                        var cache = afterCache.get(e);
                        Integer after = cache == null ? null : cache.get(best);
                        if (after != null) {
                            current.insert(e, after);
                        }
                        afterCache.remove(e);
                    }
                    break;
                }
            }
        } finally {
            executor.shutdown();
        }

        System.out.println("fin");
        onFinish.run();
        return selected;
    }

    private static Candidate evaluate(
        Simulation simulation,
        Road r,
        List<Earthquake.Summary> summaries,
        List<Road> selected,
        HashMap<Earthquake, Integer> current,
        HashMap<Earthquake, HashMap<Road, Integer>> afterCache
    ) {
        List<Simulated> fresh = new Vec<>();
        int earn = 0;

        for (var summary : summaries) {
            Earthquake e = summary.getEarthquake();
            Integer before = current.get(e);
            if (before == null || before == 0) {
                continue;
            }

            var cache = afterCache.get(e);
            Integer after = cache == null ? null : cache.get(r);
            if (after == null) {
                try {
                    after = simulateFortification(simulation, e, selected, r);
                } catch (SimulationRound.InvalidState ex) {
                    throw new RuntimeException(ex);
                }
                fresh.push(new Simulated(e, after));
            }
            earn += before - after;
        }

        return new Candidate(r, earn, fresh);
    }

    private static int simulateFortification(
        Simulation simulation,
        Earthquake e,
        List<Road> selected,
        Road candidate
    ) throws SimulationRound.InvalidState {
        SimulationRound round = simulation.createRound();
        System.out.println("siming");
        var generation = round.getGeneration();
        for (Road s : selected) {
            var mut = (RoadMut) s.asMut(generation);
            mut.fortify();
        }
        if (candidate != null) {
            var mut = (RoadMut) candidate.asMut(generation);
            mut.fortify();
        }
        round.strike(e);
        return Earthquake.getTotalIsolatedPopulation(
            simulation.getRegistrar(),
            generation
        );
    }

    private record Simulated(
        Earthquake earthquake,
        int after
    ) {}

    private record Candidate(
        Road road,
        int earn,
        List<Simulated> fresh
    ) {}
}
