package com.stellarith.gaia.sim.types.mut;

import com.stellarith.collections.Visitor;
import com.stellarith.gaia.sim.types.Storage;

public class StorageMut extends AssociationMut<Storage> {
    public StorageMut(int generation, Storage template) {
        super(generation, template);
    }

    @Override
    public void reset() {
    }

    public void updateIsolatedDistricts(Visitor<? super NodeMut> visitor) {
        this.getNode().walkBfs(
            node -> {
                if (node.getAssociated() instanceof DistrictMut district) {
                    district.touchIsolated(false);
                }
                return false;
            }, visitor
        );
    }

    public void updateIsolatedDistricts() {
        this.updateIsolatedDistricts(NodeMut.visitor());
    }
}
