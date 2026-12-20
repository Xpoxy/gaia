package com.stellarith.gaia.sim.types.mut;

import com.stellarith.collections.Visitor;
import com.stellarith.gaia.sim.types.Path;
import com.stellarith.gaia.sim.types.Storage;
import org.jetbrains.annotations.Nullable;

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

    @Nullable
    public Path getDistributionPath() {
        // TODO: implement
        return null;
    }
}
