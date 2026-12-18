package com.stellarith.gaia.sim.types;

import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Visitor;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;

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
    public @NotNull List<Pair<String, Supplier<Object>>> getInfoFields() {
        return super.getInfoFields();
    }

    public Path getDistroPath() {
        return null;
    }
}
