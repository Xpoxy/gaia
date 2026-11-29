package com.stellarith.gui;

import com.stellarith.rendering.World2D;
import javax.swing.JFrame;

public class WorldView2D extends JFrame {
    private final World2D world;

    public WorldView2D(World2D world) {
        this.world = world;
    }
}
