package com.stellarith.gaia.sim.types;

import com.stellarith.math.Vector2;
import org.jetbrains.annotations.NotNull;

public abstract class NamedPlace extends Place {
    private final String name;
    private final Node node;

    protected NamedPlace(@NotNull String id, @NotNull String name, Node node) {
        super(id);
        this.name = name;
        this.node = node;
    }

    public Node getNode() {
        return this.node;
    }

    public String getName() {
        return this.name;
    }

    @Override
    public Vector2 getPosition() {
        return this.getNode().getPosition();
    }
}
