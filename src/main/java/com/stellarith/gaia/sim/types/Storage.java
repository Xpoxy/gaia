package com.stellarith.gaia.sim.types;

import com.stellarith.collections.Visitor;

public class Storage extends Association {
    public Storage(String id, String name, Node node) {
        super(id, name, node);
    }

    public void updateIsolatedDistricts(Visitor<? super Node> visitor) {
        this.getNode().walkBfs(
            node -> {
                if (node.getAssociated() instanceof District district) {
                    district.cleanIsolation();
                }
                return false;
            }, visitor
        );
    }

    public void updateIsolatedDistricts() {
        this.updateIsolatedDistricts(Place.visitor());
    }
}
