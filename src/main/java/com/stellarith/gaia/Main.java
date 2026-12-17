package com.stellarith.gaia;

import com.stellarith.gaia.gui.Application;
import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gaia.sim.registry.Registrar;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        Application.run();

        // bug repro
        //        Registrar reg = new Registrar(Path
        //            .of("test_senaryoları/senaryo1" + "/senaryo")
        //            .toAbsolutePath());
        //        reg.register();
        //        Simulation sim = new Simulation(reg, reg.createScenario());
        //        sim.run();
    }
}
