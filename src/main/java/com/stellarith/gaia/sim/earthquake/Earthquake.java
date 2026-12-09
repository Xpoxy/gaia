package com.stellarith.gaia.sim.earthquake;

import com.stellarith.math.Vector2;
import com.stellarith.range.NonNegative;

public class Earthquake {
    private final Vector2 position; // point in space
    private final Vector2 gridPosition;
    private final double magnitude;
    private final int earthquakeId;

    public Earthquake(
            Vector2 gridPosition,
            Scenario scenario,
            int magnitudeIndex
    ) {
        this.gridPosition = gridPosition;
        this.position = new Vector2(
                calculateLatitude(scenario, gridPosition),
                calculateLongitude(scenario, gridPosition)
        );
        this.magnitude = scenario.getMagnitudes().get(NonNegative.of(magnitudeIndex));
        this.earthquakeId = (int) ((this.gridPosition.x *
                scenario.getGridSize() +
                this.gridPosition.y) *
                scenario.getMagnitudes().length() + 1);
    }

    public static double calculateLatitude(
            Scenario scenario,
            Vector2 gridPosition
    ) {
        return scenario.minLatitude +
                (scenario.maxLatitude - scenario.minLatitude) * gridPosition.x /
                        (scenario.getGridSize() - 1);
    }

    public static double calculateLongitude(
            Scenario scenario,
            Vector2 gridPosition
    ) {
        return scenario.minLongitude +
                (scenario.maxLongitude - scenario.minLongitude) *
                        gridPosition.y / (scenario.getGridSize() - 1);
    }

    public Vector2 getPosition() {
        return this.position;
    }

    public Vector2 getGridPosition() {
        return this.gridPosition;
    }

    public double getMagnitude() {
        return this.magnitude;
    }

    public int getEarthquakeId() {
        return this.earthquakeId;
    }
}
