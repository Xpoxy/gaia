package com.stellarith.gaia.sim;

import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.earthquake.Scenario;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.types.Storage;
import com.stellarith.math.Vector2;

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
        // pre pass
        this.registrar.getDistricts().forEachRemaining(stringDistrictPair -> {
            stringDistrictPair.value().markIsolated();
        });

        this.registrar.getRoads().forEachRemaining(stringRoadPair -> {
            stringRoadPair.value().strike(earthquake);
        });

        this.registrar.getDistricts().forEachRemaining(stringDistrictPair -> {
            stringDistrictPair.value().strike(earthquake);
        });

        // post pass
        AtomicInteger count = new AtomicInteger();

        this.registrar.getStorages().forEachRemaining(stringStoragePair -> {
            Storage storage = stringStoragePair.value();
            new Thread(() -> {
                storage.updateIsolatedDistricts(
                    count,
                    this.registrar.getDistrictCount()
                );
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
}
