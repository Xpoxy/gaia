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

        //        AtomicInteger count = new AtomicInteger();
        //        AtomicReference<District> district = new AtomicReference<>(null);
        //
        //        reg.getStorages().forEachRemaining(stringStoragePair -> {
        //            Storage storage = stringStoragePair.value();
        //            new Thread(() -> {
        //                storage.updateIsolatedDistricts(count, reg.getDistrictCount());
        //            }).start();
        //        });
        //
        //        Thread.sleep(1000);
        //
        //        System.out.println(count);
    }
}
