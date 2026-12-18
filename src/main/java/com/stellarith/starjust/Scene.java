package com.stellarith.starjust;

import com.stellarith.collections.List;
import com.stellarith.collections.Vec;
import java.util.Iterator;

public class Scene {
    private final List<Behavior> behaviors;
    private long lastUpdate;

    public Scene() {
        this.behaviors = new Vec<>();
        this.lastUpdate = System.currentTimeMillis();
    }

    public void addBehavior(Behavior behavior) {
        this.behaviors.push(behavior);
    }

    public Iterator<Behavior> getBehaviors() {
        return this.behaviors.iterator();
    }

    public void clear() {
        this.behaviors.clear();
    }

    public void update() {
        long current = System.currentTimeMillis();
        long dtMillis = current - this.lastUpdate;
        double dt = dtMillis / 1000.0;
        for (Behavior behavior : this.behaviors) {
            behavior.update(dt);
        }
        try {
            Thread.sleep(1);
        } catch (InterruptedException ignored) {
        }
        this.lastUpdate = current;
    }
}
