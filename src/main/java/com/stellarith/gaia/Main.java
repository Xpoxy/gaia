package com.stellarith.gaia;

import com.stellarith.gaia.gui.SimWindow;
import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gaia.sim.registry.Registrar;

public class Main {
    public static void main(String[] args) {
        Registrar reg = new Registrar();
        reg.register();

        var sim = new Simulation(reg, reg.createScenario());

        var win = new SimWindow(sim);
        while (true) {
            win.getScene().update();
        }
    }
}
