package com.stellarith.gaia.sim.types;

import com.stellarith.math.EarthquakeMath;
import com.stellarith.math.Vector2;
import com.stellarith.math.NumberTheory;

public class Node {
    public final String id;
    public Vector2 point;

    public Node(String id, double latitude, double longitude) {
        this.id = id;
        this.point = new Vector2(latitude, longitude);
    }

    public double calculateImpactIntensity(double magnitude, Node centralNode) {
        double distance = EarthquakeMath.calculateHaversineDistance(this.point, centralNode.point);
        return magnitude - NumberTheory.logBaseTwo(1.0 + distance);
    }

    @Override
    public String toString() {
        return this.id;
    }
}
