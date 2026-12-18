package com.stellarith.gaia.gui;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.Pair;
import com.stellarith.gaia.gui.renderer.BoxRenderer2D;
import com.stellarith.gaia.gui.renderer.CircleRenderer2D;
import com.stellarith.gaia.gui.renderer.DashedLineRenderer2D;
import com.stellarith.gaia.gui.renderer.LineRenderer2D;
import com.stellarith.gaia.gui.renderer.PolygonRenderer2D;
import com.stellarith.gaia.gui.renderer.StarRenderer2D;
import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.earthquake.Scenario;
import com.stellarith.gaia.sim.types.District;
import com.stellarith.gaia.sim.types.Node;
import com.stellarith.gaia.sim.types.Place;
import com.stellarith.gaia.sim.types.Road;
import com.stellarith.gui.Theme;
import com.stellarith.gui.color.DiffuseColor;
import com.stellarith.hash.Hashers;
import com.stellarith.math.Vector2;
import com.stellarith.starjust.render2d.Renderer2D;
import com.stellarith.starjust.render2d.Sculpture2D;
import com.stellarith.starjust.render2d.World2D;
import com.stellarith.starjust.render2d.gui.WorldView2D;
import com.stellarith.util.Opt;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.StringJoiner;
import java.util.function.Supplier;
import javax.swing.JTextArea;

public class SimView2D extends WorldView2D {
    private static final double BORDER_WIDTH = 1.0;
    private static final double WIDTH_SMALL = 2.0;
    private static final double WIDTH = 6.0;
    private static final double STORAGE_SIZE = 8.0;
    private static final double ZOOM = 4000.0;

    private static final int GRID_Z_INDEX = -10;
    private static final int ROAD_Z_INDEX = -5;
    private static final int NODE_Z_INDEX = 0;
    private static final int DISTRICT_Z_INDEX = 5;
    private static final int EVAC_Z_INDEX = 10;
    private static final int STORAGE_Z_INDEX = 15;
    private static final int QUAKE_Z_INDEX = 20;

    private final JTextArea statusLabel;
    private final HashMap<String, Supplier<Boolean>> layers;
    private final HashMap<Node, Sculpture2D.Instance> nodeInstances;
    private final HashMap<Road, Sculpture2D.Instance> roadInstances;
    private final HashMap<District, Sculpture2D.Instance> districtInstances;
    private Sculpture2D<Graphics2D> hiddenSculpture = null;
    private Sculpture2D<Graphics2D> regularRoad = null;
    private Sculpture2D<Graphics2D> criticalRoad = null;
    private Sculpture2D<Graphics2D> destroyedRoad = null;
    private Sculpture2D<Graphics2D> regularDistrict = null;
    private Sculpture2D<Graphics2D> isolatedDistrict = null;
    private Sculpture2D.Instance earthquakeInstance = null;

    private Place selected;

    public SimView2D(World2D<Graphics2D> world) {
        super(world);
        this.setLayout(null);
        JTextArea statusLabel = new JTextArea();
        statusLabel.setEditable(false);
        this.add(statusLabel);

        this.statusLabel = statusLabel;
        this.layers = new HashMap<>(Hashers.STRING);
        this.nodeInstances = new HashMap<>(Place.HASHER);
        this.roadInstances = new HashMap<>(Place.HASHER);
        this.districtInstances = new HashMap<>(Place.HASHER);
        this.selected = null;

        this.hiddenSculpture = new Sculpture2D<>(new Renderer2D.Dummy<>());
        this.getWorld().addSculpture(this.hiddenSculpture);
    }

    private Vector2 realToDrawPos(Vector2 pos, Scenario sce) {
        return pos
            .sub(Vector2.X_AXIS.mul(sce.getMedianLatitude()))
            .sub(Vector2.Y_AXIS.mul(sce.getMedianLongitude()))
            .mul(ZOOM);
    }

    private void drawEartquakeGrid(
        Simulation sim,
        Supplier<Theme> themeSupplier
    ) {
        var baseColor = new DiffuseColor(themeSupplier, "road.diffuse");
        var regularRenderer = new PolygonRenderer2D(
            baseColor,
            baseColor.contrasted(),
            BORDER_WIDTH,
            WIDTH_SMALL,
            WIDTH_SMALL,
            4
        );
        var sculpt = new Sculpture2D<>(regularRenderer);
        sculpt.setZIndex(GRID_Z_INDEX);

        Scenario sce = sim.getScenario();
        int gridSize = sce.getGridSize();

        for (int row = 0;
             row < gridSize;
             row++
        ) {
            for (int col = 0;
                 col < gridSize;
                 col++
            ) {
                var inst = sculpt.instantiate();
                inst.setPosition(realToDrawPos(
                    sce.toRealPosition(new Vector2(row,
                        col
                    )), sce
                ));
            }
        }

        this.getWorld().addSculpture(sculpt);
    }

    private void drawRoads(Simulation sim, Supplier<Theme> themeSupplier) {
        var baseColor = new DiffuseColor(themeSupplier, "road.diffuse");
        var regularRenderer = new LineRenderer2D(
            baseColor,
            baseColor.contrasted(),
            BORDER_WIDTH,
            WIDTH_SMALL * 0.5,
            WIDTH_SMALL * 4.0
        );
        var regularSculpt = new Sculpture2D<>(regularRenderer);
        regularSculpt.setZIndex(ROAD_Z_INDEX);

        var criticalColor = new DiffuseColor(
            themeSupplier,
            "road.critical.diffuse"
        );
        var criticalRenderer = new LineRenderer2D(
            criticalColor,
            criticalColor.contrasted(),
            BORDER_WIDTH,
            WIDTH_SMALL * 0.5,
            WIDTH_SMALL * 4.0
        );
        var criticalSculpt = new Sculpture2D<>(criticalRenderer);
        criticalSculpt.setZIndex(ROAD_Z_INDEX);

        var destroyedColor = new DiffuseColor(
            themeSupplier,
            "road.destroyed.diffuse"
        );
        var destroyedRenderer = new DashedLineRenderer2D(
            destroyedColor,
            destroyedColor.contrasted(),
            BORDER_WIDTH,
            WIDTH_SMALL * 0.5,
            WIDTH_SMALL * 4.0,
            WIDTH_SMALL * 4.0,
            WIDTH_SMALL * 3.0
        );
        var destroyedSculpt = new Sculpture2D<>(destroyedRenderer);
        destroyedSculpt.setZIndex(ROAD_Z_INDEX);

        var sce = sim.getScenario();
        sim.getRegistrar().getRoads().forEachRemaining(p -> {
            Road road = p.value();
            var angle = -road
                .getStart()
                .getPosition()
                .sub(road.getEnd().getPosition())
                .angleTo(Vector2.Y_AXIS);
            var inst = regularSculpt.instantiate();
            inst.setPosition(realToDrawPos(road.getPosition(), sce));
            inst.setRotation(angle);
            inst.setScale(inst
                .getScale()
                .mul(new Vector2(1.0, road.getLength() / ZOOM * 16.0)));
            this.roadInstances.insert(road, inst);
        });

        var world = this.getWorld();
        world.addSculpture(regularSculpt);
        this.regularRoad = regularSculpt;
        world.addSculpture(criticalSculpt);
        this.criticalRoad = criticalSculpt;
        world.addSculpture(destroyedSculpt);
        this.destroyedRoad = destroyedSculpt;
    }

    private void drawNodes(Simulation sim, Supplier<Theme> themeSupplier) {
        var baseColor = new DiffuseColor(themeSupplier, "node.diffuse");
        var sculpt = new Sculpture2D<>(new CircleRenderer2D(
            baseColor,
            baseColor.contrasted(),
            BORDER_WIDTH,
            WIDTH_SMALL
        ));
        sculpt.setZIndex(NODE_Z_INDEX);
        var sce = sim.getScenario();
        sim.getRegistrar().getNodes().forEachRemaining(p -> {
            Node node = p.value();
            var inst = sculpt.instantiate();
            inst.setPosition(realToDrawPos(node.getPosition(), sce));
            this.nodeInstances.insert(node, inst);
        });
        this.getWorld().addSculpture(sculpt);
    }

    private void drawDistricts(Simulation sim, Supplier<Theme> themeSupplier) {
        var regularColor = new DiffuseColor(themeSupplier, "district.diffuse");
        var regular = new Sculpture2D<>(new CircleRenderer2D(
            regularColor,
            regularColor.contrasted(),
            BORDER_WIDTH,
            WIDTH / 2.0
        ));
        regular.setZIndex(DISTRICT_Z_INDEX);

        var isolatedColor = new DiffuseColor(
            themeSupplier,
            "district.isolated.diffuse"
        );
        var isolatedBorderColor = new DiffuseColor(
            themeSupplier,
            "district.isolated.border"
        );
        var isolated = new Sculpture2D<>(new CircleRenderer2D(
            isolatedColor,
            isolatedBorderColor,
            BORDER_WIDTH,
            WIDTH / 2.0
        ));
        isolated.setZIndex(DISTRICT_Z_INDEX);

        sim.getRegistrar().getDistricts().forEachRemaining(dist -> {
            District district = dist.value();
            var inst = regular.instantiate();
            inst.setPosition(this.nodeInstances
                .get(district.getNode())
                .getPosition());
            this.districtInstances.insert(district, inst);
        });
        this.getWorld().addSculpture(regular);
        this.regularDistrict = regular;
        this.getWorld().addSculpture(isolated);
        this.isolatedDistrict = isolated;
    }

    private void drawEvacZones(Simulation sim, Supplier<Theme> themeSupplier) {
        var baseColor = new DiffuseColor(themeSupplier, "evac.diffuse");
        var sculpt = new Sculpture2D<>(new BoxRenderer2D(
            baseColor,
            baseColor.contrasted(),
            BORDER_WIDTH,
            WIDTH,
            WIDTH
        ));
        sculpt.setZIndex(EVAC_Z_INDEX);
        sim.getRegistrar().getEvacuationZones().forEachRemaining(evac -> {
            sculpt
                .instantiate()
                .setPosition(this.nodeInstances
                    .get(evac.value().getNode())
                    .getPosition());
        });
        this.getWorld().addSculpture(sculpt);
    }

    private void drawStorages(Simulation sim, Supplier<Theme> themeSupplier) {
        var baseColor = new DiffuseColor(themeSupplier, "storage.diffuse");
        var sculpt = new Sculpture2D<>(new PolygonRenderer2D(
            baseColor,
            baseColor.contrasted(),
            BORDER_WIDTH,
            STORAGE_SIZE,
            STORAGE_SIZE,
            3
        ));
        sculpt.setZIndex(STORAGE_Z_INDEX);
        sim.getRegistrar().getStorages().forEachRemaining(storage -> {
            sculpt
                .instantiate()
                .setPosition(this.nodeInstances
                    .get(storage.value().getNode())
                    .getPosition());
        });
        this.getWorld().addSculpture(sculpt);
    }

    private void drawEarthquake(
        Earthquake quake,
        Scenario sce,
        Supplier<Theme> themeSupplier
    ) {
        var baseColor = new DiffuseColor(themeSupplier, "earthquake.diffuse");
        var sculpt = new Sculpture2D<>(new StarRenderer2D(
            baseColor,
            baseColor.contrasted(),
            1.0,
            WIDTH * 6.0,
            WIDTH * 6.0
        ));
        sculpt.setZIndex(QUAKE_Z_INDEX);
        sculpt.instantiate().setPosition(realToDrawPos(quake.position(), sce));
        this.getWorld().addSculpture(sculpt);
    }

    public void repopulate(Simulation sim, Supplier<Theme> themeSupplier) {
        this.roadInstances.clear();
        this.nodeInstances.clear();
        this.getWorld().clear();
        this.drawEartquakeGrid(sim, themeSupplier);
        this.drawRoads(sim, themeSupplier);
        this.drawNodes(sim, themeSupplier);
        this.drawDistricts(sim, themeSupplier);
        this.drawEvacZones(sim, themeSupplier);
        this.drawStorages(sim, themeSupplier);
        //        this.drawEarthquake(sim, themeSupplier);
        this.updateVisuals();
    }

    public void updateRoadVisuals() {
        for (Pair<Road, Sculpture2D.Instance> pair : this.roadInstances) {
            if (pair.key().isDestroyed()) {
                pair
                    .value()
                    .transferTo(Opt.mapOr(
                        this.layers.get("damage"),
                        Supplier::get,
                        true
                    )
                        ? this.destroyedRoad
                        : this.hiddenSculpture);
            } else if (Opt.mapOr(
                this.layers.get("critical"),
                Supplier::get,
                true
            ) &&
                       pair.key().isCritical()) {
                pair.value().transferTo(this.criticalRoad);
            } else {
                pair.value().transferTo(this.regularRoad);
            }
        }
    }

    public void updateDistrictVisuals() {
        for (Pair<District, Sculpture2D.Instance> pair : this.districtInstances) {
            if (Opt.mapOr(this.layers.get("isolation"), Supplier::get, true) &&
                pair.key().isIsolated()) {
                pair.value().transferTo(this.isolatedDistrict);
            } else {
                pair.value().transferTo(this.regularDistrict);
            }
        }
    }

    public void updateVisuals() {
        this.updateRoadVisuals();
        this.updateDistrictVisuals();
    }

    public void setLayerGetter(String key, Supplier<Boolean> value) {
        this.layers.insert(key, value);
    }

    public void setLayer(String key, boolean value) {
        this.setLayerGetter(key, () -> value);
    }

    public void updateBehavior(double _dt) {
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

        if (bestLength >
            100.0 * this.getWorld().getMainCamera().getZoom().lengthSquared()) {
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
