package com.stellarith.math;

import java.lang.Math;

public class EarthquakeMath {
    private static double logBaseTwo(double n) {
        return Math.log(n) / Math.log(2);
    }

    private static double temp() {
        return 1.0;
    }

    // Distance as the crow flies
    // Great circle distance
    // Haversine formula
    // TODO: replace temp with the actual phi and lambda values
    public static double haversine() {
        /*
        Point1 = (φ₁, λ₁)
        Point2 = (φ₂, λ₂)

        φ = latitude
        λ = longitude
        R = Earth radius

        Δφ = φ₂ − φ₁
        Δλ = λ₂ − λ₁

        a = sin²(Δφ / 2) + cos(φ₁) × cos(φ₂) × sin²(Δλ / 2)
        c = 2 × atan2(a, 1−a)

        Distance = R × c
         */

        double phi1 = Math.toRadians(temp());
        double phi2 = Math.toRadians(temp());
        double lambda1 = Math.toRadians(temp());
        double lambda2 = Math.toRadians(temp());

        double deltaPhi = phi2 - phi1;
        double deltaLambda = lambda2 - lambda1;

        double a = Math.pow(Math.sin(deltaPhi / 2), 2) + Math.cos(phi1) * Math.cos(phi2) * Math.pow(Math.sin(deltaLambda / 2), 2);
        double c = 2 * Math.atan2(a, 1 - a);

        return Constants.EARTH_RADIUS * c;
     }

    public static double calculateImpactIntensity(double magnitude, double distance) {
        return magnitude - logBaseTwo(1.0 + distance);
    }
}
