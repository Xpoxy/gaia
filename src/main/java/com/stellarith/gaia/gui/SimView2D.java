package com.stellarith.gaia.gui;

import com.stellarith.starjust.render2d.World2D;
import com.stellarith.starjust.render2d.gui.WorldView2D;
import java.awt.Graphics2D;
import java.awt.MouseInfo;
import javax.swing.JLabel;

public class SimView2D extends WorldView2D {
    private final JLabel statusLabel;

    public SimView2D(World2D<Graphics2D> world) {
        super(world);
        JLabel statusLabel = new JLabel();
        this.add(statusLabel);

        this.statusLabel = statusLabel;
    }

    @Override
    public void redraw(Graphics2D rendererContext) {
        super.redraw(rendererContext);
        this.statusLabel.setText(String.valueOf(MouseInfo
            .getPointerInfo()
            .getLocation()));
    }
}
