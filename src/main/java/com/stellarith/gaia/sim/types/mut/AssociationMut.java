package com.stellarith.gaia.sim.types.mut;

import com.stellarith.gaia.sim.types.Association;
import com.stellarith.gaia.sim.types.Node;

public abstract class AssociationMut<T extends Association>
    extends PlaceMut<T>
{
    private final NodeMut node;

    public AssociationMut(int generation, T template) {
        super(generation, template);
        this.node = (NodeMut) template.getNode().asMut(generation);
    }

    public NodeMut getNode() {
        return this.node;
    }

    public Node getNodeImmutable() {
        return this.node.asImmutable();
    }
}
