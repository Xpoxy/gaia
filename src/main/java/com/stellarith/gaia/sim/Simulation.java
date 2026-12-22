package com.stellarith.gaia.sim;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Vec;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.earthquake.Scenario;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.types.District;
import com.stellarith.gaia.sim.types.EvacuationZone;
import com.stellarith.gaia.sim.types.LeyLine;
import com.stellarith.gaia.sim.types.Place;
import com.stellarith.gaia.sim.types.Road;
import com.stellarith.hash.Hashers;
import com.stellarith.math.Vector2;
import com.stellarith.range.NonNegative;
import com.stellarith.util.Opt;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

public class Simulation {
    private final Registrar registrar;
    private final Scenario scenario;

    private final List<CompletableFuture<SimulationRound>> rounds;

    public Simulation(Registrar registrar, Scenario scenario) {
        this.registrar = registrar;
        this.scenario = scenario;
        this.rounds = new Vec<>();
    }

    public Simulation(Path path) {
        var reg = new Registrar(path);
        reg.register();
        this.registrar = reg;
        this.scenario = reg.createScenario();
        this.rounds = new Vec<>();
    }

    public Registrar getRegistrar() {
        return this.registrar;
    }

    public Scenario getScenario() {
        return this.scenario;
    }

    //    public void printMisc() {
    //        AtomicInteger i = new AtomicInteger();
    //        this.getRegistrar().getDistricts().forEachRemaining(p -> {
    //            if (p.value().isIsolated()) {
    //                i.getAndIncrement();
    //            }
    //        });
    //        System.out.println(i +
    //                           " of " +
    //                           this.getRegistrar().getDistrictCount() +
    //                           " districts isolated");
    //
    //        AtomicInteger j = new AtomicInteger();
    //        this.getRegistrar().getRoads().forEachRemaining(p -> {
    //            if (p.value().isDestroyed()) {
    //                j.getAndIncrement();
    //            }
    //        });
    //        System.out.println(j +
    //                           " of " +
    //                           this.getRegistrar().getRoadCount() +
    //                           " roads destroyed");
    //    }

    public int getLeyLineCount() {
        Scenario sce = this.getScenario();
        int gridSize = sce.getGridSize();
        return gridSize * gridSize * sce.getMagnitudes().length();
    }

    public Earthquake getLeyLineQuake(int id) {
        id--;
        Scenario sce = this.getScenario();
        var mags = sce.getMagnitudes();
        return new Earthquake(
            this.getLeyLinePosition(id + 1),
            mags.get(NonNegative.of(id % mags.length()))
        );
    }

    private Vector2 getLeyLinePosition(int id) {
        id--;
        Scenario sce = this.getScenario();
        id /= sce.getMagnitudes().length();
        int n = sce.getGridSize();
        int i = id / n;
        int j = id % n;
        return sce.toRealPosition(new Vector2(i, j));
    }

    public HashMap<String, LeyLine> generateLeyLines() {
        HashMap<String, LeyLine> map = new HashMap<>(Hashers.STRING);
        int len = this.getScenario().getMagnitudes().length();
        for (int i = 0;
             i < this.getLeyLineCount() / len;
             i++
        ) {
            int id = i * len + 1;
            var line = new LeyLine(id, this.getLeyLinePosition(id), len - 1);
            map.insert(String.valueOf(id), line);
        }
        return map;
    }

    public SimulationRound createRound(int generation) {
        return new SimulationRound(this, generation);
    }

    public SimulationRound createRound() {
        return new SimulationRound(this);
    }

    /// Ignores progress updates by passing an empty lambda consumer
    public SimulationSummary bakeForAllLeyLines() {
        return this.bakeForAllLeyLines(p -> {});
    }

    public SimulationSummary bakeForAllLeyLines(
        Consumer<Pair<Integer, Earthquake.Summary>> onProgress
    ) {
        int earthquakeCount = this.getLeyLineCount();

        List<CompletableFuture<Pair<Integer, Earthquake.Summary>>> futures = new Vec<>(
            earthquakeCount);

        for (int i = 0;
             i < earthquakeCount;
             i++
        ) {
            final int id = i + 1;
            futures.push(CompletableFuture.supplyAsync(() -> {
                Earthquake earthquake = this.getLeyLineQuake(id);
                var round = this.createRound(id);
                var result = Pair.of(id, round.strike(earthquake));
                round.close();
                onProgress.accept(result);
                return result;
            }));
        }

        var summaries = futures.map(CompletableFuture::join, Vec::new);
        var worstEarthquake = summaries.best((a, b) -> b
                                                           .right()
                                                           .totalUnevacuatedPopulation() >
                                                       a
                                                           .right()
                                                           .totalUnevacuatedPopulation());
        var worstEarthquakeId = Opt.mapOr(worstEarthquake, Pair::left, -1);

        HashMap<Road, List<Earthquake.Summary>> closedRoads = new HashMap<>(Road.HASHER);

        for (var pair : summaries) {
            var summary = pair.right();
            for (Road destroyedRoad : summary.destroyedRoads()) {
                var list = closedRoads.get(destroyedRoad);
                if (list == null) {
                    list = new Vec<>();
                }
                list.push(summary);
                closedRoads.insert(destroyedRoad, list);
            }
        }

        int bestLength = 0;
        Road mostRiskyRoad = null;
        for (Pair<Road, List<Earthquake.Summary>> closedRoad : closedRoads) {
            var curLength = closedRoad.right().length();
            if (curLength > bestLength) {
                bestLength = curLength;
                mostRiskyRoad = closedRoad.key();
            } else if (curLength == bestLength &&
                       mostRiskyRoad != null &&
                       closedRoad
                           .key()
                           .getId()
                           .compareTo(mostRiskyRoad.getId()) < 0) {
                mostRiskyRoad = closedRoad.key();
            }
        }
        System.out.println(closedRoads.map(
            (k, v) -> {
                return Pair.of(k, v.length());
            }, () -> new HashMap<>(Road.HASHER)
        ));

        //        var roadsToFortify = this.runFortifications(roadClosary);
        List<Road> roadsToFortify = new Vec<>();

        return new SimulationSummary(
            summaries,
            mostRiskyRoad,
            worstEarthquakeId,
            roadsToFortify
        );
    }

    //    private List<Road> runFortifications(
    //        HashMap<Road, List<Pair<Earthquake, Earthquake.Summary>>> roadClosary
    //    ) {
    //        List<Road> selected = new Vec<>();
    //
    //        HashMap<Earthquake, Integer> current = new HashMap<>(Earthquake.HASHER);
    //        HashMap<Earthquake, HashMap<Road, Integer>> afterCache = new HashMap<>(
    //            Earthquake.HASHER);
    //
    //        for (var closedRoad : roadClosary) {
    //            for (var p : closedRoad.value()) {
    //                current.insert(p.key(), p.value().totalIsolatedPopulation());
    //            }
    //        }
    //
    //        for (int round = 0;
    //             round < this.getScenario().getFortificationCount();
    //             round++
    //        ) {
    //            Road best = null;
    //            int bestEarn = 0;
    //
    //            for (var closedRoad : roadClosary) {
    //                Road r = closedRoad.key();
    //                if (selected.contains(r)) {
    //                    continue;
    //                }
    //
    //                int earn = 0;
    //                for (var p : closedRoad.value()) {
    //                    Earthquake e = p.key();
    //                    int before = current.get(e);
    //                    if (before == 0) {
    //                        continue; // azalacak nüfus yok
    //                    }
    //
    //                    var cache = afterCache.get(e);
    //                    if (cache == null) {
    //                        cache = new HashMap<>(Place.HASHER);
    //                    }
    //                    Integer after = cache.get(r);
    //                    if (after == null) {
    //                        after = simulateFortification(e, selected, r);
    //                        cache.insert(r, after);
    //                    }
    //                    earn += before - after;
    //                }
    //
    //                if (earn > 0 &&
    //                    (earn > bestEarn ||
    //                     (earn == bestEarn &&
    //                      r.getId().compareTo(best.getId()) < 0))) {
    //                    best = r;
    //                    bestEarn = earn;
    //                }
    //            }
    //
    //            if (best == null) {
    //                break;
    //            }
    //
    //            selected.push(best);
    //
    //            for (var closedRoad : roadClosary) {
    //                if (closedRoad.key() != best) {
    //                    continue;
    //                }
    //                for (var p : closedRoad.value()) {
    //                    Earthquake e = p.key();
    //                    var cache = afterCache.get(e);
    //                    Integer after = cache == null ? null : cache.get(best);
    //                    if (after != null) {
    //                        current.insert(e, after);
    //                    }
    //                    afterCache.remove(e);
    //                }
    //                break;
    //            }
    //        }
    //
    //        this.reset();
    //        return selected;
    //    }
    //
    //    private int simulateFortification(
    //        Earthquake e,
    //        List<Road> selected,
    //        Road candidate
    //    ) {
    //        this.reset();
    //        for (Road s : selected) {
    //            s.fortify();
    //        }
    //        if (candidate != null) {
    //            candidate.fortify();
    //        }
    //        this.strike(e);
    //        this.blockOnJobs();
    //        return Earthquake.getTotalIsolatedPopulation(this.getRegistrar());
    //    }

    public static final class SimulationSummary {
        private final List<Pair<Integer, Earthquake.Summary>> earthquakes;
        private final Road mostRiskyRoad;
        private final int worstEarthquake;
        private final List<Road> roadsToFortify;

        public SimulationSummary(
            List<Pair<Integer, Earthquake.Summary>> earthquakes,
            Road mostRiskyRoad,
            int worstEarthquake,
            List<Road> roadsToFortify
        ) {
            this.earthquakes = earthquakes;
            this.mostRiskyRoad = mostRiskyRoad;
            this.worstEarthquake = worstEarthquake;
            this.roadsToFortify = roadsToFortify;
        }

        private static <T> int count(List<T> in, ToIntFunction<T> counter) {
            int i = 0;
            for (T t : in) {
                i += counter.applyAsInt(t);
            }
            return i;
        }

        public int earthquakeCount() {
            return this.earthquakes.length();
        }

        public int totalDestroyedRoads() {
            return count(
                this.earthquakes,
                p -> p.right().destroyedRoads().length()
            );
        }

        public int totalEvacuatedPopulation() {
            return count(
                this.earthquakes,
                p -> p.right().totalEvacuatedPopulation()
            );
        }

        public int totalUnevacuatedPopulation() {
            return count(
                this.earthquakes,
                p -> p.right().totalUnevacuatedPopulation()
            );
        }

        public int totalIsolatedPopulation() {
            return count(
                this.earthquakes,
                p -> p.right().totalIsolatedPopulation()
            );
        }

        public District mostRiskyDistrict() {
            HashMap<District, Integer> appeared = new HashMap<>(District.HASHER);
            for (Pair<Integer, Earthquake.Summary> pair : this.earthquakes) {
                for (District district : pair.right().isolatedDistricts()) {
                    Integer ref = appeared.get(district);
                    if (ref == null) {
                        ref = 0;
                    }
                    appeared.insert(district, ref + 1);
                }
            }
            int bestRefs = 0;
            District best = null;
            for (Pair<District, Integer> pair : appeared) {
                int refs = pair.value();
                if (refs > bestRefs) {
                    bestRefs = refs;
                    best = pair.key();
                } else if (refs == bestRefs &&
                           best != null &&
                           pair.key().getId().compareTo(best.getId()) < 0) {
                    best = pair.key();
                }
            }
            return best;
        }

        public EvacuationZone mostPopularEvacuationZone() {
            HashMap<EvacuationZone, Integer> appeared = new HashMap<>(
                EvacuationZone.HASHER);
            for (Pair<Integer, Earthquake.Summary> pair : this.earthquakes) {
                for (EvacuationZone evacuationZone : pair
                    .right()
                    .fullEvacuationZones()) {
                    Integer ref = appeared.get(evacuationZone);
                    if (ref == null) {
                        ref = 1;
                    }
                    appeared.insert(evacuationZone, ref + 1);
                }
            }
            int bestRefs = 0;
            EvacuationZone best = null;
            for (Pair<EvacuationZone, Integer> pair : appeared) {
                int refs = pair.value();
                if (refs == bestRefs &&
                    best != null &&
                    pair.key().getId().compareTo(best.getId()) < 0) {
                    best = pair.key();
                } else if (refs > bestRefs) {
                    bestRefs = refs;
                    best = pair.key();
                }
            }
            return best;
        }

        public String toString() {
            var mostRiskyDistrict = this.mostRiskyDistrict();
            var mostPopularEvacuationZone = this.mostPopularEvacuationZone();
            return """
                OLASI_DEPREM_SAYISI;%d
                TOPLAM_KAPANMA;%d
                TOPLAM_TAHLIYE_NUFUSU;%d
                TOPLAM_YERLESTIRILEMEYEN_NUFUS;%d
                TOPLAM_IZOLE_NUFUS;%d
                EN_RISKLI_YOL;%s
                EN_RISKLI_MAHALLE;%s
                EN_COK_DOLAN_ALAN;%s
                EN_KOTU_DEPREM;%s
                GUCLENDIRILECEK_YOLLAR;%s
                """.formatted(
                this.earthquakeCount(),
                this.totalDestroyedRoads(),
                this.totalEvacuatedPopulation(),
                this.totalUnevacuatedPopulation(),
                this.totalIsolatedPopulation(),
                this.mostRiskyRoad == null ? "-" : this.mostRiskyRoad.getId(),
                mostRiskyDistrict == null ? "-" : mostRiskyDistrict.getId(),
                mostPopularEvacuationZone == null
                    ? "-"
                    : mostPopularEvacuationZone.getId(),
                this.worstEarthquake == -1 ? "-" : this.worstEarthquake,
                this.roadsToFortify.isEmpty()
                    ? "-"
                    : this.roadsToFortify.joinString(",")
            );
        }

        public File createSimSummaryFile(Path path) {
            String content = this.toString();

            try {
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                Files.writeString(path, content, StandardCharsets.UTF_8);
                return path.toFile();
            } catch (IOException e) {
                throw new UncheckedIOException("Failed to write simulation summary to " + path,
                    e
                );
            }
        }

        public int worstEarthquake() {
            return this.worstEarthquake;
        }
    }
}