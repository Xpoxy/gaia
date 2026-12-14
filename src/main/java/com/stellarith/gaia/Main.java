package com.stellarith.gaia;

import com.stellarith.collections.Graph;
import com.stellarith.collections.HashMap;
import com.stellarith.gaia.gui.SimWindow;
import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.earthquake.Scenario;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.types.District;
import com.stellarith.gaia.sim.types.Storage;
import com.stellarith.math.Dijkstra;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Registrar reg = new Registrar();
        reg.register();

        Scenario sce = new Scenario();

        Simulation sim = new Simulation(reg, sce);
        sim.run();
    }
}
