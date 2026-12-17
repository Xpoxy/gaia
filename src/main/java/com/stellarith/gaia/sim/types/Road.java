package com.stellarith.gaia.sim.types;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.math.Vector2;
import com.stellarith.range.Defaulted;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Road extends Place {
    private final @NotNull Node start;
    private final @NotNull Node end;
    private final double length;
    private final double durability;
    private final Defaulted<Boolean> isFortified;
    private final Defaulted<Boolean> isDestroyed;
    private final Defaulted<Boolean> isCritical;

    public Road(
        @NotNull String id,
        @NotNull Node start,
        @NotNull Node end,
        double length,
        double durability
    ) {
        super(id);
        this.start = start;
        this.end = end;
        this.length = length;
        this.durability = durability;
        this.isFortified = Defaulted.of(false);
        this.isDestroyed = Defaulted.of(false);
        this.isCritical = Defaulted.of(false);
    }

    public boolean isFortified() {
        return this.isFortified.getValue();
    }

    public void fortify() {
        this.isFortified.setValue(true);
    }

    public boolean isCritical() {
        return this.isCritical.getValue();
    }

    public void markCritical() {
        this.isCritical.setValue(true);
    }

    public boolean isDestroyed() {
        return this.isDestroyed.getValue();
    }

    public Vector2 getMidpoint() {
        return this.start.getPosition().add(this.end.getPosition()).mul(0.5);
    }

    @Override
    public Vector2 getPosition() {
        return this.getMidpoint();
    }

    public boolean wouldGetDestroyed(double magnitude, Vector2 origin) {
        if (this.isFortified()) {
            return false;
        }
        return this.calculateImpactIntensity(magnitude, origin) >=
               this.getDurability();
    }

    /// Whether this road would get destroyed if struct by `earthquake`.
    public boolean wouldGetDestroyed(Earthquake earthquake) {
        return this.wouldGetDestroyed(
            earthquake.magnitude(),
            earthquake.position()
        );
    }

    public void destroy() {
        this.start.disconnectRoad(this);
        this.end.disconnectRoad(this);
        this.isDestroyed.setValue(true);
    }

    public void strike(double magnitude, Vector2 origin) {
        if (this.isDestroyed.getValue()) {
            return;
        }
        if (this.wouldGetDestroyed(magnitude, origin)) {
            this.destroy();
        }
    }

    public void strike(Earthquake earthquake) {
        this.strike(earthquake.magnitude(), earthquake.position());
    }

    public @NotNull Node getStart() {
        return this.start;
    }

    public @NotNull Node getEnd() {
        return this.end;
    }

    @Nullable
    public Node getOtherEnd(Node node) {
        if (this.getStart().equals(node)) {
            return this.getEnd();
        } else if (this.getEnd().equals(node)) {
            return this.getStart();
        }
        return null;
    }

    public double getLength() {
        return this.length;
    }

    public double getDurability() {
        return this.durability;
    }

    @Override
    public void reset() {
        this.isFortified.revert();
        this.isDestroyed.revert();
        this.isCritical.revert();
    }

    @Override
    public @NotNull List<Pair<String, Supplier<Object>>> getInfoFields() {
        var map = super.getInfoFields();
        map.push(Pair.of("road.start", () -> this.getStart().getId()));
        map.push(Pair.of("road.end", () -> this.getEnd().getId()));
        map.push(Pair.of("node.position", this::getPosition));
        map.push(Pair.of("road.length", this::getLength));
        map.push(Pair.of("road.durability", this::getDurability));
        map.push(Pair.of("road.is_fortified", this::isFortified));
        map.push(Pair.of("road.is_destroyed", this::isDestroyed));
        return map;
    }

    public boolean isCritical() {
        // TODO
        return false;
    }
}
