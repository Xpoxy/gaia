package com.stellarith.render2d;

import com.stellarith.collections.HashMap;
import com.stellarith.hash.Hashers;

public class World2D {
    private static long nextSculptureId = 0;
    private final HashMap<Long, Sculpture2D> sculptures;
    private Camera2D mainCamera;

    public World2D() {
        this.mainCamera = new Camera2D();
        this.sculptures = new HashMap<>(Hashers.LONG);
    }

    public Camera2D getMainCamera() {
        return mainCamera;
    }

    public void setMainCamera(Camera2D mainCamera) {
        this.mainCamera = mainCamera;
    }

    public void addSculpture(long id, Sculpture2D sculpture) {
        this.sculptures.insert(id, sculpture);
    }

    public long addSculpture(Sculpture2D sculpture) {
        while (this.sculptures.contains(nextSculptureId)) {
            nextSculptureId++;
        }
        this.addSculpture(nextSculptureId, sculpture);
        return nextSculptureId++;
    }

    public Sculpture2D getSculpture(long id) {
        return this.sculptures.get(id);
    }

    public <R> void redraw(R rendererContext) {
        // TODO: redraw all dirty objects.
    }
}
