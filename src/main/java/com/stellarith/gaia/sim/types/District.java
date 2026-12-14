package com.stellarith.gaia.sim.types;

import com.stellarith.collections.Graph;
import com.stellarith.collections.HashMap;
import com.stellarith.collections.Pair;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.math.Dijkstra;
import com.stellarith.math.Vector2;
import com.stellarith.range.Defaulted;

import java.util.Iterator;
import java.util.function.Predicate;

public class District extends NamedPlace {
    private final Defaulted<Integer> population;

    public District(String id, String name, int population, Node node) {
        super(id, name, node);
        this.population = Defaulted.of(population);
    }

    private static Predicate<Node> validateEvacuationZone(Registrar reg) {
        return node -> {
            NamedPlace namedPlaceAtNode = reg.getNamedPlace(node.getId());

            if (!(namedPlaceAtNode instanceof EvacuationZone evacuationZone)) {
                return false;
            }

            return !evacuationZone.isFull();
        };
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
        return getEvacuatedPopulation(earthquake.getMagnitude(), earthquake.getPosition());
    }

    public EvacuationZone getClosestEvacuationZone(Registrar reg) {
        Node sourceNode = this.getNode();
        Graph.Node<Node> sourceNodeInGraph = Graph.of(sourceNode, Node::getConnectedNodes);

        HashMap<String, Double> distances =
                Dijkstra.getShortestDistances(sourceNodeInGraph, reg);

        String closestId = null;
        double shortest = Double.POSITIVE_INFINITY;

        for (Pair<String, Double> next : distances) {
            Node node = reg.getNode(next.left());
            if (!validateEvacuationZone(reg).test(node)) {
                continue;
            }

            if (next.right() < shortest) {
                shortest = next.right();
                closestId = next.left();
            }
        }

        return closestId == null ? null : reg.getEvacuationZone(reg.getNamedPlace(closestId).getId());
    }
}
