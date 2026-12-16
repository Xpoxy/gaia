package com.stellarith.gaia.sim.types;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.Pair;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.math.Vector2;
import com.stellarith.range.Defaulted;
import org.jetbrains.annotations.Nullable;

public class District extends Association {
    private final Defaulted<Integer> population;
    private final Defaulted<Boolean> isIsolated;

    public District(String id, String name, int population, Node node) {
        super(id, name, node);
        this.population = Defaulted.of(population);
        this.isIsolated = Defaulted.of(true);
    }

    public void markIsolated() {
        this.isIsolated.revert();
    }

    public void cleanIsolation() {
        this.isIsolated.setValue(false);
    }

    public boolean isIsolated() {
        return this.isIsolated.getValue();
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
            earthquake.magnitude(),
            earthquake.position()
        );
    }

    public int getEvacuatedPopulation(double magnitude, Vector2 origin) {
        return (int) (this.getEvacuatedPopulationPercentage(magnitude, origin) *
                      this.getPopulation());
    }

    public int getEvacuatedPopulation(Earthquake earthquake) {
        return getEvacuatedPopulation(
            earthquake.magnitude(),
            earthquake.position()
        );
    }

    @Nullable
    public EvacuationZone evacuate(int population) {
        EvacuationZone evac = this.getBestEvacuationZone();
        if (evac == null) {
            return null;
        }
        evac.addPopulationClamped(population);
        this.removePopulation(population);
        return evac;
    }

    @Nullable
    public EvacuationZone strike(Earthquake earthquake) {
        int evacPop = this.getEvacuatedPopulation(earthquake);
        return this.evacuate(evacPop);
    }

    @Nullable
    public EvacuationZone getBestEvacuationZone() {
        HashMap<Node, Double> distances = this.getNode().getShortestDistances();

        double shortest = Double.POSITIVE_INFINITY;
        EvacuationZone best = null;

        for (Pair<Node, Double> next : distances) {
            Node node = next.left();
            double dist = next.right();

            if (node.getAssociated() instanceof EvacuationZone zone &&
                zone.canFit(this.getPopulation())) {
                if (dist < shortest) {
                    shortest = dist;
                    best = zone;
                }
            }
        }

        if (best != null) {
            best.addAllocatedClamped(this.getPopulation());
        }

        return best;
    }

    public boolean isEmpty() {
        return this.getPopulation() <= 0;
    }

    @Override
    public void reset() {
        this.population.revert();
        this.isIsolated.revert();
    }
}
