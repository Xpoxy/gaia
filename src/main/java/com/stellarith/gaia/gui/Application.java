package com.stellarith.gaia.gui;

import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.i18n.Translator;
import com.stellarith.math.Vector2;
import java.nio.file.Path;

public class Application {
    private static final Translator translator;

    static {
        translator = new Translator();
    }

    public static void run() {
        var sim = new Simulation(Path.of("test_senaryoları/senaryo1/senaryo"));
        sim.strike(new Earthquake(Vector2.ZERO, 16.0));
        sim.blockOnJobs();
        var win = new SimWindow(sim);
        win.getSimView().updateVisuals();
        while (true) {
            win.getScene().update();
        }
    }

    public static Translator getTranslator() {
        return translator;
    }
}
