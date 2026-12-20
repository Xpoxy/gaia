package com.stellarith.gaia.sim.types.mut;

import org.jetbrains.annotations.NotNull;

public interface Mutable<T> {
    @NotNull T asMut(int generation);

    Generation<T> generateMut();

    boolean hasMut(int generation);

    void closeMut(int generation);

    void closeMuts();

    record Generation<T>(
        int generation,
        T mut
    ) {}
}
