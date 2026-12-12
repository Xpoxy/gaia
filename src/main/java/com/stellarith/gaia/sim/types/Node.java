package com.stellarith.gaia.sim.types;

import com.stellarith.collections.Iterators;
import com.stellarith.collections.List;
import com.stellarith.collections.Vec;
import com.stellarith.gaia.sim.registry.Registrar;
import com.stellarith.gaia.sim.registry.RegistrarAlreadyLockedException;
import com.stellarith.gaia.sim.registry.RegistrarNotLockedException;
import com.stellarith.math.Vector2;
import com.stellarith.range.NonNegative;
import java.util.Iterator;
import java.util.function.Supplier;

public class Node extends Place {
    private final Vector2 position;
    private final List<Road> connectedRoads;
    private List<Road> initialConnectedRoads;

    public Node(
        String id,
        Vector2 position,
        Supplier<List<Road>> connectedRoadsConstructor
    ) {
        super(id);
        this.position = position;
        this.connectedRoads = connectedRoadsConstructor.get();
        this.initialConnectedRoads = null;
    }

    public Node(String id, Vector2 position) {
        this(id, position, Vec::new);
    }

    public Node(String id, double latitude, double longitude) {
        this(id, new Vector2(latitude, longitude));
    }

    @Override
    public Vector2 getPosition() {
        return this.position;
    }

    public void buildRoad(Road road) {
        if (this.initialConnectedRoads != null) {
            throw new RuntimeException(new RegistrarAlreadyLockedException());
        }
        this.connectRoad(road);
    }

    public void finalizeBuildingRoads() {
        if (this.initialConnectedRoads != null) {
            throw new RuntimeException(new RegistrarAlreadyLockedException());
        }
        this.initialConnectedRoads = (List<Road>) this.connectedRoads.clone();
    }

    public void connectRoad(Road road) {
        this.connectedRoads.push(road);
    }

    public void disconnectRoad(NonNegative<Integer> index) {
        this.connectedRoads.remove(index);
    }

    public boolean isConnectedTo(Road road) {
        for (Road connectedRoad : this.connectedRoads) {
            if (connectedRoad.equals(road)) {
                return true;
            }
        }
        return false;
    }

    public boolean disconnectRoad(Road road) {
        int i = 0;
        for (Road connectedRoad : this.connectedRoads) {
            if (connectedRoad.equals(road)) {
                this.disconnectRoad(NonNegative.of(i));
                return true;
            }
            i++;
        }
        return false;
    }

    public Iterator<Road> getConnectedRoads() {
        if (this.initialConnectedRoads == null) {
            throw new RuntimeException(new RegistrarNotLockedException());
        }
        return this.connectedRoads.iterator();
    }

    public Iterator<Node> getConnectedNodes() {
        return Iterators.map(this.getConnectedRoads(), Road::getEnd);
    }
}