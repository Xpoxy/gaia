package com.stellarith.starjust.render2d;

import com.stellarith.collections.Vec;
import com.stellarith.math.Vector2;
import java.util.function.Consumer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Sculpture2D<R> {
    private final Vec<Instance> instances;
    @Nullable
    private World2D<R> world;
    private Renderer2D<R> renderer;
    private boolean isVisible;

    public Sculpture2D(Renderer2D<R> renderer) {
        this.instances = new Vec<>();
        this.renderer = renderer;
        this.isVisible = true;
        this.world = null;
    }

    public void setWorld(@NotNull World2D<R> world) {
        this.world = world;
    }

    public Renderer2D<R> getRenderer() {
        return renderer;
    }

    public void setRenderer(Renderer2D<R> renderer) {
        this.renderer = renderer;
        this.queueRepaint();
    }

    private void queueRepaint() {
        if (this.world == null) {
            return;
        }
        this.world.queueRepaint();
    }

    public void forInstances(Consumer<Instance> f) {
        for (Instance instance : this.instances) {
            f.accept(instance);
        }
    }

    public Instance instantiate() {
        Instance inst = new Instance(this);
        this.instances.push(inst);
        return inst;
    }

    public boolean isVisible() {
        return this.isVisible;
    }

    public void setVisible(boolean isVisible) {
        this.isVisible = isVisible;
        this.queueRepaint();
    }

    public static class Instance {
        private final Sculpture2D sculpture;
        private Vector2 position;
        private double rotation;
        private Vector2 scale;

        public Instance(
            Sculpture2D sculpture,
            Vector2 position,
            double rotation,
            Vector2 scale
        ) {
            this.sculpture = sculpture;
            this.position = position;
            this.rotation = rotation;
            this.scale = scale;
        }

        public Instance(Sculpture2D sculpture) {
            this(sculpture, Vector2.ZERO, 0.0, Vector2.ONE);
        }

        public Sculpture2D getSculpture() {
            return sculpture;
        }

        public Vector2 getScale() {
            return scale;
        }

        public void setScale(Vector2 scale) {
            this.scale = scale;
            this.sculpture.queueRepaint();
        }

        public double getRotation() {
            return rotation;
        }

        public void setRotation(double rotation) {
            this.rotation = rotation;
            this.sculpture.queueRepaint();
        }

        public Vector2 getPosition() {
            return this.position;
        }

        public void setPosition(Vector2 position) {
            this.position = position;
            this.sculpture.queueRepaint();
        }
    }
}
