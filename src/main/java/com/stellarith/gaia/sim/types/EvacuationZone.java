package com.stellarith.gaia.sim.types;

public class EvacuationZone {
    public final String id;
    public final String name;
    public final Node node;
    public int capacity;

    public EvacuationZone(String id, String name, int capacity, Node node) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.node = node;
    }
}
