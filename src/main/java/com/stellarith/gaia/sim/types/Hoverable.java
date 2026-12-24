package com.stellarith.gaia.sim.types;

public interface Hoverable<A> extends Infoable {
    boolean onHover(A arguments);

    byte updateVisualsOnHover();
}
