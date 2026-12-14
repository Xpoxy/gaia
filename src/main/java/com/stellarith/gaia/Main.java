package com.stellarith.gaia;

import com.stellarith.gaia.sim.registry.Registrar;

public class Main {
    public static void main(String[] args) {
        Registrar reg = new Registrar();
        reg.register();

        System.out.println(reg
            .getDistricts()
            .next()
            .value()
            .getClosestEvacuationZone());
    }
}
