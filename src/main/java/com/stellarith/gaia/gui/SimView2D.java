package com.stellarith.gaia.gui;

import com.stellarith.gaia.gui.renderer.CircleRenderer2D;
import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gaia.sim.types.Node;
import com.stellarith.gui.Theme;
import com.stellarith.gui.color.DiffuseColor;
import com.stellarith.math.Vector2;
import com.stellarith.starjust.render2d.Sculpture2D;
import com.stellarith.starjust.render2d.World2D;
import com.stellarith.starjust.render2d.gui.WorldView2D;
import java.awt.Graphics2D;
import java.awt.MouseInfo;
import java.util.function.Supplier;
import javax.swing.JLabel;

public class SimView2D extends WorldView2D {
    private final JLabel statusLabel;

    public SimView2D(World2D<Graphics2D> world) {
        super(world);
        JLabel statusLabel = new JLabel();
        this.add(statusLabel);

        this.statusLabel = statusLabel;
    }

    public void repopulate(Simulation sim, Supplier<Theme> themeSupplier) {
        this.getWorld().clear();

        var baseColor = new DiffuseColor(themeSupplier, "node.diffuse");
        var renderer = new CircleRenderer2D(
            baseColor,
            baseColor.contrasted(),
            1.0,
            4.0
        );

        var sculpt = new Sculpture2D<>(renderer);
        var sce = sim.getScenario();
        sim.getRegistrar().getNodes().forEachRemaining(p -> {
            Node node = p.value();
            sculpt
                .instantiate()
                .setPosition(node
                    .getPosition()
                    .sub(Vector2.X_AXIS.mul(sce.getMedianLatitude()))
                    .sub(Vector2.Y_AXIS.mul(sce.getMedianLongitude()))
                    .mul(4000));
        });
        this.getWorld().addSculpture(sculpt);
    }

    @Override
    public void redraw(Graphics2D rendererContext) {
        super.redraw(rendererContext);
        this.statusLabel.setText(String.valueOf(MouseInfo
            .getPointerInfo()
            .getLocation()));
    }
}
