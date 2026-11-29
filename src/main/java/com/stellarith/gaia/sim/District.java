package com.stellarith.gaia.sim;

public class District {
    public Node node;
    public int population;
    public int populationToEvacuate;

    public District(Node node, int population, int populationToEvacuate) {
        this.node = node;

        // can't rescue more than what we have :p
        if (populationToEvacuate > population) {
            populationToEvacuate = population;
        }

        this.population = population;
        this.populationToEvacuate = populationToEvacuate;
    }
}
