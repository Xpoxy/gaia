package com.stellarith.gaia.gui.behavior;

import com.stellarith.math.Vector2;
import com.stellarith.starjust.Behavior;
import com.stellarith.starjust.render2d.Camera2D;
import java.awt.AWTEvent;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.Toolkit;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.util.function.Supplier;
import javax.swing.SwingUtilities;

public class CameraController2D implements Behavior {
    private Supplier<Camera2D> camera;
    private Vector2 dragSpeed;
    private Point lastMousePosition;

    private boolean shouldDrag = false;
    private double draggedFor = 0;

    public CameraController2D(Supplier<Camera2D> camera) {
        this.camera = camera;
        this.dragSpeed = Vector2.ONE;
        Toolkit.getDefaultToolkit().addAWTEventListener(
            event -> {
                var e = (MouseEvent) event;
                if (SwingUtilities.isMiddleMouseButton(e)) {
                    if (e.getID() == MouseEvent.MOUSE_PRESSED) {
                        this.shouldDrag = true;
                    } else if (e.getID() == MouseEvent.MOUSE_RELEASED) {
                        this.shouldDrag = false;
                        if (this.draggedFor < 0.05) {
                            this.getCamera().setZoom(Vector2.ONE);
                        }
                    }
                }
            }, AWTEvent.MOUSE_EVENT_MASK
        );
    }

    public CameraController2D(Camera2D camera) {
        this.camera = () -> camera;
    }

    public void applyMouseWheelEvent(MouseWheelEvent e) {
        double notches = e.getPreciseWheelRotation();
        double factor = Math.pow(1.1, -notches);
        var cam = this.getCamera();
        cam.setZoom(cam.getZoom().mul(factor));
    }

    public Camera2D getCamera() {
        return camera.get();
    }

    public void setCamera(Supplier<Camera2D> camera) {
        this.camera = camera;
    }

    public void setCamera(Camera2D camera) {
        this.setCamera(() -> camera);
    }

    @Override
    public void update(double dt) {
        if (!this.shouldDrag) {
            this.lastMousePosition = null;
            this.draggedFor = 0;
            return;
        }

        var curPos = MouseInfo.getPointerInfo().getLocation();
        if (this.lastMousePosition == null) {
            this.lastMousePosition = curPos;
        }

        var distSq = curPos.distanceSq(this.lastMousePosition);
        if (distSq > 0.0) {
            Vector2 delta = new Vector2(
                curPos.x - this.lastMousePosition.x,
                curPos.y - this.lastMousePosition.y
            );
            var cam = this.getCamera();
            cam.setPosition(cam
                .getPosition()
                .add(delta
                    .mul(this.dragSpeed)
                    .mul(1.0 / cam.getZoom().length())));
            this.lastMousePosition = curPos;
            this.draggedFor += distSq;
        }
    }
}
