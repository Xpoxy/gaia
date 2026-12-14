package com.stellarith.gaia;

import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.earthquake.Scenario;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.math.Vector2;

public class Main {
    public static void main(String[] args) {
        Registrar reg = new Registrar();
        reg.register();

        new Simulation(reg, reg.createScenario()).run();
    }
}
