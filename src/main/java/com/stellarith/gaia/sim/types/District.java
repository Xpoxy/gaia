package com.stellarith.gaia.sim.types;

import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.math.Vector2;

public final class District extends NamedPlace {
    private final int population;

    public District(String id, String name, int population, Node node) {
        super(id, name, node);
        this.population = population;
    }

    public int getPopulation() {
        return this.population;
    }

    public double getEvacuatedPopulationPercentage(
        double magnitude,
        Vector2 origin
    ) {
        double intensity = this.calculateImpactIntensity(magnitude, origin);
        if (intensity >= 6.0) {
            return 1.0;
        } else if (intensity >= 5.0) {
            return 0.6;
        } else if (intensity >= 4.0) {
            return 3.0;
        }
        return 0.0;
    }

    public double getEvacuatedPopulationPercentage(
        Earthquake earthquake
    ) {
        double intensity = this.calculateImpactIntensity(earthquake);
        if (intensity >= 6.0) {
            return 1.0;
        } else if (intensity >= 5.0) {
            return 0.6;
        } else if (intensity >= 4.0) {
            return 3.0;
        }
        return 0.0;
    }

    public int getEvacuatedPopulation(double magnitude, Vector2 origin) {
        return (int) (this.getEvacuatedPopulationPercentage(magnitude, origin) *
                      this.getPopulation());
    }

    public int getEvacuatedPopulation(Earthquake earthquake) {
        return (int) (this.getEvacuatedPopulationPercentage(earthquake) *
                      this.getPopulation());
    }
}
