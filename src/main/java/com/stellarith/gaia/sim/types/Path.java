package com.stellarith.gaia.sim.types;

import com.stellarith.collections.List;
import com.stellarith.collections.Vec;

public class Path<T> {
    private final List<Road> roads;
    private final T destination;

    public Path(T destination, Road... roads) {
        this.roads = new Vec<>(roads);
        this.destination = destination;
    }

    public void push(Road road) {
        var last = roads.last();
        if (!last.getStart().isConnectedTo(road) ||
            !last.getEnd().isConnectedTo(road)) {
            throw new RuntimeException(new Invalid());
        }
        this.roads.push(road);
    }

    public T getDestination() {
        return this.destination;
    }

    public double getDistance() {
        double dist = 0;
        for (Road road : this.roads) {
            dist += road.getLength();
        }
        return dist;
    }

    public static class Invalid extends Exception {}
}
