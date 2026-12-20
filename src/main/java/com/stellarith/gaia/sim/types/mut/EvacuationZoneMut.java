package com.stellarith.gaia.sim.types.mut;

import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.gaia.sim.types.EvacuationZone;
import com.stellarith.range.Defaulted;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;

public class EvacuationZoneMut extends AssociationMut<EvacuationZone> {
    private static final double FULLNESS_FACTOR = 0.9;

    private final Defaulted<Integer> allocated;
    private final Defaulted<Integer> population;

    public EvacuationZoneMut(int generation, EvacuationZone template) {
        super(generation, template);
        this.allocated = Defaulted.of(0);
        this.population = Defaulted.of(0);
    }

    @Override
    public void reset() {
        this.allocated.revert();
        this.population.revert();
    }

    public int getAllocated() {
        return this.allocated.getValue();
    }

    protected int setAllocated(int allocated) {
        int real = Math.clamp(allocated, 0, this.asImmutable().getCapacity());
        this.allocated.setValue(real);
        return real;
    }

    public int addAllocated(int delta) {
        return this.setAllocated(this.getAllocated() + delta);
    }

    public int getPopulation() {
        return this.population.getValue();
    }

    protected int setPopulation(int population) {
        int real = Math.clamp(
            population, 0, Math.min(
                this.getAllocated(),
                (int) (this.asImmutable().getCapacity() * FULLNESS_FACTOR)
            )
        );
        this.population.setValue(real);
        return real;
    }

    /// The `FULLNESS_FACTOR = 0.9` is applied here.
    public int addPopulation(int delta) {
        return this.setPopulation(this.getPopulation() + delta);
    }

    public int getRemainingCapacity() {
        return this.asImmutable().getCapacity() - this.getPopulation();
    }

    public boolean isFullyPopulated() {
        return (int) (this.asImmutable().getCapacity() * FULLNESS_FACTOR) <=
               this.getPopulation();
    }

    public int getRemainingAllocation() {
        return this.getRemainingCapacity() - this.getAllocated();
    }

    public boolean canAllocate(int population) {
        return this.getRemainingAllocation() >= population;
    }

    public boolean isFullyAllocated() {
        return !this.canAllocate(1);
    }

    @Override
    public @NotNull List<Pair<String, Supplier<Object>>> getInfoFields() {
        var fields = this.asImmutable().getInfoFields();
        fields.push(Pair.of(
            "evac.allocated", () -> String.format(
                "%d (%.2f%%)",
                this.getAllocated(),
                (double) this.getAllocated() /
                (double) this.asImmutable().getCapacity() * 100.0
            )
        ));
        fields.push(Pair.of(
            "evac.population", () -> String.format(
                "%d (%.2f%%)",
                this.getPopulation(),
                (double) this.getPopulation() /
                (double) this.asImmutable().getCapacity() * 100.0
            )
        ));
        return fields;
    }
}
