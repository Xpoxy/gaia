package com.stellarith.starjust.render2d;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.Pair;
import com.stellarith.hash.Hashers;
import com.stellarith.math.Vector2;
import java.util.Iterator;

public class World2D<R> {
    private static long nextSculptureId = 0;

    private final HashMap<Long, Sculpture2D<R>> sculptures;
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

    public void clear() {
        this.sculptures.clear();
    }

    public Iterator<Pair<Long, Sculpture2D<R>>> getSculptures() {
        return this.sculptures.iterator();
    }

    public Sculpture2D<R> getSculpture(long id) {
        return this.sculptures.get(id);
    }

    public void redraw(Vector2 halfScreenSize, R rendererContext) {
        Camera2D cam = this.getMainCamera();
        for (Pair<Long, Sculpture2D<R>> pair : this.sculptures) {
            Sculpture2D<R> sculpt = pair.value();
            if (!sculpt.isVisible()) {
                continue;
            }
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
}
