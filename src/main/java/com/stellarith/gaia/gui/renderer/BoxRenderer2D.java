package com.stellarith.gaia.gui.renderer;

import com.stellarith.gui.color.ThemedColor;
import com.stellarith.math.Vector2;
import com.stellarith.starjust.render2d.Renderer2D;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;

public class BoxRenderer2D implements Renderer2D<Graphics2D> {
    private ThemedColor color;
    private ThemedColor borderColor;
    private double borderWidth;

    private double width;
    private double height;

    public BoxRenderer2D(
        ThemedColor color,
        ThemedColor borderColor,
        double borderWidth,
        double width,
        double height
    ) {
        this.color = color;
        this.borderColor = borderColor;
        this.borderWidth = borderWidth;
        this.width = width;
        this.height = height;
    }

    public BoxRenderer2D(ThemedColor color, double width, double height) {
        this(color, color, 0.0, width, height);
    }

    @Override
    public void redraw(
        Graphics2D g,
        Vector2 screenPosition,
        double rotation,
        Vector2 screenScale
    ) {
        Color col = this.color.get();
        Color borderCol = this.borderColor.get();

        double w = this.width * screenScale.x;
        double h = this.height * screenScale.y;

        Graphics2D g2 = (Graphics2D) g.create();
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
        g2.setStroke(new BasicStroke((float) this.borderWidth));
        g2.draw(shape);

        g2.dispose();
    }

    public ThemedColor getColor() {
        return color;
    }

    public void setColor(ThemedColor color) {
        this.color = color;
    }

    public ThemedColor getBorderColor() {
        return borderColor;
    }

    public void setBorderColor(ThemedColor borderColor) {
        this.borderColor = borderColor;
    }

    public double getBorderWidth() {
        return borderWidth;
    }

    public void setBorderWidth(double borderWidth) {
        this.borderWidth = borderWidth;
    }

    public double getWidth() {
        return width;
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public double getHeight() {
        return height;
    }

    public void setHeight(double height) {
        this.height = height;
    }
}
