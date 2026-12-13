package com.stellarith.starjust.render2d;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.Pair;
import com.stellarith.hash.Hashers;
import com.stellarith.math.Vector2;
import com.stellarith.starjust.Behavior;

public class World2D<R> {
    private static long nextSculptureId = 0;
    private static long nextBehaviorId = 0;

    private final HashMap<Long, Sculpture2D<R>> sculptures;
    private final HashMap<Long, Behavior> behaviors;
    private Camera2D mainCamera;
    private long lastUpdate;

    public World2D() {
        this.mainCamera = new Camera2D();
        this.sculptures = new HashMap<>(Hashers.LONG);
        this.behaviors = new HashMap<>(Hashers.LONG);
        this.lastUpdate = System.currentTimeMillis();
    }

    public Camera2D getMainCamera() {
        return mainCamera;
    }

    public void setMainCamera(Camera2D mainCamera) {
        this.mainCamera = mainCamera;
    }

    public void addSculpture(long id, Sculpture2D<R> sculpture) {
        this.sculptures.insert(id, sculpture);
    }

    public long addSculpture(Sculpture2D<R> sculpture) {
        while (this.sculptures.containsKey(nextSculptureId)) {
            nextSculptureId++;
        }
        this.addSculpture(nextSculptureId, sculpture);
        return nextSculptureId++;
    }

    public Sculpture2D<R> getSculpture(long id) {
        return this.sculptures.get(id);
    }

    public void addBehavior(long id, Behavior behavior) {
        this.behaviors.insert(id, behavior);
    }

    public long addBehavior(Behavior behavior) {
        while (this.behaviors.containsKey(nextBehaviorId)) {
            nextBehaviorId++;
        }
        this.addBehavior(nextBehaviorId, behavior);
        return nextBehaviorId++;
    }

    public void redraw(Vector2 halfScreenSize, R rendererContext) {
        Camera2D cam = this.getMainCamera();
        for (Pair<Long, Sculpture2D<R>> pair : this.sculptures) {
            Sculpture2D<R> sculpt = pair.value();
            Renderer2D<R> rend = sculpt.getRenderer();

            sculpt.forInstances(i -> {
                rend.redraw(
                    rendererContext,
                    cam.toScreenPosition(halfScreenSize, i.getPosition()),
                    i.getRotation(),
                    cam.toScreenScale(i.getScale())
                );
            });
        }
    }

    public void update() {
        long current = System.currentTimeMillis();
        long dtMillis = current - this.lastUpdate;
        double dt = dtMillis / 1000.0;
        for (Pair<Long, Behavior> pair : this.behaviors) {
            Behavior behavior = pair.value();
            behavior.update(dt);
        }
        try {
            Thread.sleep(1);
        } catch (InterruptedException ignored) {
        }
        this.lastUpdate = current;
    }
}
