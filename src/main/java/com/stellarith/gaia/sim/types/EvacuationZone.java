package com.stellarith.gaia.sim.types;

public class EvacuationZone extends NamedPlace {
    private final int capacity;

    public EvacuationZone(String id, String name, int capacity, Node node) {
        super(id, name, node);
        this.capacity = capacity;
    }

    public int getCapacity() {
        return capacity;
    }
}
