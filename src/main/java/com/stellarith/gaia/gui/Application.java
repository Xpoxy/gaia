package com.stellarith.gaia.gui;

import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.i18n.Translator;
import java.nio.file.Path;

public class Application {
    private static final Translator translator;

    static {
        translator = new Translator();
    }

    public static void run() {
        var sim = new Simulation(Path.of("test_senaryoları/senaryo5/senaryo"));
        var win = new SimWindow(sim);
        while (true) {
            win.getScene().update();
        }
    }

    public static Translator getTranslator() {
        return translator;
    }
}
