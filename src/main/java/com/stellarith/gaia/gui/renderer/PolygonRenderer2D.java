package com.stellarith.gaia.gui.renderer;

import com.stellarith.gui.color.ThemedColor;
import com.stellarith.math.Vector2;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;

public class PolygonRenderer2D extends ShapeRenderer2D {
    private int sides;

    public PolygonRenderer2D(
        ThemedColor color,
        ThemedColor borderColor,
        double borderWidth,
        double width,
        double height,
        int sides
    ) {
        super(color, borderColor, borderWidth, width, height);
        this.sides = sides;
    }

    public PolygonRenderer2D(
        ThemedColor color,
        ThemedColor borderColor,
        double borderWidth,
        double width,
        double height
    ) {
        this(color, borderColor, borderWidth, width, height, 3);
    }

    public PolygonRenderer2D(ThemedColor color, double width, double height) {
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

        double w = this.getWidth() * screenScale.x / 2.0;
        double h = this.getHeight() * screenScale.y / 2.0;

        Graphics2D g2 = (Graphics2D) context.create();
        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.translate(screenPosition.x, screenPosition.y);
        g2.rotate(rotation);

        var polygon = new Path2D.Double();
        double unit = Math.TAU / this.sides;
        double start = -Math.PI / 2.0;

        polygon.moveTo(w * Math.cos(start), h * Math.sin(start));
        for (int i = 1;
             i <= this.sides;
             i++
        ) {
            double angle = start + unit * i;
            polygon.lineTo(w * Math.cos(angle), h * Math.sin(angle));
        }
        polygon.closePath();
        g2.setColor(col);
        g2.fill(polygon);

        g2.setColor(borderCol);
        g2.setStroke(new BasicStroke((float) this.getBorderWidth()));
        g2.draw(polygon);

        g2.dispose();
    }
}
