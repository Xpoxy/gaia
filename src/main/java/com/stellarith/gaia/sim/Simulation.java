package com.stellarith.gaia.sim;

import com.stellarith.collections.Iterators;
import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Vec;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.earthquake.Scenario;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.types.District;
import com.stellarith.gaia.sim.types.Place;
import com.stellarith.gaia.sim.types.Storage;
import com.stellarith.math.Vector2;

import java.util.Comparator;
import java.util.concurrent.atomic.AtomicInteger;

public class Simulation {
    private final Registrar registrar;
    private final Scenario scenario;

    public Simulation(Registrar registrar, Scenario scenario) {
        this.registrar = registrar;
        this.scenario = scenario;
    }

    public Registrar getRegistrar() {
        return registrar;
    }

    public Scenario getScenario() {
        return scenario;
    }

    public void strike(Earthquake earthquake) {
        System.out.println("striking: " + earthquake);

        // pre pass
        this
            .getRegistrar()
            .getDistricts()
            .forEachRemaining(p -> p.value().markIsolated());

        // strikes
        this
            .getRegistrar()
            .getRoads()
            .forEachRemaining(p -> p.value().strike(earthquake));

        List<District> distsByPopu = Iterators.collect(
            Iterators.map(
                this.registrar.getDistricts(),
                Pair::value
            ),
            Vec::new
        );
        distsByPopu.sort(Comparator
            .comparingInt(District::getPopulation)
            .reversed());

        for (District district : distsByPopu) {
            district.strike(earthquake);
        }

        // post pass
        AtomicInteger count = new AtomicInteger();

        var visitorFactory = Place.sharedVisitorFactory();
        this
            .getRegistrar()
            .getStorages()
            .forEachRemaining(stringStoragePair -> {
                Storage storage = stringStoragePair.value();
                new Thread(() -> {
                    storage.updateIsolatedDistricts(visitorFactory.get());
                }).start();
            });
    }

    public void run() {
        for (int row = 0;
             row < this.scenario.getGridSize();
             row++
        ) {
            for (int col = 0;
                 col < this.scenario.getGridSize();
                 col++
            ) {
                for (double mag : this.getScenario().getMagnitudes()) {
                    Earthquake earthquake = new Earthquake(
                        this
                            .getScenario()
                            .toRealPosition(new Vector2(row, col)), mag
                    );
                    this.strike(earthquake);
                }
            }
        }
    }

    public void reset() {
        this.getRegistrar().forAllPlaces(p -> p.value().reset());
    }
}
