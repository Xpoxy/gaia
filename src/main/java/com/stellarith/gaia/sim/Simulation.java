package com.stellarith.gaia.sim;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Vec;
import com.stellarith.gaia.gui.Application;
import com.stellarith.gaia.gui.BakeProgressDialog;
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
import java.util.Comparator;
import java.util.OptionalInt;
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

    private static <K> void bump(
        HashMap<K, Pair<Integer, Integer>> map,
        K key,
        boolean second
    ) {
        Pair<Integer, Integer> p = map.get(key);
        map.insert(
            key,
            second
                ? Pair.of(p.left(), p.right() + 1)
                : Pair.of(p.left() + 1, p.right())
        );
    }

    public Registrar getRegistrar() {
        return this.registrar;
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

    public Scenario getScenario() {
        return this.scenario;
    }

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
            mags.get(NonNegative.of(id % mags.length())),
            OptionalInt.of(id + 1)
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

    public SimulationSummary bakeForAllLeyLines(
        int threadCount,
        boolean doFortifications,
        Consumer<Pair<Integer, Earthquake.Summary>> onSimProgress,
        //        Runnable onFortProgress
        BakeProgressDialog dialog
    ) {
        dialog.setBarMax(0, this.getLeyLineCount());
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
                var round = this.createRound();
                var result = Pair.of(id, round.strike(earthquake));
                round.close();
                onSimProgress.accept(result);
                dialog.addBarProgress(0, 1);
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

        var fortificationCount = this.getScenario().getFortificationCount();
        dialog.setBarMax(
            1,
            Fortification.progressCount(fortificationCount, closedRoads)
        );
        List<Road> roadsToFortify;
        if (doFortifications) {
            roadsToFortify = Fortification.runFortifications(
                this,
                fortificationCount,
                threadCount,
                closedRoads,
                () -> dialog.addBarProgress(1, 1),
                () -> dialog.completeProgress(1)
            );
        } else {
            roadsToFortify = new Vec<>();
            dialog.completeProgress(1);
        }

        HashMap<Road, Pair<Integer, Integer>> riskRoadsMap = new HashMap<>(Place.HASHER); // (closed, critical)
        HashMap<District, Pair<Integer, Integer>> riskDistrictsMap = new HashMap<>(
            Place.HASHER); // (isolated, unplaced)
        HashMap<EvacuationZone, Integer> riskZonesMap = new HashMap<>(Place.HASHER); // (full)

        this.registrar
            .getRoads()
            .forEachRemaining(p -> riskRoadsMap.insert(
                p.value(),
                Pair.of(0, 0)
            ));
        this.registrar
            .getDistricts()
            .forEachRemaining(p -> riskDistrictsMap.insert(
                p.value(),
                Pair.of(0, 0)
            ));
        this.registrar
            .getEvacuationZones()
            .forEachRemaining(p -> riskZonesMap.insert(p.value(), 0));

        for (Pair<Integer, Earthquake.Summary> pair : summaries) {
            Earthquake.Summary s = pair.right();

            for (Road r : s.destroyedRoads()) {
                bump(riskRoadsMap, r, false);
            }
            for (Road r : s.criticalRoads()) {
                bump(riskRoadsMap, r, true);
            }
            for (District d : s.isolatedDistricts()) {
                bump(riskDistrictsMap, d, false);
            }
            for (District d : s.unplacedDistricts()) {
                bump(riskDistrictsMap, d, true);
            }
            for (EvacuationZone z : s.fullEvacuationZones()) {
                riskZonesMap.insert(z, riskZonesMap.get(z) + 1);
            }
        }

        List<Pair<District, Pair<Integer, Integer>>> riskDistricts = new Vec<>();
        List<Pair<Road, Pair<Integer, Integer>>> riskRoads = new Vec<>();
        List<Pair<EvacuationZone, Integer>> riskZones = new Vec<>();

        riskDistrictsMap.forEach(pair -> riskDistricts.push(Pair.of(
            pair.left(),
            pair.right()
        )));
        riskRoadsMap.forEach(pair -> riskRoads.push(Pair.of(
            pair.left(),
            pair.right()
        )));
        riskZonesMap.forEach(pair -> {
            riskZones.push(Pair.of(pair.left(), pair.right()));
        });

        riskDistricts.bubbleSort(Comparator.comparing(a -> a.left().getId()));
        riskRoads.bubbleSort(Comparator.comparing(a -> a.left().getId()));
        riskZones.bubbleSort(Comparator.comparing(a -> a.left().getId()));

        return new SimulationSummary(
            summaries,
            mostRiskyRoad,
            worstEarthquakeId,
            roadsToFortify,
            riskDistricts,
            riskRoads,
            riskZones
        );
    }

    public static final class SimulationSummary {
        private final List<Pair<Integer, Earthquake.Summary>> earthquakes;
        private final Road mostRiskyRoad;
        private final int worstEarthquake;
        private final List<Road> roadsToFortify;
        private final List<Pair<District, Pair<Integer, Integer>>> riskDistricts;
        private final List<Pair<Road, Pair<Integer, Integer>>> riskRoads;
        private final List<Pair<EvacuationZone, Integer>> riskZones;

        public SimulationSummary(
            List<Pair<Integer, Earthquake.Summary>> earthquakes,
            Road mostRiskyRoad,
            int worstEarthquake,
            List<Road> roadsToFortify,
            List<Pair<District, Pair<Integer, Integer>>> riskDistricts,
            List<Pair<Road, Pair<Integer, Integer>>> riskRoads,
            List<Pair<EvacuationZone, Integer>> riskZones
        ) {
            this.earthquakes = earthquakes;
            this.mostRiskyRoad = mostRiskyRoad;
            this.worstEarthquake = worstEarthquake;
            this.roadsToFortify = roadsToFortify;
            this.riskDistricts = riskDistricts;
            this.riskRoads = riskRoads;
            this.riskZones = riskZones;
        }

        private static <T> int count(List<T> in, ToIntFunction<T> counter) {
            int i = 0;
            for (T t : in) {
                i += counter.applyAsInt(t);
            }
            return i;
        }

        public List<Pair<District, Pair<Integer, Integer>>> getRiskDistricts() {
            return this.riskDistricts;
        }

        public List<Pair<Road, Pair<Integer, Integer>>> getRiskRoads() {
            return this.riskRoads;
        }

        public List<Pair<EvacuationZone, Integer>> getRiskZones() {
            return this.riskZones;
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

        @Override
        public String toString() {
            var translator = Application.getTranslator();
            var mostRiskyDistrict = this.mostRiskyDistrict();
            var mostPopularEvacuationZone = this.mostPopularEvacuationZone();

            var mostRiskyRoadId = this.mostRiskyRoad == null
                ? "-"
                : this.mostRiskyRoad.getId();
            var mostRiskyDistrictId = mostRiskyDistrict == null
                ? "-"
                : mostRiskyDistrict.getId();
            var mostPopularZoneId = mostPopularEvacuationZone == null
                ? "-"
                : mostPopularEvacuationZone.getId();
            var worstEarthquakeValue = this.worstEarthquake == -1
                ? "-"
                : String.valueOf(this.worstEarthquake);
            var fortifiedRoadIds = this.roadsToFortify.isEmpty()
                ? "-"
                : this.roadsToFortify
                  .map(Road::getId, Vec::new)
                  .joinString(",");

            return translator.translate(
                "output.simulation.to_string.earthquake_count") +
                   ';' +
                   this.earthquakeCount() +
                   '\n' +
                   translator.translate(
                       "output.simulation.to_string.total_blockage") +
                   ';' +
                   this.totalDestroyedRoads() +
                   '\n' +
                   translator.translate(
                       "output.simulation.to_string.total_evac_pop") +
                   ';' +
                   this.totalEvacuatedPopulation() +
                   '\n' +
                   translator.translate(
                       "output.simulation.to_string.total_unevac_pop") +
                   ';' +
                   this.totalUnevacuatedPopulation() +
                   '\n' +
                   translator.translate(
                       "output.simulation.to_string.total_isolated_pop") +
                   ';' +
                   this.totalIsolatedPopulation() +
                   '\n' +
                   translator.translate(
                       "output.simulation.to_string.most_risky_road") +
                   ';' +
                   mostRiskyRoadId +
                   '\n' +
                   translator.translate(
                       "output.simulation.to_string.most_risky_district") +
                   ';' +
                   mostRiskyDistrictId +
                   '\n' +
                   translator.translate(
                       "output.simulation.to_string.most_popular_evac_zone") +
                   ';' +
                   mostPopularZoneId +
                   '\n' +
                   translator.translate(
                       "output.simulation.to_string.worst_earthquake") +
                   ';' +
                   worstEarthquakeValue +
                   '\n' +
                   translator.translate(
                       "output.simulation.to_string.roads_to_fortify") +
                   ';' +
                   fortifiedRoadIds +
                   '\n';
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