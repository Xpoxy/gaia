package com.stellarith.gaia.gui;

import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.i18n.Translator;

public class Application {
    private static final Translator translator;

    static {
        translator = new Translator();
    }

    public static void run() {
        Registrar reg = new Registrar();
        reg.register();

        var sim = new Simulation(reg, reg.createScenario());

        var win = new SimWindow(sim);
        while (true) {
            win.getScene().update();
        }
    }

    public static Translator getTranslator() {
        return translator;
    }
}
