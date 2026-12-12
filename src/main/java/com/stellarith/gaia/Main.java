package com.stellarith.gaia;

import com.stellarith.gaia.sim.registry.Registrar;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) {
        Registrar reg = new Registrar();
        reg.register();
        AtomicInteger i = new AtomicInteger();
        reg.getNode("D00001").walkBfs(n -> {
            System.out.println(n);
            i.getAndIncrement();
            return false;
        });
        System.out.println("walked: " + i);
    }
}
