package com.stellarith.starjust.render2d;

import com.stellarith.math.Vector2;
import org.jetbrains.annotations.Nullable;

public class Camera2D {
    @Nullable
    private World2D world;
    private Vector2 position;
    private Vector2 zoom;

    public Camera2D(Vector2 position, Vector2 zoom) {
        this.position = position;
        this.zoom = zoom;
    }

    public Camera2D() {
        this(Vector2.ZERO, Vector2.ONE);
    }

    public void setWorld(@Nullable World2D world) {
        this.world = world;
    }

    private void queueRepaint() {
        if (this.world == null) {
            return;
        }
        this.world.queueRepaint();
    }

    public Vector2 getPosition() {
        return position;
    }

    public void setPosition(Vector2 position) {
        this.position = position;
        this.queueRepaint();
    }

    public Vector2 getZoom() {
        return zoom;
    }

    public void setZoom(Vector2 zoom) {
        this.zoom = zoom;
        this.queueRepaint();
    }

    public Vector2 toScreenPosition(
        Vector2 halfScreenSize,
        Vector2 worldPosition
    ) {
        return worldPosition
            .add(this.position)
            .mul(this.zoom)
            .add(halfScreenSize);
    }

    public Vector2 toScreenScale(
        Vector2 worldScale
    ) {
        return worldScale.mul(this.zoom);
    }
}
