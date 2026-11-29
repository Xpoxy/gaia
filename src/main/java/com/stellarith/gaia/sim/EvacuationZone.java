package com.stellarith.gaia.sim;

import com.stellarith.math.EarthquakeMath;

public class EvacuationZone {
    public final Node node;
    public int capacity;

    public EvacuationZone(Node node, int capacity) {
        this.node = node;
        this.capacity = capacity;
    }
}
