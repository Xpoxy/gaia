package com.stellarith.gaia.sim.earthquake;

import com.stellarith.collections.Vec;
import com.stellarith.gaia.Constants;
import com.stellarith.math.Vector2;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.logging.Logger;

public class Scenario {
    public static final Pattern LINE_PATTERN = Pattern.compile(
        "^\\s*(?<key>\\w+)\\s*=\\s*(?<value>.*?)\\s*$");
    public static final Logger logger = Logger.getLogger(Scenario.class.getName());

    private final String name;
    private final int gridSize;
    private final Vec<Double> magnitudes;
    private final int reinforcementCount;

    private final double minLatitude;
    private final double maxLatitude;
    private final double minLongitude;
    private final double maxLongitude;

    public Scenario(
        Path path,
        double minLatitude,
        double maxLatitude,
        double minLongitude,
        double maxLongitude
    ) {
        String scenarioName = "";
        int gridSize = 0;
        Vec<Double> magnitudes = new Vec<>();
        int reinforcementCount = 0;

        try {
            for (String line : Files.readAllLines(path)) {
                Matcher match = LINE_PATTERN.matcher(line);
                if (!match.matches()) {
                    continue;
                }

                String key = match.group("key");
                String value = match.group("value");

                switch (key) {
                    case "senaryo_adi" -> scenarioName = value;
                    case "izgara_boyutu" -> gridSize = Integer.parseInt(value);
                    case "risk_buyuklukleri" -> {
                        for (String mag : value.split("\\s*,\\s*")) {
                            magnitudes.push(Double.parseDouble(mag));
                        }
                    }
                    case "guclendirme_sayisi" ->
                        reinforcementCount = Integer.parseInt(value);
                    default -> {
                    }
                }
            }
        } catch (IOException e) {
            logger.log(
                Level.SEVERE,
                "Failed to load scenario from txt file: " + path,
                e
            );
        }

        this.name = scenarioName;
        this.gridSize = gridSize;
        this.magnitudes = magnitudes;
        this.reinforcementCount = reinforcementCount;
        this.minLatitude = minLatitude;
        this.maxLatitude = maxLatitude;
        this.minLongitude = minLongitude;
        this.maxLongitude = maxLongitude;
    }

    public String getName() {
        return this.name;
    }

    public int getGridSize() {
        return this.gridSize;
    }

    public Vec<Double> getMagnitudes() {
        return this.magnitudes;
    }

    public int getReinforcementCount() {
        return this.reinforcementCount;
    }

    public Vector2 toRealPosition(
        Vector2 gridPosition
    ) {
        return new Vector2(
            this.minLatitude +
            (this.maxLatitude - this.minLatitude) * gridPosition.x /
            (this.getGridSize() - 1),
            this.minLongitude +
            (this.maxLongitude - this.minLongitude) * gridPosition.y /
            (this.getGridSize() - 1)
        );
    }

    public double getMinLatitude() {
        return minLatitude;
    }

    public double getMaxLatitude() {
        return maxLatitude;
    }

    public double getMedianLatitude() {
        return (maxLatitude + minLatitude) / 2.0;
    }

    public double getMinLongitude() {
        return minLongitude;
    }

    public double getMaxLongitude() {
        return maxLongitude;
    }

    public double getMedianLongitude() {
        return (maxLongitude + minLongitude) / 2.0;
    }
}
