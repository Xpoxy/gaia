package com.stellarith.gaia.sim;

import com.stellarith.math.EarthquakeMath;

public class EvacuationZone extends Node {
    public int capacity;

    public EvacuationZone(String id, double latitude, double longitude, int capacity) {
        super(id, latitude, longitude);
        this.capacity = capacity;
    }
}
