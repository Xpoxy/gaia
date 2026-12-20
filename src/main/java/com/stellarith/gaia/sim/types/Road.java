package com.stellarith.gaia.sim.types;

import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.types.mut.PlaceMut;
import com.stellarith.gaia.sim.types.mut.RoadMut;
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
    }

    public Vector2 getMidpoint() {
        return this.start.getPosition().add(this.end.getPosition()).mul(0.5);
    }

    @Override
    public Vector2 getPosition() {
        return this.getMidpoint();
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
    public @NotNull List<Pair<String, Supplier<Object>>> getInfoFields() {
        var fields = super.getInfoFields();
        fields.push(Pair.of("road.start", () -> this.getStart().getId()));
        fields.push(Pair.of("road.end", () -> this.getEnd().getId()));
        fields.push(Pair.of("node.position", this::getPosition));
        fields.push(Pair.of("road.length", this::getLength));
        fields.push(Pair.of("road.durability", this::getDurability));
        return fields;
    }

    @Override
    public PlaceMut<?> newMut(int generation) {
        return new RoadMut(generation, this);
    }
}
