package com.stellarith.gaia.sim.earthquake;

public class Scenario {
    private final String scenarioName;
    private final int gridSize;
    private final double[] magnitudes;
    private final int reinforcementCount;
    public double minLatitude;
    public double maxLatitude;
    public double minLongitude;
    public double maxLongitude;

    public Scenario(
        String scenarioName,
        int gridSize,
        double[] magnitudes,
        int reinforcementCount
    ) {
        this.scenarioName = scenarioName;
        this.gridSize = gridSize;
        this.magnitudes = magnitudes;
        this.reinforcementCount = reinforcementCount;
    }

    public String getScenarioName() {
        return this.scenarioName;
    }

    public int getGridSize() {
        return this.gridSize;
    }

    public double[] getMagnitudes() {
        return this.magnitudes;
    }

    public int getReinforcementCount() {
        return this.reinforcementCount;
    }
}
