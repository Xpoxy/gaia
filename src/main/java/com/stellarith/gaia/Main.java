package com.stellarith.gaia;

import com.stellarith.collections.Graph;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.types.Node;
import java.util.concurrent.atomic.AtomicInteger;

public class Main {
    public static void main(String[] args) {
        Registrar reg = new Registrar();
        reg.register();
    }
}
