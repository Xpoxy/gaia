package com.stellarith.gaia.sim.types;

import com.stellarith.gaia.sim.types.mut.PlaceMut;
import com.stellarith.gaia.sim.types.mut.StorageMut;

public class Storage extends Association {
    public Storage(String id, String name, Node node) {
        super(id, name, node);
    }

    @Override
    public PlaceMut<?> newMut(int generation) {
        return new StorageMut(generation, this);
    }

    public Path getDistroPath() {
        return null;
    }
}
