package com.stellarith.starjust;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.Pair;
import com.stellarith.hash.Hashers;
import java.util.Iterator;
import org.jetbrains.annotations.Nullable;

public class Scene {
    private static long nextBehaviorId = 0;
    private final HashMap<Long, Behavior> behaviors;
    private long lastUpdate;

    public Scene() {
        this.behaviors = new HashMap<>(Hashers.LONG);
        this.lastUpdate = System.currentTimeMillis();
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

    public Iterator<Pair<Long, Behavior>> getBehaviors() {
        return this.behaviors.iterator();
    }

    @Nullable
    public Behavior getBehavior(long id) {
        return this.behaviors.get(id);
    }

    public void clearBehaviors() {
        this.behaviors.clear();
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
