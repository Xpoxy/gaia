package com.stellarith.gaia.sim.types;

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

    private final List<Road> outboundRoads;
    private final List<Road> inboundRoads;
    private List<Road> initialOutboundRoads;
    private List<Road> initialInboundRoads;

    public Node(
        String id,
        Vector2 position,
        Supplier<List<Road>> connectedRoadsConstructor
    ) {
        super(id);
        this.position = position;
        this.outboundRoads = connectedRoadsConstructor.get();
        this.inboundRoads = connectedRoadsConstructor.get();
        this.initialOutboundRoads = null;
        this.initialInboundRoads = null;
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

    public void buildOutboundRoad(Road road) {
        if (this.initialOutboundRoads != null) {
            throw new RuntimeException(new RegistrarAlreadyLockedException());
        }
        this.connectOutboundRoad(road);
    }

    public void buildInboundRoad(Road road) {
        if (this.initialOutboundRoads != null) {
            throw new RuntimeException(new RegistrarAlreadyLockedException());
        }
        this.connectInboundRoad(road);
    }

    public void finalizeBuildingRoads() {
        if (this.initialOutboundRoads != null) {
            throw new RuntimeException(new RegistrarAlreadyLockedException());
        }
        this.initialOutboundRoads = (List<Road>) this.outboundRoads.clone();
        this.initialInboundRoads = (List<Road>) this.inboundRoads.clone();
    }

    public void connectOutboundRoad(Road road) {
        this.outboundRoads.push(road);
    }

    public void connectInboundRoad(Road road) {
        this.inboundRoads.push(road);
    }

    public boolean isConnectedTo(Road road) {
        for (Road connectedRoad : this.outboundRoads) {
            if (connectedRoad.equals(road)) {
                return true;
            }
        }
        for (Road connectedRoad : this.inboundRoads) {
            if (connectedRoad.equals(road)) {
                return true;
            }
        }
        return false;
    }

    public boolean disconnectRoad(Road road) {
        int i = 0;
        for (Road connectedRoad : this.outboundRoads) {
            if (connectedRoad.equals(road)) {
                this.outboundRoads.remove(NonNegative.of(i));
                return true;
            }
            i++;
        }
        i = 0;
        for (Road connectedRoad : this.inboundRoads) {
            if (connectedRoad.equals(road)) {
                this.inboundRoads.remove(NonNegative.of(i));
                return true;
            }
            i++;
        }
        return false;
    }

    public Iterator<Road> getOutboundRoads() {
        if (this.initialOutboundRoads == null) {
            throw new RuntimeException(new RegistrarNotLockedException());
        }
        return this.outboundRoads.iterator();
    }

    public Iterator<Road> getInboundRoads() {
        if (this.initialInboundRoads == null) {
            throw new RuntimeException(new RegistrarNotLockedException());
        }
        return this.outboundRoads.iterator();
    }
}
