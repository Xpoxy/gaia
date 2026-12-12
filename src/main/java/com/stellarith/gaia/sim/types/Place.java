package com.stellarith.gaia.sim.types;

import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.math.EarthquakeMath;
import com.stellarith.math.Vector2;
import org.jetbrains.annotations.NotNull;

public abstract class Place {
    private final @NotNull String id;

    protected Place(@NotNull String id) {
        this.id = id;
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
            earthquake.getMagnitude(),
            earthquake.getPosition(),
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
}
