package com.stellarith.starjust.render2d;

import com.stellarith.collections.List;
import com.stellarith.collections.Vec;
import com.stellarith.math.Vector2;
import com.stellarith.range.NonNegative;
import java.util.Comparator;
import java.util.Iterator;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class World2D<R> {
    private final List<Sculpture2D<R>> sculptures;
    private boolean staleOrdering;

    @Nullable
    private Painter2D painter;
    private Camera2D mainCamera;

    public World2D() {
        this.mainCamera = new Camera2D();
        this.mainCamera.setWorld(this);
        this.sculptures = new Vec<>();
        this.painter = null;
        this.staleOrdering = true;
    }

    public void setPainter(@NotNull Painter2D painter) {
        this.painter = painter;
    }

    public Camera2D getMainCamera() {
        return mainCamera;
    }

    public void setMainCamera(Camera2D mainCamera) {
        this.mainCamera = mainCamera;
    }

    public void addSculpture(Sculpture2D<R> sculpture) {
        this.sculptures.push(sculpture);
        sculpture.setWorld(this);
    }

    public void removeSculpture(Sculpture2D<R> sculpture) {
        int i = 0;
        for (Sculpture2D<R> sc : this.sculptures) {
            if (sc == sculpture) {
                this.sculptures.remove(NonNegative.of(i));
                return;
            }
            i++;
        }
    }

    public void clear() {
        this.sculptures.clear();
    }

    public Iterator<Sculpture2D<R>> getSculptures() {
        return this.sculptures.iterator();
    }

    public void redraw(Vector2 halfScreenSize, R rendererContext) {
        if (this.staleOrdering) {
            this.sculptures.mergeSort(Comparator.comparingInt(Sculpture2D::getZIndex));
            this.staleOrdering = false;
        }

        Camera2D cam = this.getMainCamera();
        for (var sculpt : this.sculptures) {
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

    public void queueRepaint() {
        if (this.painter == null) {
            return;
        }
        this.painter.queueRepaint();
    }

    public void checkAndMarkResort(int zIndex) {
        var last = this.sculptures.last();
        if (last == null) {
            return;
        }
        // linked list + insertion would be faster
        // O(nlogn) -> O(n)
        if (zIndex < last.getZIndex()) {
            this.staleOrdering = true;
        }
    }
}
