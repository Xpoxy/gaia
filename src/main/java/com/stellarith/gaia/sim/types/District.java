package com.stellarith.gaia.sim.types;

import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.math.Vector2;
import com.stellarith.range.Defaulted;

public class District extends NamedPlace {
    private final Defaulted<Integer> population;

    public District(String id, String name, int population, Node node) {
        super(id, name, node);
        this.population = Defaulted.of(population);
    }

    public int getInitialPopulation() {
        return this.population.getDefault();
    }

    public int getPopulation() {
        return this.population.getValue();
    }

    public void setPopulation(int population) {
        this.population.setValue(Math.max(population, 0));
    }

    public void removePopulation(int population) {
        this.setPopulation(this.getPopulation() - population);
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
        return this.getEvacuatedPopulationPercentage(
            earthquake.getMagnitude(),
            earthquake.getPosition()
        );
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
