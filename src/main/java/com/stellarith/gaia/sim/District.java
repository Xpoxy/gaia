package com.stellarith.gaia.sim;

public class District extends Node {
    public int population;
    public int populationToEvacuate;

    public District(String id, double latitude, double longitude, int population, int populationToEvacuate) {
        super(id, latitude, longitude);

        // can't rescue more than what we have :p
        if (populationToEvacuate > population) {
            populationToEvacuate = population;
        }

        this.population = population;
        this.populationToEvacuate = populationToEvacuate;
    }
}
