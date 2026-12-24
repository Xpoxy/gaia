package com.stellarith.gaia.sim.types;

public class Visuality {
    public static final byte ROADS = 1;
    public static final byte DISTRICTS = 2;
    public static final byte DISTRIBUTION = 4;
    public static final byte EARTHQUAKES = 8;

    private Visuality() {
    }

    public static byte all() {
        return ROADS | DISTRICTS | DISTRIBUTION | EARTHQUAKES;
    }

    public static byte none() {
        return 0;
    }
}
