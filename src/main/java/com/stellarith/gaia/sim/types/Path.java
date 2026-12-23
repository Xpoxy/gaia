package com.stellarith.gaia.sim.types;

import com.stellarith.collections.DoublyLinkedList;
import com.stellarith.collections.List;
import com.stellarith.gaia.sim.types.mut.StorageMut;
import com.stellarith.range.NonNegative;
import com.stellarith.util.Opt;
import java.math.BigDecimal;
import java.util.Iterator;
import java.util.concurrent.atomic.AtomicInteger;
import org.jetbrains.annotations.Nullable;

public final class Path {
    private final double distance;
    @Nullable
    private final List<Road> roads;

    public Path(double distance, @Nullable List<Road> roads) {
        this.distance = distance;
        this.roads = roads;
    }

    public static Path zero() {
        return new Path(0, null);
    }

    public double getDistance() {
        return this.distance;
    }

    @Nullable
    public Iterator<Road> roads() {
        return Opt.map(this.roads, List::iterator);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Path path) {
            if (path.getDistance() != this.getDistance()) {
                return false;
            }
            AtomicInteger i = new AtomicInteger();
            return path.roads.all(r -> r.equals(path.roads.get(NonNegative.of(i.getAndIncrement()))));
        }
        return false;
    }

    @Override
    public String toString() {
        return "Path[" +
               "distance=" +
               this.distance +
               ", " +
               "roads=" +
               this.roads +
               ']';
    }

    public static class LinkedBuilder {
        @Nullable
        private final Road road;
        private double distance;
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

        public LinkedBuilder pushed(Road road) {
            return new LinkedBuilder(
                this,
                road,
                this.distance + road.getLength()
            );
        }

        public LinkedBuilder subtract(LinkedBuilder lesser) {
            LinkedBuilder curr = this;
            while (curr != null) {
                if (curr.road.equals(lesser.road)) {
                    this.distance -= curr.previous.getDistance();
                    curr.previous = null;
                    break;
                }
                curr = curr.previous;
            }
            return this;
        }

        public LinkedBuilder join(LinkedBuilder latter) {
            latter.previous = this;
            return latter;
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

    public record Edge(
        Node from,
        Node to,
        Path path
    )
    {
        public String toMiniString() {
            var assoc0 = this.from().getAssociated().getId();
            var assoc1 = this.to().getAssociated().getId();
            if (assoc1.compareTo(assoc0) < 0) {
                var tmp = assoc0;
                assoc0 = assoc1;
                assoc1 = tmp;
            }
            return "%s;%s;%s".formatted(
                assoc0,
                assoc1,
                BigDecimal
                    .valueOf(this.path().distance)
                    .stripTrailingZeros()
                    .toPlainString()
            );
        }
    }

    public static class Invalid extends Exception {}
}
