package com.stellarith.gaia.sim;

import com.stellarith.math.Vector2;
import com.stellarith.math.EarthquakeMath;

public class Node {
    public String id;
    public Vector2 point;

    public Node(String id, double latitude, double longitude) {
        this.id = id;
        this.point = new Vector2(latitude, longitude);
    }

    public static double calculateImpactIntensity(double magnitude, double distance) {
        return magnitude - EarthquakeMath.logBaseTwo(1.0 + distance);
    }
}
