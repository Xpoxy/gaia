package com.stellarith.gaia.sim.types;

import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.math.Vector2;
import com.stellarith.range.Defaulted;
import com.stellarith.range.NonNegative;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Road extends Place {
    private final @NotNull Node start;
    private final @NotNull Node end;
    private final double length;
    private final double durability;
    private final Defaulted<Boolean> isDestroyed;
    private int startConnectionIndex;
    private int endConnectionIndex;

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
        this.isDestroyed = Defaulted.of(false);
        this.startConnectionIndex = -1;
        this.endConnectionIndex = -1;
    }

    public void setStartConnectionIndex(int index) {
        this.startConnectionIndex = index;
    }

    public void setEndConnectionIndex(int index) {
        this.endConnectionIndex = index;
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

    /// Whether this road would get destroyed if struct by an earthquake with
    /// `magnitude` on `origin`.
    public boolean wouldGetDestroyed(double magnitude, Vector2 origin) {
        return this.calculateImpactIntensity(magnitude, origin) >=
                this.getDurability();
    }

    /// Whether this road would get destroyed if struct by `earthquake`.
    public boolean wouldGetDestroyed(Earthquake earthquake) {
        return this.wouldGetDestroyed(
                earthquake.getMagnitude(),
                earthquake.getPosition()
        );
    }

    public void destroy() {
        this.start.disconnectRoad(this);
        this.end.disconnectRoad(this);
        this.isDestroyed.setValue(true);
        System.out.println(this + " destroyed");
    }

    public void strike(double magnitude, Vector2 origin) {
        if (this.isDestroyed.getValue()) {
            return;
        }

        System.out.println(this + " attempt struck");

        if (this.wouldGetDestroyed(magnitude, origin)) {
            this.destroy();
        }
    }

    @Override
    public void reset() {
        this.isDestroyed.revert();
    }

    public void strike(Earthquake earthquake) {
        this.strike(earthquake.getMagnitude(), earthquake.getPosition());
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
}
