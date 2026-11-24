package com.stellarith.gaia.sim;

public class District extends Node {
    public int population;
    public int populationToEvacuate;

    public District(String id, double latitude, double longitude, int population, int populationToEvacuate) {
        super(id, latitude, longitude);
        this.population = population;
        this.populationToEvacuate = populationToEvacuate;
    }
}
