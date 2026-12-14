package com.stellarith.gaia.sim.types;

import com.stellarith.collections.Graph;
import com.stellarith.collections.Pair;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public class Storage extends Association {
    public Storage(String id, String name, Node node) {
        super(id, name, node);
    }

    public void updateIsolatedDistricts(AtomicInteger refCount, int max) {
        /*
        this.getNode().walkBfs(node -> {
            if (node.getAssociated() instanceof District district) {
                district.cleanIsolation();

                District d = lastChecked.get();
                if (d != null && d.equals(district)) {
                    return true;
                }

                lastChecked.set(district);

                return refCount.getAndIncrement() >= max;
            }

            return false;
        });
         */

        // TODO: early exit
        this.getNode().walkBfs(node -> {
            if (node.getAssociated() instanceof District district) {
                district.cleanIsolation();
                return refCount.getAndIncrement() >= max;
            }

            return false;
        });
    }
}
