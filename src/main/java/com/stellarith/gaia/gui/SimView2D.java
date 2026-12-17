package com.stellarith.gaia.gui;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.Pair;
import com.stellarith.gaia.gui.renderer.BoxRenderer2D;
import com.stellarith.gaia.gui.renderer.CircleRenderer2D;
import com.stellarith.gaia.gui.renderer.LineRenderer2D;
import com.stellarith.gaia.gui.renderer.StarRenderer2D;
import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gaia.sim.types.Node;
import com.stellarith.gaia.sim.types.Place;
import com.stellarith.gaia.sim.types.Road;
import com.stellarith.gui.Theme;
import com.stellarith.gui.color.DiffuseColor;
import com.stellarith.math.Vector2;
import com.stellarith.starjust.render2d.Sculpture2D;
import com.stellarith.starjust.render2d.World2D;
import com.stellarith.starjust.render2d.gui.WorldView2D;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.StringJoiner;
import java.util.function.Supplier;
import javax.swing.JTextArea;

public class SimView2D extends WorldView2D {
    private final JTextArea statusLabel;
    private final HashMap<Node, Sculpture2D.Instance> nodeInstances;
    private final HashMap<Road, Sculpture2D.Instance> roadInstances;
    private Place selected;

    private double throttle = 0.1;

    public SimView2D(World2D<Graphics2D> world) {
        super(world);
        this.setLayout(null);
        JTextArea statusLabel = new JTextArea();
        statusLabel.setEditable(false);
        this.add(statusLabel);

        this.statusLabel = statusLabel;
        this.nodeInstances = new HashMap<>(Place.HASHER);
        this.roadInstances = new HashMap<>(Place.HASHER);
        this.selected = null;
    }

    private void drawRoads(Simulation sim, Supplier<Theme> themeSupplier) {
        var baseColor = new DiffuseColor(themeSupplier, "road.diffuse");
        var renderer = new LineRenderer2D(
            baseColor,
            baseColor.contrasted(),
            1.0,
            2.0,
            8.0
        );

        var sculpt = new Sculpture2D<>(renderer);
        var sce = sim.getScenario();
        sim.getRegistrar().getRoads().forEachRemaining(p -> {
            Road road = p.value();
            var angle = -road
                .getStart()
                .getPosition()
                .sub(road.getEnd().getPosition())
                .angleTo(Vector2.Y_AXIS);
            var inst = sculpt.instantiate();
            inst.setPosition(road
                .getPosition()
                .sub(Vector2.X_AXIS.mul(sce.getMedianLatitude()))
                .sub(Vector2.Y_AXIS.mul(sce.getMedianLongitude()))
                .mul(4000));
            inst.setRotation(angle);
            inst.setScale(inst
                .getScale()
                .mul(Vector2.Y_AXIS.mul(road.getLength() / 4000.0 * 16.0)));
            this.roadInstances.insert(road, inst);
        });
        this.getWorld().addSculpture(sculpt);
    }

    private void drawNodes(Simulation sim, Supplier<Theme> themeSupplier) {
        var baseColor = new DiffuseColor(themeSupplier, "node.diffuse");
        var renderer = new CircleRenderer2D(
            baseColor,
            baseColor.contrasted(),
            0.5,
            2.0
        );

        var sculpt = new Sculpture2D<>(renderer);
        var sce = sim.getScenario();
        sim.getRegistrar().getNodes().forEachRemaining(p -> {
            Node node = p.value();
            var inst = sculpt.instantiate();
            inst.setPosition(node
                .getPosition()
                .sub(Vector2.X_AXIS.mul(sce.getMedianLatitude()))
                .sub(Vector2.Y_AXIS.mul(sce.getMedianLongitude()))
                .mul(4000));
            this.nodeInstances.insert(node, inst);
        });
        this.getWorld().addSculpture(sculpt);
    }

    private void drawDistricts(Simulation sim, Supplier<Theme> themeSupplier) {
        var baseColor = new DiffuseColor(themeSupplier, "district.diffuse");
        var sculpt = new Sculpture2D<>(new CircleRenderer2D(
            baseColor,
            baseColor.contrasted(),
            0.5,
            3.0
        ));
        sim.getRegistrar().getDistricts().forEachRemaining(dist -> {
            sculpt
                .instantiate()
                .setPosition(this.nodeInstances
                    .get(dist.value().getNode())
                    .getPosition());
        });
        this.getWorld().addSculpture(sculpt);
    }

    private void drawEvacZones(Simulation sim, Supplier<Theme> themeSupplier) {
        var baseColor = new DiffuseColor(themeSupplier, "evac.diffuse");
        var sculpt = new Sculpture2D<>(new BoxRenderer2D(
            baseColor,
            baseColor.contrasted(),
            0.5,
            6.0,
            6.0
        ));
        sim.getRegistrar().getEvacuationZones().forEachRemaining(evac -> {
            sculpt
                .instantiate()
                .setPosition(this.nodeInstances
                    .get(evac.value().getNode())
                    .getPosition());
        });
        this.getWorld().addSculpture(sculpt);
    }

    private void drawEarthquake(Simulation sim, Supplier<Theme> themeSupplier) {
        var baseColor = new DiffuseColor(themeSupplier, "earthquake.diffuse");
        var sculpt = new Sculpture2D<>(new StarRenderer2D(
            baseColor,
            baseColor.contrasted(),
            1.0,
            96.0,
            96.0
        ));
        sculpt.instantiate();
        this.getWorld().addSculpture(sculpt);
    }

    public void repopulate(Simulation sim, Supplier<Theme> themeSupplier) {
        this.roadInstances.clear();
        this.nodeInstances.clear();
        this.getWorld().clear();
        this.drawRoads(sim, themeSupplier);
        this.drawNodes(sim, themeSupplier);
        this.drawDistricts(sim, themeSupplier);
        this.drawEvacZones(sim, themeSupplier);
        this.drawEarthquake(sim, themeSupplier);
    }

    public void updateBehavior(double dt) {
        if (throttle > 0.0) {
            throttle -= dt;
            return;
        } else {
            throttle = 0.1;
        }

        Dimension size = this.getSize();

        var cam = this.getWorld().getMainCamera();
        var mousePosRaw = this.getMousePosition();
        if (mousePosRaw == null) {
            this.statusLabel.setVisible(false);
            return;
        }
        var mousePos = new Vector2(mousePosRaw.x, mousePosRaw.y);
        mousePosRaw.translate(10, 10);
        this.statusLabel.setSize(this.statusLabel.getPreferredSize());
        this.statusLabel.setLocation(mousePosRaw);
        double bestLength = Double.MAX_VALUE;
        Node best = null;
        for (Pair<Node, Sculpture2D.Instance> nodeInstance : this.nodeInstances) {
            double len = cam.toScreenPosition(
                new Vector2(
                    (double) size.width / 2.0,
                    (double) size.height / 2.0
                ),
                nodeInstance.value().getPosition()
            ).sub(mousePos).lengthSquared();
            if (bestLength > len) {
                bestLength = len;
                best = nodeInstance.key();
            }
        }

        if (bestLength > 100.0) {
            this.statusLabel.setVisible(false);
            return;
        }

        this.statusLabel.setVisible(true);
        if (best != null && best != this.selected) {
            var joiner = new StringJoiner("\n");
            var translator = Application.getTranslator();
            var assoc = best.getAssociated();
            Place place = assoc == null ? best : assoc;
            for (Pair<String, Supplier<Object>> infoField : place.getInfoFields()) {
                joiner.add(translator.translate(infoField.key()) +
                           ": " +
                           infoField.value().get());
            }
            this.statusLabel.setText(joiner.toString());
            this.selected = place;
        }
    }
}
