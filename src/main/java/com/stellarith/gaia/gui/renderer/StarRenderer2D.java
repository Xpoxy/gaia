package com.stellarith.gaia.gui.renderer;

import com.stellarith.gui.color.ThemedColor;
import com.stellarith.math.Vector2;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;

public class StarRenderer2D extends ShapeRenderer2D {
    private int sides;

    public StarRenderer2D(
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

    public StarRenderer2D(
        ThemedColor color,
        ThemedColor borderColor,
        double borderWidth,
        double width,
        double height
    ) {
        this(color, borderColor, borderWidth, width, height, 5);
    }

    public StarRenderer2D(ThemedColor color, double width, double height) {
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
        double wt = w / 2.0;
        double h = this.getHeight() * screenScale.y / 2.0;
        double ht = h / 2.0;

        Graphics2D g2 = (Graphics2D) context.create();
        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2.translate(screenPosition.x, screenPosition.y);
        g2.rotate(rotation);

        var polygon = new Path2D.Double();
        double sides = 5.0;
        double unit = Math.TAU / sides / 2.0;
        double start = -Math.PI / 2.0;

        polygon.moveTo(w * Math.cos(start), h * Math.sin(start));
        for (int i = 1;
             i <= sides;
             i++
        ) {
            double inner = start + unit * (i * 2 - 1);
            polygon.lineTo(wt * Math.cos(inner), ht * Math.sin(inner));
            double outer = start + unit * (i * 2);
            polygon.lineTo(w * Math.cos(outer), h * Math.sin(outer));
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
