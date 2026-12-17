package com.stellarith.starjust.render2d.gui;

import com.stellarith.math.Vector2;
import com.stellarith.starjust.render2d.Painter2D;
import com.stellarith.starjust.render2d.World2D;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

public class WorldView2D extends JPanel implements Painter2D {
    private final World2D<Graphics2D> world;

    public WorldView2D(World2D<Graphics2D> world) {
        this.world = world;
        world.setPainter(this);
    }

    public World2D<Graphics2D> getWorld() {
        return world;
    }

    public void redraw(Graphics2D rendererContext) {
        Dimension size = this.getSize();
        this.world.redraw(
            new Vector2((double) size.width / 2.0, (double) size.height / 2.0),
            rendererContext
        );
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        this.redraw(g2);
        g2.dispose();
    }

    @Override
    public void queueRepaint() {
        this.repaint();
    }
}
