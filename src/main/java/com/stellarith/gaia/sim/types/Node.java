package com.stellarith.gaia.sim.types;

import com.stellarith.math.Vector2;

public class Node extends Place {
    public final String id;
    public Vector2 position;

    public Node(String id, Vector2 position) {
        super(id);
        this.id = id;
        this.position = position;
    }

    public Node(String id, double latitude, double longitude) {
        this(id, new Vector2(latitude, longitude));
    }

    @Override
    public Vector2 getPosition() {
        return this.position;
    }
}
