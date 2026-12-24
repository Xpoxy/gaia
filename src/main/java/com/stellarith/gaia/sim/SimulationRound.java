package com.stellarith.gaia.sim;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.Iterators;
import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Vec;
import com.stellarith.event.Event;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.types.District;
import com.stellarith.gaia.sim.types.mut.DistrictMut;
import com.stellarith.gaia.sim.types.mut.NodeMut;
import com.stellarith.gaia.sim.types.mut.PlaceMut;
import com.stellarith.gaia.sim.types.mut.RoadMut;
import com.stellarith.gaia.sim.types.mut.StorageMut;
import java.util.Comparator;
import java.util.Iterator;
import java.util.concurrent.CompletableFuture;
import org.jetbrains.annotations.Nullable;

public class SimulationRound {
    private static int nextGeneration;

    static {
        nextGeneration = 0;
    }

    private final Simulation simulation;
    private final int generation;
    private final List<Pair<Earthquake, Earthquake.Summary>> earthquakes;
    private final Event<Pair<Earthquake, Earthquake.Summary>> struckEvent;
    private final Event<Void> resetEvent;
    private double distributionLinkLength = 0.0;

    public SimulationRound(Simulation simulation, int generation) {
        this.simulation = simulation;
        this.generation = generation;
        this.earthquakes = new Vec<>();
        this.struckEvent = new Event<>();
        this.resetEvent = new Event<>();

        simulation
            .getRegistrar()
            .forAllPlaces(pair -> pair.value().generateMut(generation));

        this.updateCostlyStatesAndAwait();
    }

    public SimulationRound(Simulation simulation) {
        this(simulation, takeGeneration());
    }

    private static synchronized int takeGeneration() {
        return nextGeneration++;
    }

    public double getDistributionLinkLength() {
        return this.distributionLinkLength;
    }

    public Iterator<Pair<Earthquake, Earthquake.Summary>> getEarthquakes() {
        return this.earthquakes.iterator();
    }

    public Pair<Earthquake, Earthquake.Summary> getLastEarthquake() {
        return this.earthquakes.last();
    }

    public int getEarthquakeCount() {
        return this.earthquakes.length();
    }

    public Event<Void> getResetEvent() {
        return this.resetEvent;
    }

    public Event<Pair<Earthquake, Earthquake.Summary>> getStruckEvent() {
        return this.struckEvent;
    }

    public int getGeneration() {
        return this.generation;
    }

    public Simulation getSimulation() {
        return this.simulation;
    }

    @Nullable
    public Earthquake.Summary strike(
        Earthquake earthquake,
        boolean generateSummary
    ) {
        // roads
        this.getSimulation().getRegistrar().getRoads().forEachRemaining(p -> {
            var mut = (RoadMut) p.value().asMut(this.getGeneration());
            mut.strike(earthquake);
        });

        // districts
        List<District> distsByEvacuatedPopulation = Iterators.collect(
            Iterators.map(
                this.getSimulation().getRegistrar().getDistricts(),
                Pair::value
            ), v -> v.willEvacuate(earthquake), Vec::new
        );
        distsByEvacuatedPopulation.mergeSort(Comparator
            .comparingInt((District d) -> d.getPopulationToEvacuate(earthquake))
            .thenComparing(District::getId)
            .reversed());

        for (District district : distsByEvacuatedPopulation) {
            var mut = (DistrictMut) district.asMut(this.getGeneration());
            mut.strike(earthquake);
        }

        // finalize
        Earthquake.Summary summary = null;
        if (generateSummary) {
            this.updateCostlyStatesAndAwait();
            try {
                summary = earthquake.summarize(this);
            } catch (InvalidState e) {
                throw new RuntimeException(e);
            }
        }

        Pair<Earthquake, Earthquake.Summary> summaryPair = Pair.of(
            earthquake,
            summary
        );
        this.earthquakes.push(summaryPair);
        this.struckEvent.emit(summaryPair);
        return summary;
    }

    public Earthquake.Summary strike(Earthquake earthquake) {
        return this.strike(earthquake, true);
    }

    public void reset() {
        this.distributionLinkLength = 0.0;
        this.earthquakes.clear();
        this
            .getSimulation()
            .getRegistrar()
            .forAllPlaces(p -> p.value().asMut(this.getGeneration()).reset());
        this.updateCostlyStatesAndAwait();
        this.resetEvent.emit(null);
    }

    public List<CompletableFuture<Void>> updateCostlyStates() {
        this.updateCritical();
        this.updateDistribution();
        return this.updateIsolation();
    }

    public void updateCostlyStatesAndAwait() {
        var futures = this.updateCostlyStates();
        CompletableFuture
            .allOf(futures.toArray(CompletableFuture[]::new))
            .join();

        // untouched districts are isolated, reflect:
        this
            .getSimulation()
            .getRegistrar()
            .getDistricts()
            .forEachRemaining(p -> {
                var mut = (DistrictMut) p.value().asMut(this.getGeneration());
                mut.touchIsolated();
            });
    }

    public void updateCritical() {
        // TODO: multithreading??
        HashMap<NodeMut, Integer> disc = new HashMap<>(NodeMut.HASHER);
        int[] time = {0};
        this.getSimulation().getRegistrar().getNodes().forEachRemaining(p -> {
            var mut = (NodeMut) p.value().asMut(this.getGeneration());
            mut.walkCriticalRoads(disc, time);
        });
    }

    public List<CompletableFuture<Void>> updateIsolation() {
        // isolation should remain stagnant (true) until a call to reset:
        this
            .getSimulation()
            .getRegistrar()
            .getDistricts()
            .forEachRemaining(p -> {
                var mut = (DistrictMut) p.value().asMut(this.getGeneration());
                mut.resetIsolation();
            });

        var futures = new Vec<CompletableFuture<Void>>();
        var visitorFactory = PlaceMut.sharedVisitorFactory();
        this
            .getSimulation()
            .getRegistrar()
            .getStorages()
            .forEachRemaining(pair -> {
                var storage = (StorageMut) pair
                    .value()
                    .asMut(this.getGeneration());
                futures.push(CompletableFuture.runAsync(() -> {
                    storage.updateIsolatedDistricts(visitorFactory.get());
                }));
            });

        return futures;
    }

    public void updateDistribution() {
        this
            .getSimulation()
            .getRegistrar()
            .getStorages()
            .forEachRemaining(pair -> {
                var mut = (StorageMut) pair.value().asMut(this.getGeneration());
                this.distributionLinkLength = mut.touchDistributionNetwork();
            });
    }

    public void close() {
        this
            .getSimulation()
            .getRegistrar()
            .forAllPlaces(p -> p.right().closeMut(this.getGeneration()));
    }

    public static class InvalidState extends Exception {}
}
