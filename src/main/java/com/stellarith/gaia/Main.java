package com.stellarith.gaia;

import com.stellarith.collections.DoublyLinkedList;
import com.stellarith.collections.List;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.registry.RegistrarAlreadyLockedException;
import com.stellarith.gaia.sim.registry.RegistrarNotLockedException;
import com.stellarith.gaia.sim.types.Road;

public class Main {
    public static void main(String[] args) {
        Registrar reg = new Registrar();
        try {
            reg.register();
        } catch (RegistrarAlreadyLockedException e) {
            throw new RuntimeException(e);
        }
        DoublyLinkedList<List<Road>> graph;
        try {
            graph = reg.buildRoadGraph();
        } catch (RegistrarNotLockedException e) {
            throw new RuntimeException(e);
        }
        System.out.println(reg.getRoadRegistry());
        System.out.println(graph);
    }
}
