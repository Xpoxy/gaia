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
import com.stellarith.gaia.sim.types.LeyLine;
import com.stellarith.gaia.sim.types.Node;
import com.stellarith.gaia.sim.types.Place;
import com.stellarith.gaia.sim.types.Storage;
import com.stellarith.hash.Hashers;
import com.stellarith.math.Vector2;
import com.stellarith.range.NonNegative;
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

        List<District> distsByPopu = Iterators.collect(
            Iterators.map(this.registrar.getDistricts(), Pair::value),
            v -> !v.isEmpty(),
            Vec::new
        );
        distsByPopu.mergeSort(Comparator
            .comparingInt(District::getPopulation)
            .thenComparing(District::getName)
            .reversed());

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

    public void run() {
        int totalBlockage = 0;
        int totalEvacuatedPop = 0;
        int totalUnevacuatedPop = 0;
        int totalIsolatedPop = 0;

        for (int i = 0;
             i < this.getLeyLineCount();
             i++
        ) {
            Earthquake earthquake = this.getLeyLineQuake(i + 1);

            reset();
            strike(earthquake);

            totalBlockage += Earthquake.getBlockedRoadCount(this.getRegistrar());
            totalEvacuatedPop += Earthquake.getTotalEvacuatedPopulation(this.getRegistrar());
            totalUnevacuatedPop += Earthquake.getTotalUnevacuatedPopulation(this.getRegistrar());
            totalIsolatedPop += Earthquake.getTotalUnevacuatedPopulation(this.getRegistrar());

            i++;
        }
    }

    public void reset() {
        this.struckQuakes.clear();
        this.getRegistrar().forAllPlaces(p -> p.value().reset());
        this.resetEvents.all(e -> {
            e.accept(this);
            return true;
        });
    }

    private record SimulationSummary(
        int earthquakeCount,
        int totalBlockage,
        int totalEvacuatedPopulation,
        int totalUnevacuatedPopulation,
        int totalIsolatedPopulation,
        String mostRiskyRoad,
        String mostRiskyDistrict,
        String mostPopularEvacuationZone,
        String worstEarthquake,
        String[] roadsToFortify
    ) {}
}
