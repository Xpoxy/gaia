package com.stellarith.gaia.gui.renderer;

import com.stellarith.gui.color.ThemedColor;
import com.stellarith.starjust.render2d.Renderer2D;
import java.awt.Graphics2D;

public abstract class ShapeRenderer2D implements Renderer2D<Graphics2D> {
    private ThemedColor color;
    private ThemedColor borderColor;
    private double borderWidth;

    private double width;
    private double height;

    public ShapeRenderer2D(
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
