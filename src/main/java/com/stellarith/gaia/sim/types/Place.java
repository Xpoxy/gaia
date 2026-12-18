package com.stellarith.gaia.sim.types;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Vec;
import com.stellarith.collections.Visitor;
import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.hash.Hasher;
import com.stellarith.hash.Hashers;
import com.stellarith.math.EarthquakeMath;
import com.stellarith.math.Vector2;
import java.util.function.Function;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;

public abstract class Place {
    public static final Hasher<Place> HASHER = new Hasher<>() {
        @Override
        public int hash(Place value) {
            return Hashers.STRING.hash(value.getId());
        }

        @Override
        public boolean similar(Place lhs, Place rhs) {
            return lhs.equals(rhs);
        }
    };

    private final @NotNull String id;

    protected Place(@NotNull String id) {
        this.id = id;
    }

    public static Visitor<Place> visitor() {
        return new Visitor<>() {
            private final HashMap<Place, Boolean> visited = new HashMap<>(HASHER);

            @Override
            public void visit(Place r) {
                visited.insert(r, true);
            }

            @Override
            public boolean hasVisited(Place r) {
                return visited.containsKey(r);
            }
        };
    }

    public static Supplier<Visitor<Place>> sharedVisitorFactory() {
        final HashMap<Place, Boolean> visited = new HashMap<>(HASHER);
        final Object lock = new Object();

        return () -> new Visitor<>() {
            @Override
            public void visit(Place r) {
                synchronized (lock) {
                    visited.insert(r, true);
                }
            }

            @Override
            public boolean hasVisited(Place r) {
                synchronized (lock) {
                    return visited.containsKey(r);
                }
            }
        };
    }

    public @NotNull String getId() {
        return this.id;
    }

    public abstract Vector2 getPosition();

    public void reset() {
    }

    public double calculateImpactIntensity(double magnitude, Vector2 origin) {
        return EarthquakeMath.calculateImpactIntensity(
            magnitude,
            origin,
            this.getPosition()
        );
    }

    public double calculateImpactIntensity(Earthquake earthquake) {
        return EarthquakeMath.calculateImpactIntensity(
            earthquake.magnitude(),
            earthquake.position(),
            this.getPosition()
        );
    }

    @Override
    public String toString() {
        return "Place{" + this.id + '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Place place) {
            return this.id.equals(place.id);
        }
        return false;
    }

    @NotNull
    public List<Pair<String, Supplier<Object>>> getInfoFields() {
        List<Pair<String, Supplier<Object>>> fields = new Vec<>();
        fields.push(Pair.of("place.id", this::getId));
        return fields;
    }

    public boolean updateRoadVisualsOnHover() {
        return false;
    }

    public boolean updateRoadVisualsOnSelect() {
        return false;
    }

    public boolean onSelect() {
        return true;
    }
}
