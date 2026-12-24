package com.stellarith.gaia.sim.types.mut;

import org.jetbrains.annotations.NotNull;

public interface Mutable<T> {
    @NotNull T asMut(int generation);

    T generateMut(int generation);

    boolean hasMut(int generation);

    void closeMut(int generation);

    void closeMuts();
}
