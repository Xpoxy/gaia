package com.stellarith.gaia.sim.types;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.gaia.gui.Application;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.types.mut.AssociationMut;
import com.stellarith.gaia.sim.types.mut.DistrictMut;
import com.stellarith.math.Vector2;
import com.stellarith.range.Defaulted;
import com.stellarith.util.Opt;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class District extends Association {
    private final int population;

    public District(String id, String name, int population, Node node) {
        super(id, name, node);
        this.population = population;
    }

    /// Maximum population
    public int getPopulation() {
        return this.population;
    }

    public double getPopulationPercentageToEvacuate(
        double magnitude,
        Vector2 origin
    ) {
        double intensity = this.calculateImpactIntensity(magnitude, origin);
        if (intensity >= 6.0) {
            return 1.0;
        } else if (intensity >= 5.0) {
            return 0.6;
        } else if (intensity >= 4.0) {
            return 0.3;
        }
        return 0.0;
    }

    public double getPopulationPercentageToEvacuate(
        Earthquake earthquake
    ) {
        return this.getPopulationPercentageToEvacuate(
            earthquake.magnitude(),
            earthquake.position()
        );
    }

    public int getPopulationToEvacuate(double magnitude, Vector2 origin) {
        return (int) (this.getPopulationPercentageToEvacuate(
            magnitude,
            origin
        ) * this.getPopulation());
    }

    public int getPopulationToEvacuate(Earthquake earthquake) {
        return this.getPopulationToEvacuate(
            earthquake.magnitude(),
            earthquake.position()
        );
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

    public int getRemovedPopulation() {
        return this.population.getDefault() - this.population.getValue();
    }

    @Override
    public AssociationMut<? extends Association> newMut(int generation) {
        return new DistrictMut(generation, this);
    }

    @Override
    public boolean updateRoadVisualsOnHover() {
        return true;
    }

    @Override
    public boolean updateRoadVisualsOnSelect() {
        return true;
    }
}
