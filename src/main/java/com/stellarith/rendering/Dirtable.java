package com.stellarith.rendering;

public abstract class Dirtable {
    private boolean dirty = false;

    public boolean isDirty() {
        return this.dirty;
    }

    protected void markDirty() {
        this.dirty = true;
    }

    public void clean() {
        this.dirty = false;
    }

    /// Run `consumer` if this camera is dirty.
    public void consumeDirtiness(Runnable consumer) {
        if (this.dirty) {
            consumer.run();
            this.clean();
        }
    }
}
