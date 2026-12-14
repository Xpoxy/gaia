package com.stellarith.gaia.sim.types;

import com.stellarith.range.Defaulted;

public class EvacuationZone extends Association {
    private final Defaulted<Integer> capacity;
    private final Defaulted<Integer> population;

    public EvacuationZone(String id, String name, int capacity, Node node) {
        super(id, name, node);
        this.capacity = Defaulted.of(capacity);
        this.population = Defaulted.of(0);
    }

    public int getPopulation() {
        return this.population.getValue();
    }

    // TODO: Bir depremde bir alana yerleştirilen toplam nüfus kapasitesinin en
    // az yüzde 90'ı ise (yerleşen × 10 ≥ kapasite × 9) alan o depremde
    // dolmuş sayılır. Her depremin ataması, tüm alanların kapasiteleri
    // başlangıç değerlerine döndürülerek yapılır

    public void setPopulation(int population) throws IllegalArgumentException {
        if (population > this.getCapacity()) {
            throw new IllegalArgumentException();
        }
        this.population.setValue(population);
    }

    public int setPopulationClamped(int population) {
        int added = Math.min(this.getCapacity(), population);
        this.population.setValue(added);
        return added;
    }

    public void addPopulation(int delta) throws IllegalArgumentException {
        this.setPopulation(this.getPopulation() + delta);
    }

    public int addPopulationClamped(int delta) {
        return this.setPopulationClamped(this.getPopulation() + delta);
    }

    public int getInitialCapacity() {
        return this.capacity.getDefault();
    }

    public int getCapacity() {
        return this.capacity.getValue();
    }

    public boolean isFull() {
        return this.getCapacity() <= this.getPopulation();
    }

    public int getRemainingCapacity() {
        return this.getCapacity() - this.getPopulation();
    }

    @Override
    public void reset() {
        this.capacity.revert();
        this.population.revert();
    }
}
