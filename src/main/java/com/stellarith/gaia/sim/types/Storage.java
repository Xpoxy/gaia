package com.stellarith.gaia.sim.types;

public class Storage {
    public final String id;
    public final String name;
    public final Node node;

    public Storage(String id, String name, Node node) {
        this.id = id;
        this.name = name;
        this.node = node;
    }
}
