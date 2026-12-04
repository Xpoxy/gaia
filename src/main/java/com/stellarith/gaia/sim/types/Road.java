package com.stellarith.gaia.sim.types;

public class Road {
    public String id;
    public Node start;
    public Node end;
    public double length;
    public double durability;

    public Road(String id, Node start, Node end, double length, double durability) {
        this.id = id;
        this.start = start;
        this.end = end;
        this.length = length;
        this.durability = durability;
    }
}
