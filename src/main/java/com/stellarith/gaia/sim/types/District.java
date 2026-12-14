package com.stellarith.gaia.sim.types;

import com.stellarith.collections.Graph;
import com.stellarith.collections.HashMap;
import com.stellarith.collections.Pair;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.math.Dijkstra;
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
        System.out.println(this + ": cleaned isolation");
        this.isIsolated.setValue(false);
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
        return getEvacuatedPopulation(
                earthquake.getMagnitude(),
                earthquake.getPosition()
        );
    }

    public int evacuate(Registrar reg, int population) {
        while (population > 0) {
            EvacuationZone evac = this.getClosestEvacuationZone(reg);
            if (evac == null) {
                return population;
            }
            population -= evac.addPopulationClamped(population);
        }
        return 0;
    }

    public void strike(Registrar reg, Earthquake earthquake) {
        int evacPop = this.getEvacuatedPopulation(earthquake);
        this.setPopulation(this.getPopulation() - this.evacuate(reg, evacPop));
    }

    @Nullable
    public EvacuationZone getClosestEvacuationZone(Registrar reg) {
        HashMap<Node, Double> distances = Dijkstra.getShortestDistances(
                Graph.of(this.getNode(),
                        Node::getConnectedNodes
                ), reg
        );

        double shortest = Double.POSITIVE_INFINITY;
        EvacuationZone closest = null;

        for (Pair<Node, Double> next : distances) {
            Node node = next.left();
            double dist = next.right();

            if (node.getAssociated() instanceof EvacuationZone zone) {
                if (dist < shortest) {
                    shortest = dist;
                    closest = zone;
                }
            }
        }

        return closest;
    }
}
