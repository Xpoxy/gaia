package com.stellarith.gaia.sim.types;

import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;

public class EvacuationZone extends Association {
    private final int capacity;

    public EvacuationZone(String id, String name, int capacity, Node node) {
        super(id, name, node);
        this.capacity = capacity;
    }

    public int getCapacity() {
        return this.capacity;
    }

    @Override
    public @NotNull List<Pair<String, Supplier<Object>>> getInfoFields() {
        var fields = super.getInfoFields();
        fields.push(Pair.of("evac.capacity", this::getCapacity));
        return fields;
    }
}
