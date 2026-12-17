package com.stellarith.gaia.sim.types;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.range.Defaulted;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;

public class EvacuationZone extends Association {
    private final int capacity;
    private final Defaulted<Integer> allocated;
    private final Defaulted<Integer> population;

    public EvacuationZone(String id, String name, int capacity, Node node) {
        super(id, name, node);
        this.capacity = capacity;
        this.allocated = Defaulted.of(0);
        this.population = Defaulted.of(0);
    }

    public int getPopulation() {
        return this.population.getValue();
    }

    // TODO: Bir depremde bir alana yerleştirilen toplam nüfus kapasitesinin en
    // az yüzde 90'ı ise (yerleşen × 10 ≥ kapasite × 9) alan o depremde
    // dolmuş sayılır. Her depremin ataması, tüm alanların kapasiteleri
    // başlangıç değerlerine döndürülerek yapılır

    public int setPopulationClamped(int population) {
        population = Math.min(this.getCapacity(), population);
        this.population.setValue(population);
        return population;
    }

    public int addPopulationClamped(int delta) {
        return this.setPopulationClamped(this.getPopulation() + delta);
    }

    public int getAllocated() {
        return this.allocated.getValue();
    }

    public int setAllocatedClamped(int allocated) {
        allocated = Math.min(this.getCapacity(), allocated);
        this.allocated.setValue(allocated);
        return allocated;
    }

    public int addAllocatedClamped(int delta) {
        return this.setAllocatedClamped(this.getAllocated() + delta);
    }

    public int getCapacity() {
        return this.capacity;
    }

    public int getRemainingCapacity() {
        return this.getCapacity() - this.getPopulation();
    }

    public int getRemainingAllocation() {
        return this.getRemainingCapacity() - this.getAllocated();
    }

    public boolean canFit(int population) {
        return this.getRemainingAllocation() >= population;
    }

    public boolean isFullyAllocated() {
        return !this.canFit(1);
    }

    @Override
    public void reset() {
        this.allocated.revert();
        this.population.revert();
    }

    @Override
    public @NotNull List<Pair<String, Supplier<Object>>> getInfoFields() {
        var map = super.getInfoFields();
        map.push(Pair.of("evac.capacity", this::getCapacity));
        map.push(Pair.of(
            "evac.allocated", () -> String.format(
                "%d (%.2f%%)",
                this.getAllocated(),
                (double) this.getAllocated() / (double) this.getCapacity() *
                100.0
            )
        ));
        map.push(Pair.of(
            "evac.population", () -> String.format(
                "%d (%.2f%%)",
                this.getPopulation(),
                (double) this.getPopulation() / (double) this.getCapacity() *
                100.0
            )
        ));
        return map;
    }
}
