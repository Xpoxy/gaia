package com.stellarith.render2d;

import com.stellarith.math.Vector2;

public class Camera2D {
    private Vector2 position;
    private Vector2 zoom;

    public Camera2D(Vector2 position, Vector2 zoom) {
        this.position = position;
        this.zoom = zoom;
    }

    public Camera2D() {
        this(Vector2.ZERO, Vector2.ONE);
    }

    public Vector2 getPosition() {
        return position;
    }

    public void setPosition(Vector2 position) {
        this.position = position;
    }

    public Vector2 getZoom() {
        return zoom;
    }

    public void setZoom(Vector2 zoom) {
        this.zoom = zoom;
    }

    public Vector2 toScreenPosition(
        Vector2 halfScreenSize,
        Vector2 worldPosition
    ) {
        return worldPosition
            .mul(this.zoom)
            .translate(this.position)
            .translate(halfScreenSize);
    }

    public Vector2 toScreenScale(
        Vector2 worldScale
    ) {
        return worldScale.mul(this.zoom);
    }
}
