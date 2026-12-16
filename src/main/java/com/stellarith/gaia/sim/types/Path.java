package com.stellarith.gaia.sim.types;

import com.stellarith.collections.DoublyLinkedList;
import org.jetbrains.annotations.Nullable;

public record Path(
    double distance,
    @Nullable
    DoublyLinkedList<Road> roads
)
{
    public static Path zero() {
        return new Path(0, null);
    }

    public static class LinkedBuilder {
        @Nullable
        private final Road road;
        private final double distance;
        private LinkedBuilder previous;

        private LinkedBuilder(
            LinkedBuilder previous,
            @Nullable Road road,
            double distance
        ) {
            this.previous = previous;
            this.road = road;
            this.distance = distance;
        }

        public LinkedBuilder(@Nullable Road road) {
            this.road = road;
            this.distance = road == null ? 0 : road.getLength();
        }

        public double getDistance() {
            return this.distance;
        }

        public LinkedBuilder push(Road road) {
            return new LinkedBuilder(
                this,
                road,
                this.distance + road.getLength()
            );
        }

        public Path build() {
            if (this.road == null) {
                return Path.zero();
            }
            DoublyLinkedList<Road> roads = new DoublyLinkedList<>();
            LinkedBuilder curr = this;
            while (curr != null) {
                if (curr.road != null) {
                    roads.pushFront(curr.road);
                }
                curr = curr.previous;
            }
            return new Path(this.distance, roads);
        }
    }

    public static class Invalid extends Exception {}
}
