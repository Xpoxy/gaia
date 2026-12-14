package com.stellarith.gaia;

import com.stellarith.gaia.gui.SimWindow;
import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gaia.sim.registry.Registrar;

public class Main {
    public static void main(String[] args) {
        Registrar reg = new Registrar();
        reg.register();

        new Simulation(reg, reg.createScenario()).run();

        var win = new SimWindow();
        while (true) {
            win.getScene().update();
        }
    }
}
