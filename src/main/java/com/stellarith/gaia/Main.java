package com.stellarith.gaia;

import com.stellarith.collections.Graph;
import com.stellarith.collections.HashMap;
import com.stellarith.gaia.gui.SimWindow;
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

        AtomicInteger count = new AtomicInteger();
        AtomicReference<District> district = new AtomicReference<>(null);

        reg.getStorages().forEachRemaining(stringStoragePair -> {
            Storage storage = stringStoragePair.value();
            new Thread(() -> {
                storage.updateIsolatedDistricts(count, reg.getDistrictCount());
            }).start();
        });

        Thread.sleep(1000);

        System.out.println(count);
    }
}
