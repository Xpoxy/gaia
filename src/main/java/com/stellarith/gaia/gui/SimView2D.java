package com.stellarith.gaia.gui;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Vec;
import com.stellarith.gaia.gui.renderer.BoxRenderer2D;
import com.stellarith.gaia.gui.renderer.CircleRenderer2D;
import com.stellarith.gaia.gui.renderer.DashedCircleRenderer2D;
import com.stellarith.gaia.gui.renderer.DashedLineRenderer2D;
import com.stellarith.gaia.gui.renderer.LineRenderer2D;
import com.stellarith.gaia.gui.renderer.PolygonRenderer2D;
import com.stellarith.gaia.gui.renderer.StarRenderer2D;
import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.earthquake.Scenario;
import com.stellarith.gaia.sim.types.District;
import com.stellarith.gaia.sim.types.LeyLine;
import com.stellarith.gaia.sim.types.Node;
import com.stellarith.gaia.sim.types.Path;
import com.stellarith.gaia.sim.types.Place;
import com.stellarith.gaia.sim.types.Road;
import com.stellarith.gaia.sim.types.Storage;
import com.stellarith.gui.Theme;
import com.stellarith.gui.color.DiffuseColor;
import com.stellarith.hash.Hashers;
import com.stellarith.math.EarthquakeMath;
import com.stellarith.math.Vector2;
import com.stellarith.starjust.render2d.Renderer2D;
import com.stellarith.starjust.render2d.Sculpture2D;
import com.stellarith.starjust.render2d.World2D;
import com.stellarith.starjust.render2d.gui.WorldView2D;
import com.stellarith.util.Opt;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.StringJoiner;
import java.util.function.Supplier;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import org.jetbrains.annotations.Nullable;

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

    private final JTextArea hoverText;
    private final JTextPane statusText;
    private final JTextPane summaryText;
    private final HashMap<String, Supplier<Boolean>> layers;
    private final HashMap<Node, Sculpture2D.Instance> nodeInstances;
    private final HashMap<Road, Sculpture2D.Instance> roadInstances;
    private final HashMap<District, Sculpture2D.Instance> districtInstances;
    private final List<Pair<Earthquake, Sculpture2D<Graphics2D>>> quakes;
    @Nullable
    private HashMap<LeyLine, Sculpture2D.Instance> leyLineInstances;
    private Sculpture2D<Graphics2D> hiddenSculpture = null;
    private Sculpture2D<Graphics2D> regularRoad = null;
    private Sculpture2D<Graphics2D> criticalRoad = null;
    private Sculpture2D<Graphics2D> evacRoad = null;
    private Sculpture2D<Graphics2D> distroRoad = null;
    private Sculpture2D<Graphics2D> destroyedRoad = null;
    private Sculpture2D<Graphics2D> regularDistrict = null;
    private Sculpture2D<Graphics2D> isolatedDistrict = null;
    private Place selected;
    private Place hovered;

    public SimView2D(
        World2D<Graphics2D> world
    ) {
        super(world);
        this.setLayout(null);
        JTextArea hoverText = new JTextArea();
        hoverText.setEditable(false);
        this.add(hoverText);
        this.hoverText = hoverText;
        JTextPane statusText = new JTextPane();
        statusText.setEditable(false);
        statusText.setSize(statusText.getPreferredSize());
        statusText.setLocation(10, 10);
        statusText.setVisible(false);
        this.add(statusText);
        this.statusText = statusText;
        JTextPane summaryText = new JTextPane();
        summaryText.setEditable(false);
        summaryText.setSize(summaryText.getPreferredSize());
        summaryText.setLocation(10, 10);
        summaryText.setVisible(false);
        this.add(summaryText);
        this.summaryText = summaryText;
        this.layers = new HashMap<>(Hashers.STRING);
        this.leyLineInstances = new HashMap<>(Place.HASHER);
        this.quakes = new Vec<>();
        this.nodeInstances = new HashMap<>(Place.HASHER);
        this.roadInstances = new HashMap<>(Place.HASHER);
        this.districtInstances = new HashMap<>(Place.HASHER);
        this.hovered = null;

        this.hiddenSculpture = new Sculpture2D<>(new Renderer2D.Dummy<>());
        this.getWorld().addSculpture(this.hiddenSculpture);

        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) {
                    var sel = SimView2D.this.selected;
                    var hovered = SimView2D.this.hovered;
                    if (sel != null) {
                        SimView2D.this.deselect();
                    } else if (hovered != null) {
                        SimView2D.this.select(hovered);
                    }
                }
            }
        });
    }

    private static String getPlaceInfo(Place place) {
        var joiner = new StringJoiner("\n");
        var translator = Application.getTranslator();
        for (Pair<String, Supplier<Object>> infoField : place.getInfoFields()) {
            joiner.add(translator.translate(infoField.key()) +
                       ": " +
                       infoField.value().get());
        }
        return joiner.toString();
    }

    private Vector2 realToDrawPos(Vector2 pos, Scenario sce) {
        return pos
            .sub(Vector2.X_AXIS.mul(sce.getMedianLatitude()))
            .sub(Vector2.Y_AXIS.mul(sce.getMedianLongitude()))
            .mul(ZOOM);
    }

    private void drawLeyLines(Simulation sim, Supplier<Theme> themeSupplier) {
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

        var sce = sim.getScenario();
        this.leyLineInstances = sim.generateLeyLines().map(
            (id, leyLine) -> {
                var inst = sculpt.instantiate();
                inst.setPosition(realToDrawPos(leyLine.getPosition(), sce));
                return Pair.of(leyLine, inst);
            }, () -> new HashMap<>(Place.HASHER)
        );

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

        var evacColor = new DiffuseColor(themeSupplier, "road.evac.diffuse");
        var evacRenderer = new LineRenderer2D(
            evacColor,
            evacColor.contrasted(),
            BORDER_WIDTH,
            WIDTH_SMALL,
            WIDTH_SMALL * 4.0
        );
        var evacSculpt = new Sculpture2D<>(evacRenderer);
        evacSculpt.setZIndex(ROAD_Z_INDEX);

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

        var distroColor = new DiffuseColor(
            themeSupplier,
            "road.distro.diffuse"
        );
        var distroRenderer = new LineRenderer2D(
            distroColor,
            distroColor.contrasted(),
            BORDER_WIDTH,
            WIDTH_SMALL,
            WIDTH_SMALL * 4.0
        );
        var distroSculpt = new Sculpture2D<>(distroRenderer);
        distroSculpt.setZIndex(ROAD_Z_INDEX);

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
        world.addSculpture(evacSculpt);
        this.evacRoad = evacSculpt;
        world.addSculpture(destroyedSculpt);
        this.destroyedRoad = destroyedSculpt;
        world.addSculpture(distroSculpt);
        this.distroRoad = distroSculpt;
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

    public void drawEarthquake(
        Earthquake quake,
        Scenario sce,
        Supplier<Theme> themeSupplier
    ) {
        var baseColor = new DiffuseColor(themeSupplier, "earthquake.diffuse");
        var rangeColor = new DiffuseColor(
            themeSupplier,
            "earthquake.range.diffuse"
        );
        var first = EarthquakeMath.calculateImpactDistance(
            quake.magnitude(),
            6.0
        );
        var second = EarthquakeMath.calculateImpactDistance(
            quake.magnitude(),
            5.0
        );
        var third = EarthquakeMath.calculateImpactDistance(
            quake.magnitude(),
            4.0
        );
        var sculpt = new Sculpture2D<>(new Renderer2D.Combined<>(
            new StarRenderer2D(
                baseColor,
                baseColor.contrasted(),
                1.0,
                WIDTH * 4.0,
                WIDTH * 4.0
            ), new DashedCircleRenderer2D(
            rangeColor,
            rangeColor.contrasted(),
            1.0,
            first * ZOOM / 2.0,
            1.0,
            WIDTH_SMALL,
            0.0
        ), new DashedCircleRenderer2D(
            rangeColor,
            rangeColor.contrasted(),
            1.0,
            second * ZOOM / 2.0,
            1.0,
            WIDTH_SMALL * 4.0,
            WIDTH_SMALL * 3.0
        ), new DashedCircleRenderer2D(
            rangeColor,
            rangeColor.contrasted(),
            1.0,
            third * ZOOM / 2.0,
            1.0,
            WIDTH_SMALL,
            WIDTH_SMALL * 3.0
        )
        ));
        sculpt.setZIndex(QUAKE_Z_INDEX);
        this.getWorld().addSculpture(sculpt);

        this.quakes.push(Pair.of(quake, sculpt));
        sculpt.instantiate().setPosition(realToDrawPos(quake.position(), sce));
    }

    private void clearQuakes() {
        for (var quake : this.quakes) {
            quake.value().free();
        }
        this.quakes.clear();
    }

    public void repopulate(Simulation sim, Supplier<Theme> themeSupplier) {
        sim.clearStruckListeners();
        sim.addStruckListener(e -> this.drawEarthquake(
            e.key(),
            sim.getScenario(),
            themeSupplier
        ));
        sim.clearResetListeners();
        sim.addResetListener(e -> {
            this.clearQuakes();
        });
        this.leyLineInstances = null;
        this.roadInstances.clear();
        this.nodeInstances.clear();
        this.getWorld().clear();
        this.drawLeyLines(sim, themeSupplier);
        this.drawRoads(sim, themeSupplier);
        this.drawNodes(sim, themeSupplier);
        this.drawDistricts(sim, themeSupplier);
        this.drawEvacZones(sim, themeSupplier);
        this.drawStorages(sim, themeSupplier);
        sim
            .getStruckQuakes()
            .forEachRemaining(quake -> this.drawEarthquake(
                quake.key(),
                sim.getScenario(),
                themeSupplier
            ));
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

        if (this.selected instanceof District district) {
            this.showEvacPath(district);
        }
        if (this.hovered instanceof District district) {
            this.showEvacPath(district);
        }

        if (this.selected instanceof Storage sto) {
            this.showDistroPath(sto);
        }
        if (this.hovered instanceof Storage sto) {
            this.showDistroPath(sto);
        }
    }

    public void showEvacPath(District district) {
        if (!Opt.mapOr(this.layers.get("assignment"), Supplier::get, true)) {
            return;
        }

        var path = district.getEvacuationPath();
        if (path != null) {
            var roads = path.roads();
            if (roads == null) {
                return;
            }
            roads.forEachRemaining(road -> {
                var inst = this.roadInstances.get(road);
                if (inst != null) {
                    inst.transferTo(this.evacRoad);
                }
            });
        }
    }

    public void showDistroPath(Storage storage) {
        if (!Opt.mapOr(this.layers.get("distribution"), Supplier::get, true)) {
            return;
        }

        Path path = storage.getDistroPath();
        if (path != null) {
            var roads = path.roads();
            if (roads == null) {
                return;
            }
            roads.forEachRemaining(road -> {
                var inst = this.roadInstances.get(road);
                if (inst != null) {
                    inst.transferTo(this.distroRoad);
                }
            });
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

    public void updateQuakeVisuals() {
        boolean vis = Opt.mapOr(this.layers.get("damage"), Supplier::get, true);
        for (Pair<Earthquake, Sculpture2D<Graphics2D>> quake : this.quakes) {
            quake.value().setVisible(vis);
        }
    }

    public void updateVisuals() {
        this.updateRoadVisuals();
        this.updateDistrictVisuals();
        this.updateQuakeVisuals();
    }

    public void setLayerGetter(String key, Supplier<Boolean> value) {
        this.layers.insert(key, value);
    }

    public void setLayer(String key, boolean value) {
        this.setLayerGetter(key, () -> value);
    }

    public void select(Place place) {
        Place old = this.selected;
        if (place != null && !place.onSelect()) {
            this.selected = null;
            return;
        }
        this.selected = place;
        if ((old != null && old.updateRoadVisualsOnSelect()) ||
            (place != null && place.updateRoadVisualsOnSelect()) ||
            (this.hovered != null && this.hovered.updateRoadVisualsOnHover())) {
            this.hovered = null;
            this.updateRoadVisuals();
        }
        if (place == null) {
            this.statusText.setVisible(false);
        } else {
            this.statusText.setText(Application
                                        .getTranslator()
                                        .translate("selected") +
                                    "\n" +
                                    getPlaceInfo(place));
            this.statusText.setSize(this.statusText.getPreferredSize());
            this.statusText.setLocation(10, 10);
            this.statusText.setVisible(true);
        }
        this.hoverText.setVisible(false);
    }

    public void deselect() {
        this.select(null);
    }

    public void updateBehavior(double _dt) {
        if (this.selected != null) {
            return;
        }

        Dimension size = this.getSize();

        var cam = this.getWorld().getMainCamera();
        var mousePosRaw = this.getMousePosition();
        if (mousePosRaw == null) {
            this.hoverText.setVisible(false);
            return;
        }
        var mousePos = new Vector2(mousePosRaw.x, mousePosRaw.y);
        mousePosRaw.translate(10, 10);
        this.hoverText.setSize(this.hoverText.getPreferredSize());
        this.hoverText.setLocation(mousePosRaw);

        double bestLength = Double.MAX_VALUE;
        Place best = null;
        var half = new Vector2(
            (double) size.width / 2.0,
            (double) size.height / 2.0
        );
        if (this.leyLineInstances != null) {
            for (Pair<LeyLine, Sculpture2D.Instance> leyLineInstance : this.leyLineInstances) {
                double len = cam
                    .toScreenPosition(
                        half,
                        leyLineInstance.value().getPosition()
                    )
                    .sub(mousePos)
                    .lengthSquared();
                if (bestLength > len) {
                    bestLength = len;
                    best = leyLineInstance.key();
                }
            }
        }
        for (Pair<Node, Sculpture2D.Instance> nodeInstance : this.nodeInstances) {
            double len = cam
                .toScreenPosition(half, nodeInstance.value().getPosition())
                .sub(mousePos)
                .lengthSquared();
            if (bestLength > len) {
                bestLength = len;
                best = nodeInstance.key();
            }
        }

        if (bestLength >
            100.0 * this.getWorld().getMainCamera().getZoom().lengthSquared()) {
            if (this.hovered != null) {
                if (this.hovered.updateRoadVisualsOnHover()) {
                    this.updateRoadVisuals();
                }
                this.hovered = null;
            }
            this.hoverText.setVisible(false);
            return;
        }

        this.hoverText.setVisible(true);
        if (best != null && best != this.hovered) {
            Place place = best;
            if (best instanceof Node node) {
                var assoc = node.getAssociated();
                place = assoc == null ? best : assoc;
            }
            this.hoverText.setText(getPlaceInfo(place));
            Place old = this.hovered;
            if (old != place) {
                this.hovered = place;
                if ((old != null && old.updateRoadVisualsOnHover()) ||
                    place.updateRoadVisualsOnHover()) {
                    this.updateRoadVisuals();
                }
            }
        }
    }

    public boolean selectNodeById(String id) {
        for (Pair<Node, Sculpture2D.Instance> pair : this.nodeInstances) {
            var assoc = pair.key().getAssociated();
            Place place = assoc == null ? pair.key() : assoc;
            if (pair.key().getId().equals(id) ||
                (assoc != null && assoc.getId().equals(id))) {
                //                this
                //                    .getWorld()
                //                    .getMainCamera()
                //                    .setPosition(pair.value().getPosition());
                this.select(place);
                return true;
            }
        }
        return false;
    }

    public List<Earthquake> getQuakes() {
        return this.quakes.map(Pair::key, Vec::new);
    }

    public void updateSummary(List<Earthquake.Summary> sums) {
        var join = new StringJoiner("\n\n");
        for (Earthquake.Summary summary : sums) {
            join.add(summary.toPretty());
        }
        this.summaryText.setVisible(true);
        this.summaryText.setText(join.toString());
        this.summaryText.setSize(this.summaryText.getPreferredSize());
    }
}
