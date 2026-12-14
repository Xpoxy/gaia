package com.stellarith.gaia.sim.types;

import java.util.concurrent.atomic.AtomicInteger;

public class Storage extends Association {
    public Storage(String id, String name, Node node) {
        super(id, name, node);
    }

    public void updateIsolatedDistricts(AtomicInteger refCount, int max) {
        // TODO: better early exit
        this.getNode().walkBfs(node -> {
            if (node.getAssociated() instanceof District district) {
                district.cleanIsolation();
                return refCount.getAndIncrement() >= max;
            }
            return false;
        });
    }
}
