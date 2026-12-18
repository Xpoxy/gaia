package com.stellarith.starjust.render2d;

import com.stellarith.starjust.Scene;

public class Scene2D<R> extends Scene {
    private final World2D<R> world;

    public Scene2D() {
        this.world = new World2D<>();
    }

    public World2D<R> getWorld() {
        return this.world;
    }

    @Override
    public void clear() {
        super.clear();
        this.world.clear();
    }
}
