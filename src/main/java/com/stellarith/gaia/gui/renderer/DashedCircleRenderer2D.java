package com.stellarith.gaia.gui.renderer;

import com.stellarith.gui.color.ThemedColor;
import com.stellarith.math.Vector2;
import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;

public class DashedCircleRenderer2D extends CircleRenderer2D {
    private final double thickness;
    private final double dashLength;
    private final double gapLength;

    public DashedCircleRenderer2D(
        ThemedColor color,
        ThemedColor borderColor,
        double borderWidth,
        double radius,
        double thickness,
        double dashLength,
        double gapLength
    ) {
        super(color, borderColor, borderWidth, radius);
        //        if (thickness <= 0 || dashLength <= 0 || gapLength <= 0) {
        //            throw new IllegalArgumentException(
        //                "thickness, dash and gap must be positive");
        //        }
        this.thickness = thickness;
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
        double w = this.getWidth() * screenScale.x;
        double h = this.getHeight() * screenScale.y;
        if (w <= 0 || h <= 0) {
            return;
        }
        Shape shape = getShape(w, h);

        Graphics2D g2 = (Graphics2D) context.create();
        g2.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );
        g2.translate(screenPosition.x, screenPosition.y);
        g2.rotate(rotation);

        g2.setColor(this.getColor().get());
        g2.fill(shape);

        if (this.getBorderWidth() > 0) {
            g2.setColor(this.getBorderColor().get());
            g2.setStroke(new BasicStroke((float) this.getBorderWidth()));
            g2.draw(shape);
        }

        g2.dispose();
    }

    private Shape getShape(double w, double h) {
        double t = Math.min(this.thickness, Math.min(w, h) / 2.0);

        double pw = w - t;
        double ph = h - t;
        var path = new Ellipse2D.Double(-pw / 2.0, -ph / 2.0, pw, ph);

        double perimeter = Math.PI *
                           (3 * (pw + ph) -
                            Math.sqrt((3 * pw + ph) * (pw + 3 * ph))) / 2.0;

        double pattern = this.dashLength + this.gapLength;
        long count = Math.max(1, Math.round(perimeter / pattern));
        double period = perimeter / count;
        double dash = this.dashLength * period / pattern;
        double on = Math.max(0, dash - t);

        var dashed = new BasicStroke(
            (float) t,
            BasicStroke.CAP_ROUND,
            BasicStroke.JOIN_ROUND,
            10f,
            new float[]{(float) on, (float) (period - on)},
            0f
        );
        return dashed.createStrokedShape(path);
    }
}
