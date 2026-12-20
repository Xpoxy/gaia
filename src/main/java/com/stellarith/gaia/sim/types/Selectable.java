package com.stellarith.gaia.sim.types;

public interface Selectable<A> extends Hoverable<A> {
    public byte updateVisualsOnSelect();

    public boolean onSelect(A arguments);
}
