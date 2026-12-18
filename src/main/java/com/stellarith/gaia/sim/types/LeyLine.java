package com.stellarith.gaia.sim.types;

import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Vec;
import com.stellarith.gaia.gui.Application;
import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.math.Vector2;
import com.stellarith.range.NonNegative;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;

public class LeyLine extends Place {
    private final Simulation sim;
    private final Vector2 position;
    private final int range;

    public LeyLine(Simulation sim, int id, Vector2 position, int range) {
        super(Integer.toString(id));
        this.sim = sim;
        this.position = position;
        this.range = range;
    }

    @Override
    public Vector2 getPosition() {
        return this.position;
    }

    public int getIdInt() {
        return Integer.parseInt(super.getId());
    }

    public void strike(Simulation sim, double mag) {
        sim.strike(new Earthquake(this.getPosition(), mag));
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
    public boolean onSelect() {
        var win = Application.getSimWindow();
        var trans = Application.getTranslator();
        win
            .askForRangedInteger(this.getIdInt(), this.getIdInt() + this.range)
            .ifPresent(id -> win
                .askForBoolean(trans.translate("earthquake.ask_reset_first"))
                .ifPresent(resetFirst -> {
                    if (resetFirst) {
                        this.sim.reset();
                    }

                    var mags = this.sim.getScenario().getMagnitudes();
                    this.sim.strike(new Earthquake(
                        this.position,
                        mags.get(NonNegative.of(id % mags.length()))
                    ));
                    this.sim.blockOnJobs();
                }));
        return false;
    }
}
