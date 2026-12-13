package com.stellarith.gaia.sim;

import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.earthquake.Scenario;
import com.stellarith.gaia.sim.registry.Registrar;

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
        // TODO: strike everything
    }
}
