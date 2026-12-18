package com.stellarith.gaia.sim;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.Iterators;
import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Vec;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.earthquake.Scenario;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.types.District;
import com.stellarith.gaia.sim.types.EvacuationZone;
import com.stellarith.gaia.sim.types.LeyLine;
import com.stellarith.gaia.sim.types.Node;
import com.stellarith.gaia.sim.types.Place;
import com.stellarith.gaia.sim.types.Road;
import com.stellarith.gaia.sim.types.Storage;
import com.stellarith.hash.Hashers;
import com.stellarith.math.Vector2;
import com.stellarith.range.NonNegative;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class Simulation {
    private final Registrar registrar;
    private final Scenario scenario;

    private final List<Thread> jobs;
    private final List<Earthquake> struckQuakes;
    private final List<Consumer<Pair<Simulation, Earthquake>>> struckEvents;
    private final List<Consumer<Simulation>> resetEvents;

    public Simulation(Registrar registrar, Scenario scenario) {
        this.registrar = registrar;
        this.scenario = scenario;
        this.jobs = new Vec<>();
        this.struckQuakes = new Vec<>();
        this.struckEvents = new Vec<>();
        this.resetEvents = new Vec<>();

        this.updateIsolation();
    }

    public Simulation(Path path) {
        var reg = new Registrar(path);
        reg.register();
        this.registrar = reg;
        this.scenario = reg.createScenario();
        this.jobs = new Vec<>();
        this.struckQuakes = new Vec<>();
        this.struckEvents = new Vec<>();
        this.resetEvents = new Vec<>();

        this.updateIsolation();
    }

    public Iterator<Earthquake> getStruckQuakes() {
        return struckQuakes.iterator();
    }

    public Registrar getRegistrar() {
        return registrar;
    }

    public Scenario getScenario() {
        return scenario;
    }

    public void blockOnJobs() {
        try {
            for (Thread t : this.jobs) {
                t.join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
        this.jobs.clear();
    }

    public void printMisc() {
        AtomicInteger i = new AtomicInteger();
        this.getRegistrar().getDistricts().forEachRemaining(p -> {
            if (p.value().isIsolated()) {
                i.getAndIncrement();
            }
        });
        System.out.println(i +
                           " of " +
                           this.getRegistrar().getDistrictCount() +
                           " districts isolated");

        AtomicInteger j = new AtomicInteger();
        this.getRegistrar().getRoads().forEachRemaining(p -> {
            if (p.value().isDestroyed()) {
                j.getAndIncrement();
            }
        });
        System.out.println(j +
                           " of " +
                           this.getRegistrar().getRoadCount() +
                           " roads destroyed");
    }

    public void updateCritical() {
        // TODO: multithreading??
        HashMap<Node, Integer> disc = new HashMap<>(Place.HASHER);
        int[] time = {0};
        this
            .getRegistrar()
            .getNodes()
            .forEachRemaining(p -> p.value().markCriticalRoads(disc, time));
    }

    public void updateIsolation() {
        this.blockOnJobs();
        this
            .getRegistrar()
            .getDistricts()
            .forEachRemaining(p -> p.value().markIsolated());

        var visitorFactory = Place.sharedVisitorFactory();
        this
            .getRegistrar()
            .getStorages()
            .forEachRemaining(stringStoragePair -> {
                Storage storage = stringStoragePair.value();
                var t = new Thread(() -> {
                    storage.updateIsolatedDistricts(visitorFactory.get());
                });
                this.jobs.push(t);
                t.start();
            });
    }

    public void strike(Earthquake earthquake, boolean doJobs) {
        this.blockOnJobs();

        // strikes
        this
            .getRegistrar()
            .getRoads()
            .forEachRemaining(p -> p.value().strike(earthquake));

        // Rule 7: evacuation population descending, then smaller ID first
        List<District> distsByPopu = Iterators.collect(
            Iterators.map(this.registrar.getDistricts(), Pair::value),
            v -> v.getEvacuatedPopulation(earthquake) > 0,
            Vec::new
        );
        distsByPopu.mergeSort(Comparator
            .comparingInt((District d) -> d.getEvacuatedPopulation(earthquake))
            .reversed()
            .thenComparing(District::getId));

        for (District district : distsByPopu) {
            district.strike(earthquake);
        }

        // post pass
        if (doJobs) {
            this.updateIsolation();
            this.updateCritical();
        }

        this.struckQuakes.push(earthquake);
        var eventArgs = Pair.of(this, earthquake);
        this.struckEvents.all(e -> {
            e.accept(eventArgs);
            return true;
        });
    }

    public void strike(Earthquake earthquake) {
        this.strike(earthquake, true);
    }

    public void strike(Earthquake... quakes) {
        if (quakes.length == 0) {
            return;
        }
        for (int i = 0;
             i < quakes.length - 1;
             i++
        ) {
            this.strike(quakes[i], false);
        }
        this.strike(quakes[quakes.length - 1]);
    }

    public void addStruckListener(Consumer<Pair<Simulation, Earthquake>> consumer) {
        this.struckEvents.push(consumer);
    }

    public void clearStruckListeners() {
        this.struckEvents.clear();
    }

    public void addResetListener(Consumer<Simulation> consumer) {
        this.resetEvents.push(consumer);
    }

    public void clearResetListeners() {
        this.resetEvents.clear();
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
            mags.get(NonNegative.of(id % mags.length()))
        );
    }

    private Vector2 getLeyLinePosition(int id) {
        id--;
        Scenario sce = this.getScenario();
        id /= sce.getMagnitudes().length();
        int gridSize = sce.getGridSize();
        return sce.toRealPosition(new Vector2(
            (int) (id / gridSize),
            id % gridSize
        ));
    }

    public HashMap<String, LeyLine> generateLeyLines() {
        HashMap<String, LeyLine> map = new HashMap<>(Hashers.STRING);
        int len = this.getScenario().getMagnitudes().length();
        for (int i = 0;
             i < this.getLeyLineCount() / len;
             i++
        ) {
            int id = i * len + 1;
            var line = new LeyLine(
                this,
                id,
                this.getLeyLinePosition(id),
                len - 1
            );
            map.insert(String.valueOf(id), line);
        }
        return map;
    }

    /// Key with the largest count. Ties go to the smaller ID. Returns "-" when
    /// every counter is zero.
    private String findMaxKey(Iterator<Pair<String, Integer>> iter) {
        String bestKey = null;
        int max = 0;
        while (iter.hasNext()) {
            Pair<String, Integer> p = iter.next();
            int c = p.value();
            if (c > max ||
                (c == max && c > 0 && p.key().compareTo(bestKey) < 0)) {
                max = c;
                bestKey = p.key();
            }
        }
        return bestKey == null ? "-" : bestKey;
    }

    /// Uses the initial population: after evacuation getPopulation() is
    /// reduced.
    private int isolatedPopulation() {
        int[] sum = {0};
        this.getRegistrar().getDistricts().forEachRemaining(p -> {
            if (p.value().isIsolated()) {
                sum[0] += p.value().getInitialPopulation();
            }
        });
        return sum[0];
    }

    public SimulationSummary analyzeSimulation() {
        return this.analyzeSimulation(null);
    }

    public SimulationSummary analyzeSimulation(Consumer<Integer> onProgress) {
        HashMap<String, Integer> roadClosed = new HashMap<>(Hashers.STRING);
        HashMap<String, Integer> districtIsolated = new HashMap<>(Hashers.STRING);
        HashMap<String, Integer> zoneFull = new HashMap<>(Hashers.STRING);

        this
            .getRegistrar()
            .getRoads()
            .forEachRemaining(p -> roadClosed.insert(p.value().getId(), 0));
        this
            .getRegistrar()
            .getDistricts()
            .forEachRemaining(p -> districtIsolated.insert(
                p.value().getId(),
                0
            ));
        this
            .getRegistrar()
            .getEvacuationZones()
            .forEachRemaining(p -> zoneFull.insert(p.value().getId(), 0));

        int count = this.getLeyLineCount();
        int totalBlockage = 0;
        int totalGoal = 0;
        int totalUnevac = 0;
        int totalIso = 0;
        int worstUnevac = 0;
        int worstIndex = -1;

        for (int i = 0;
             i < count;
             i++
        ) {
            Earthquake q = this.getLeyLineQuake(i + 1);
            this.reset();

            int[] goal = {0};
            this
                .getRegistrar()
                .getDistricts()
                .forEachRemaining(p -> goal[0] += p
                    .value()
                    .getEvacuatedPopulation(q));

            this.strike(q);
            this.blockOnJobs();

            int[] placed = {0};
            this.getRegistrar().getEvacuationZones().forEachRemaining(p -> {
                EvacuationZone z = p.value();
                placed[0] += z.getPopulation();
                if (z.isFullyAllocated()) {
                    zoneFull.set(z.getId(), zoneFull.get(z.getId()) + 1);
                }
            });

            this.getRegistrar().getRoads().forEachRemaining(p -> {
                Road r = p.value();
                if (r.isDestroyed()) {
                    roadClosed.set(r.getId(), roadClosed.get(r.getId()) + 1);
                }
            });

            this.getRegistrar().getDistricts().forEachRemaining(p -> {
                District d = p.value();
                if (d.isIsolated()) {
                    districtIsolated.set(
                        d.getId(),
                        districtIsolated.get(d.getId()) + 1
                    );
                }
            });

            totalBlockage += Earthquake.getBlockedRoadCount(this.getRegistrar());
            int unevac = goal[0] - placed[0];
            totalGoal += goal[0];
            totalUnevac += unevac;
            totalIso += this.isolatedPopulation();

            if (unevac > worstUnevac) { // strict: ties keep the smaller number
                worstUnevac = unevac;
                worstIndex = i;
            }
            if (onProgress != null) {
                onProgress.accept(i + 1);
            }
        }
        this.reset();

        SimulationSummary sum = new SimulationSummary(
            count,
            totalBlockage,
            totalGoal,
            totalUnevac,
            totalIso,
            this.findMaxKey(roadClosed.iterator()),
            this.findMaxKey(districtIsolated.iterator()),
            this.findMaxKey(zoneFull.iterator()),
            worstIndex < 0 ? "-" : String.valueOf(worstIndex + 1),
            "-" // fortification not implemented yet
        );

        System.out.println(sum);
        
        return sum;
    }

    public void reset() {
        this.struckQuakes.clear();
        this.getRegistrar().forAllPlaces(p -> p.value().reset());
        this.resetEvents.all(e -> {
            e.accept(this);
            return true;
        });
    }

    public record SimulationSummary(
        int earthquakeCount,
        int totalBlockage,
        int totalEvacuationGoal,
        int totalUnevacuatedPopulation,
        int totalIsolatedPopulation,
        String mostRiskyRoad,
        String mostRiskyDistrict,
        String mostPopularEvacuationZone,
        String worstEarthquake,
        String roadsToFortify
    )
    {
        public String toString() {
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
                this.earthquakeCount,
                this.totalBlockage,
                this.totalEvacuationGoal,
                this.totalUnevacuatedPopulation,
                this.totalIsolatedPopulation,
                this.mostRiskyRoad,
                this.mostRiskyDistrict,
                this.mostPopularEvacuationZone,
                this.worstEarthquake,
                this.roadsToFortify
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
    }
}