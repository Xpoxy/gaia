package com.stellarith.gaia.sim.types;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.Visitor;
import java.util.function.Supplier;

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

    @Override
    public HashMap<String, Supplier<Object>> getInfoFields() {
        var map = super.getInfoFields();
        return map;
    }
}
