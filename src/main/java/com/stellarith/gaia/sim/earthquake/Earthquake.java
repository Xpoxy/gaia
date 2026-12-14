package com.stellarith.gaia.sim.earthquake;

import com.stellarith.math.Vector2;
import com.stellarith.range.NonNegative;

public class Earthquake {
    private final Vector2 position; // point in space
    private final double magnitude;

    public Earthquake(
            Vector2 position,
            double magnitude
    ) {
        this.position = position;
        this.magnitude = magnitude;
    }

    public Vector2 getPosition() {
        return this.position;
    }

    public double getMagnitude() {
        return this.magnitude;
    }

}
