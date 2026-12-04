package com.stellarith.gaia.sim.types;

public class District {
    public final String id;
    public final String name;
    public final Node node;
    public int population;

    public District(String id, String name, int population, Node node) {
        this.id = id;
        this.name = name;
        this.node = node;
        this.population = population;
    }
}
