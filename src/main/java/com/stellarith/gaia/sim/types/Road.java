package com.stellarith.gaia.sim.types;

import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.math.EarthquakeMath;
import com.stellarith.math.Vector2;
import org.jetbrains.annotations.NotNull;

public record Road(
    @NotNull
    String id,
    @NotNull
    Node start,
    @NotNull
    Node end,
    double length,
    double durability
)
{
    public Vector2 getMidpoint() {
        return this.start.point.add(this.end.point).mul(0.5);
    }

    /// Whether this road would get destroyed if struct by an earthquake with
    /// `magnitude` on `origin`.
    public boolean wouldGetDestroyed(double magnitude, Vector2 origin) {
        return EarthquakeMath.calculateImpactIntensity(
            magnitude,
            origin,
            this.getMidpoint()
        ) >= this.durability();
    }

    /// Whether this road would get destroyed if struct by `earthquake`.
    public boolean wouldGetDestroyed(Earthquake earthquake) {
        return this.wouldGetDestroyed(
            earthquake.getMagnitude(),
            earthquake.getPoint()
        );
    }
}
