package com.stellarith.gaia.sim.types.async;

public interface Awaitable {
    void blockOnAll();

    void blockOn(int index) throws IndexOutOfBoundsException;
}
