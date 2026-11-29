package com.stellarith.rendering;

import com.stellarith.collections.Vec;
import com.stellarith.math.Vector2;

public class Sculpture2D extends Dirtable {
    private final Vec<Instance> instances;
    private Renderer2D renderer;

    public Sculpture2D(Renderer2D renderer) {
        this.instances = new Vec<>();
        this.renderer = renderer;
    }

    public Instance instantiate() {
        Instance inst = new Instance(this);
        this.instances.push(inst);
        this.markDirty();
        return inst;
    }

    public static class Instance extends Dirtable {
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
            this.markDirty();
            this.sculpture.markDirty();
        }

        public double getRotation() {
            return rotation;
        }

        public void setRotation(double rotation) {
            this.rotation = rotation;
            this.markDirty();
            this.sculpture.markDirty();
        }

        public Vector2 getPosition() {
            return this.position;
        }

        public void setPosition(Vector2 position) {
            this.position = position;
            this.markDirty();
            this.sculpture.markDirty();
        }
    }
}
