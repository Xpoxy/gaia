package com.stellarith.gaia.gui.renderer;

import com.stellarith.gui.color.ThemedColor;
import com.stellarith.math.Vector2;
import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Line2D;

public class DashedLineRenderer2D extends LineRenderer2D {
    private final double dashLength;
    private final double gapLength;

    public DashedLineRenderer2D(
        ThemedColor color,
        ThemedColor borderColor,
        double borderWidth,
        double width,
        double length,
        double dashLength,
        double gapLength
    ) {
        super(color, borderColor, borderWidth, width, length);
        if (dashLength <= 0 || gapLength <= 0) {
            throw new IllegalArgumentException("dash and gap must be positive");
        }
        this.dashLength = dashLength;
        this.gapLength = gapLength;
    }

    @Override
    public void redraw(
        Graphics2D context,
        Vector2 screenPosition,
        double rotation,
        Vector2 screenScale
    ) {
        double h = this.getHeight() * screenScale.y;
        double w = Math.min(this.getWidth() * screenScale.x, h);

        Graphics2D g2 = (Graphics2D) context.create();
        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );
        g2.translate(screenPosition.x, screenPosition.y);
        g2.rotate(rotation);

        double half = (h - w) / 2.0;
        var centerLine = new Line2D.Double(0, -half, 0, half);

        var dashed = new BasicStroke(
            (float) w,
            BasicStroke.CAP_ROUND,
            BasicStroke.JOIN_ROUND,
            10f,
            new float[]{
                (float) Math.max(0, dashLength - w),
                (float) (gapLength + Math.min(w, dashLength))
            },
            0f
        );
        Shape shape = dashed.createStrokedShape(centerLine);

        g2.setColor(this.getColor().get());
        g2.fill(shape);

        if (this.getBorderWidth() > 0) {
            g2.setColor(this.getBorderColor().get());
            g2.setStroke(new BasicStroke((float) this.getBorderWidth()));
            g2.draw(shape);
        }

        g2.dispose();
    }
}