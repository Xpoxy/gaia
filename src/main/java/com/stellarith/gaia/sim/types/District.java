package com.stellarith.gaia.sim.types;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.gaia.gui.Application;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.math.Vector2;
import com.stellarith.range.Defaulted;
import com.stellarith.util.Opt;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class District extends Association {
    private final Defaulted<Integer> population;
    private final Defaulted<Boolean> isIsolated;
    private final Defaulted<@Nullable Pair<EvacuationZone, Path>> evacuatedTo;

    public District(String id, String name, int population, Node node) {
        super(id, name, node);
        this.population = Defaulted.of(population);
        this.isIsolated = Defaulted.of(true);
        this.evacuatedTo = Defaulted.of(null);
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

    public void evacuate(int population) {
        Pair<EvacuationZone, Path> evac = this.getBestEvacuationZone();
        this.evacuatedTo.setValue(evac);
        if (evac == null) {
            return;
        }
        EvacuationZone dest = evac.key();
        dest.addPopulationClamped(population);
        this.removePopulation(population);
    }

    public void strike(Earthquake earthquake) {
        int evacPop = this.getEvacuatedPopulation(earthquake);
        this.evacuate(evacPop);
    }

    @Nullable
    public Pair<EvacuationZone, Path> getBestEvacuationZone() {
        HashMap<Node, Path> distances = this.getNode().getShortestDistances();

        double shortest = Double.POSITIVE_INFINITY;
        EvacuationZone bestNode = null;
        Path bestPath = null;

        for (Pair<Node, Path> next : distances) {
            Node node = next.left();
            Path path = next.right();
            double dist = path.distance();

            if (node.getAssociated() instanceof EvacuationZone zone &&
                zone.canFit(this.getPopulation())) {
                if (dist < shortest) {
                    shortest = dist;
                    bestNode = zone;
                    bestPath = path;
                }
            }
        }

        if (bestNode == null) {
            return null;
        }

        bestNode.addAllocatedClamped(this.getPopulation());
        return Pair.of(bestNode, bestPath);
    }

    public boolean isEmpty() {
        return this.getPopulation() <= 0;
    }

    @Override
    public void reset() {
        this.population.revert();
        this.isIsolated.revert();
        this.evacuatedTo.revert();
    }

    public int getEvacuatedPopulation() {
        return this.population.getDefault() - this.population.getValue();
    }

    @Override
    public @NotNull List<Pair<String, Supplier<Object>>> getInfoFields() {
        var map = super.getInfoFields();
        map.push(Pair.of("district.population", this::getPopulation));
        map.push(Pair.of(
            "district.is_isolated",
            () -> Application
                .getTranslator()
                .translate(this.isIsolated() ? "yes" : "no")
        ));
        map.push(Pair.of(
            "district.evacuated_population",
            this::getEvacuatedPopulation
        ));
        map.push(Pair.of(
            "district.evacuated_to", () -> {
                var evac = this.evacuatedTo.getValue();
                return evac == null ? "-" : evac.key().getId();
            }
        ));
        map.push(Pair.of(
            "district.evacuation_distance", () -> {
                var evac = this.evacuatedTo.getValue();
                return evac == null ? "-" : evac.value().distance();
            }
        ));
        return map;
    }
}
