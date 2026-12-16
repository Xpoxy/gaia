package com.stellarith.gaia.sim.types;

import com.stellarith.collections.HashMap;
import com.stellarith.math.Vector2;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;

public abstract class Association extends Place {
    private final String name;
    private final Node node;

    protected Association(@NotNull String id, @NotNull String name, Node node) {
        super(id);
        this.name = name;
        this.node = node;
        this.node.associate(this);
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

    @Override
    public HashMap<String, Supplier<Object>> getInfoFields() {
        var map = super.getInfoFields();
        map.insert("association.name", this::getName);
        return map;
    }

    public static class OccupiedException extends Exception {}
}
