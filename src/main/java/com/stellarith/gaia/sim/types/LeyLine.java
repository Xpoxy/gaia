package com.stellarith.gaia.sim.types;

import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Vec;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.SimulationRound;
import com.stellarith.gaia.sim.types.mut.PlaceMut;
import com.stellarith.math.Vector2;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;

public class LeyLine extends Place implements Selectable<SimulationRound> {
    private final Vector2 position;
    private final int range;

    public LeyLine(int id, Vector2 position, int range) {
        super(Integer.toString(id));
        this.position = position;
        this.range = range;
    }

    @Override
    public Vector2 getPosition() {
        return this.position;
    }

    @Override
    public PlaceMut<?> newMut(int generation) {
        throw new RuntimeException("Ley lines cannot be mutated");
    }

    public int getIdInt() {
        return Integer.parseInt(super.getId());
    }

    @Override
    public @NotNull List<Pair<String, Supplier<Object>>> getInfoFields() {
        List<Pair<String, Supplier<Object>>> map = new Vec<>();
        map.push(Pair.of(
            "earthquake.ids",
            () -> String.format("%d (+ %d)", this.getIdInt(), this.range)
        ));
        map.push(Pair.of("node.position", this::getPosition));
        return map;
    }

    @Override
    public byte updateVisualsOnHover() {
        return Visuality.none();
    }

    @Override
    public boolean onHover(SimulationRound arguments) {
        return true;
    }

    @Override
    public byte updateVisualsOnSelect() {
        return Visuality.none();
    }

    @Override
    public boolean onSelect(SimulationRound round) {
        Earthquake.promptAndStrike(
            round,
            this.getIdInt(),
            this.getIdInt() + this.range
        );
        return false;
    }
}
