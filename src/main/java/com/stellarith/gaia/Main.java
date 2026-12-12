package com.stellarith.gaia;

import com.stellarith.gaia.sim.registry.Registrar;

public class Main {
    public static void main(String[] args) {
        Registrar reg = new Registrar();
        reg.register();

        reg
            .getNode("D00056")
            .getConnectedRoads()
            .forEachRemaining(System.out::println);
    }
}
