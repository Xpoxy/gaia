package com.stellarith.gaia.sim.types;

import com.stellarith.collections.DoublyLinkedList;
import com.stellarith.collections.List;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.registry.RegistrarAlreadyLockedException;
import com.stellarith.gaia.sim.registry.RegistrarNotLockedException;
import com.stellarith.math.Vector2;
import org.jetbrains.annotations.Nullable;

public class Node extends Place {
    private final Vector2 position;
    private final List<Road> connectedRoads;

    public Node(String id, Vector2 position) {
        super(id);
        this.position = position;
        this.connectedRoads = new DoublyLinkedList<>();
    }

    public Node(String id, double latitude, double longitude) {
        this(id, new Vector2(latitude, longitude));
    }

    @Override
    public Vector2 getPosition() {
        return this.position;
    }

    public void connectRoad(Registrar registrar, Road road)
        throws RegistrarAlreadyLockedException {
        if (registrar.isLocked()) {
            throw new RegistrarAlreadyLockedException();
        }
        this.connectedRoads.push(road);
    }

    @Nullable
    public List<Road> getConnectedRoads(Registrar registrar) {
        if (!registrar.isLocked()) {
            return null;
        }
        return this.connectedRoads;
    }
}
