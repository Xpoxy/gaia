package com.stellarith.gaia.gui.renderer;

import com.stellarith.gui.color.ThemedColor;
import com.stellarith.math.Vector2;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;

public class BoxRenderer2D extends ShapeRenderer2D {
    public BoxRenderer2D(
        ThemedColor color,
        ThemedColor borderColor,
        double borderWidth,
        double width,
        double height
    ) {
        super(color, borderColor, borderWidth, width, height);
    }

    public BoxRenderer2D(ThemedColor color, double width, double height) {
        this(color, color, 0.0, width, height);
    }

    @Override
    public void redraw(
        Graphics2D context,
        Vector2 screenPosition,
        double rotation,
        Vector2 screenScale
    ) {
        Color col = this.getColor().get();
        Color borderCol = this.getBorderColor().get();

        double w = this.getWidth() * screenScale.x;
        double h = this.getHeight() * screenScale.y;

        Graphics2D g2 = (Graphics2D) context.create();
        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.translate(screenPosition.x, screenPosition.y);
        g2.rotate(rotation);

        Rectangle2D shape = new Rectangle2D.Double(-w / 2.0, -h / 2.0, w, h);

        g2.setColor(col);
        g2.fill(shape);

        g2.setColor(borderCol);
        g2.setStroke(new BasicStroke((float) this.getBorderWidth()));
        g2.draw(shape);

        g2.dispose();
    }
}
