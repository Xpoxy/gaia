package com.stellarith.gaia.sim.types;

import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Vec;
import com.stellarith.gaia.sim.registry.RegistrarAlreadyLockedException;
import com.stellarith.gaia.sim.registry.RegistrarNotLockedException;
import com.stellarith.gaia.sim.types.mut.AssociationMut;
import com.stellarith.gaia.sim.types.mut.NodeMut;
import com.stellarith.gaia.sim.types.mut.PlaceMut;
import com.stellarith.gaia.sim.types.mut.RoadMut;
import com.stellarith.math.Vector2;
import java.util.Iterator;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Node extends Place {
    private final Vector2 position;
    private final List<Road> connectedRoads;
    // ensure deferred immut state after building the roads:
    private boolean roadsBuilt;
    @Nullable
    private Association associated;

    public Node(
        String id,
        Vector2 position,
        Supplier<List<Road>> connectedRoadsConstructor
    ) {
        super(id);
        this.position = position;
        this.connectedRoads = connectedRoadsConstructor.get();
        this.roadsBuilt = false;
        this.associated = null;
    }

    public Node(String id, Vector2 position) {
        this(id, position, Vec::new);
    }

    public Node(String id, double latitude, double longitude) {
        this(id, new Vector2(latitude, longitude));
    }

    public void associate(Association place) {
        if (this.associated != null) {
            throw new RuntimeException(new Association.OccupiedException());
        }
        this.associated = place;
    }

    public boolean isAssociated() {
        return this.associated != null;
    }

    @Nullable
    public Association getAssociated() {
        return this.associated;
    }

    @Override
    public Vector2 getPosition() {
        return this.position;
    }

    public void buildRoad(Road road) {
        if (this.roadsBuilt) {
            throw new RuntimeException(new RegistrarAlreadyLockedException());
        }
        this.connectedRoads.push(road);
    }

    public void finalizeBuildingRoads() {
        this.roadsBuilt = true;
    }

    public boolean isConnectedTo(Road road) {
        for (Road connectedRoad : this.connectedRoads) {
            if (connectedRoad.equals(road)) {
                return true;
            }
        }
        return false;
    }

    public Iterator<Road> getConnectedRoads() {
        if (!this.roadsBuilt) {
            throw new RuntimeException(new RegistrarNotLockedException());
        }
        return this.connectedRoads.iterator();
    }

    public List<RoadMut> cloneConnectedRoadsMut(int generation) {
        List<RoadMut> muts = new Vec<>();
        for (Road connectedRoad : this.connectedRoads) {
            muts.push((RoadMut) connectedRoad.asMut(generation));
        }
        return muts;
    }

    public int getConnectedRoadCount() {
        return this.connectedRoads.length();
    }

    @NotNull
    @Override
    public List<Pair<String, Supplier<Object>>> getInfoFields() {
        var map = super.getInfoFields();
        map.push(Pair.of("node.position", this::getPosition));
        map.push(Pair.of("node.connection_count", this::getConnectedRoadCount));
        return map;
    }

    @Override
    public PlaceMut<?> newMut(int generation) {
        return new NodeMut(generation, this);
    }

    public @Nullable AssociationMut<?> getAssociationMut(int generation) {
        var assoc = this.getAssociated();
        if (assoc == null) {
            return null;
        }
        return (AssociationMut<?>) assoc.asMut(generation);
    }
}