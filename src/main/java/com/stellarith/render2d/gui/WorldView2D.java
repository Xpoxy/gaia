package com.stellarith.render2d.gui;

import com.stellarith.render2d.World2D;
import javax.swing.JPanel;

public class WorldView2D extends JPanel {
    private final World2D world;

    public WorldView2D(World2D world) {
        this.world = world;
    }

    public <R> void redraw(R rendererContext) {
        this.world.redraw(rendererContext);
    }
}
