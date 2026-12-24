package com.stellarith.math;

import java.lang.Math;

public class EarthquakeMath {
    // Haversine formula
    public static double calculateHaversineDistance(
        Vector2 point1,
        Vector2 point2
    ) {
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

        double phi1 = Math.toRadians(point1.x);
        double phi2 = Math.toRadians(point2.x);
        double lambda1 = Math.toRadians(point1.y);
        double lambda2 = Math.toRadians(point2.y);

        double deltaPhi = phi2 - phi1;
        double deltaLambda = lambda2 - lambda1;

        double sinDeltaPhi = Math.sin(deltaPhi / 2);
        double sinDeltaLambda = Math.sin(deltaLambda / 2);

        double a = (sinDeltaPhi * sinDeltaPhi) +
                   Math.cos(phi1) *
                   Math.cos(phi2) *
                   (sinDeltaLambda * sinDeltaLambda);
        a = Math.min(1.0, a);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return Constants.EARTH_RADIUS * c;
    }

    public static double calculateImpactIntensity(
        double magnitude,
        double distance
    ) {
        return magnitude - NumberTheory.logBaseTwo(1.0 + distance);
    }

    public static double calculateImpactIntensity(
        double magnitude,
        Vector2 a,
        Vector2 b
    ) {
        return calculateImpactIntensity(
            magnitude,
            calculateHaversineDistance(a, b)
        );
    }

    public static double calculateImpactDistance(
        double magnitude,
        double intensity
    ) {
        return Math.pow(2.0, magnitude - intensity) - 1.0;
    }
}
