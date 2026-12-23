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
import com.stellarith.gaia.sim.types.District;
import com.stellarith.gaia.sim.types.Hoverable;
import com.stellarith.gaia.sim.types.Infoable;
import com.stellarith.gaia.sim.types.LeyLine;
import com.stellarith.gaia.sim.types.Node;
import com.stellarith.gaia.sim.types.Path;
import com.stellarith.gaia.sim.types.Place;
import com.stellarith.gaia.sim.types.Road;
import com.stellarith.gaia.sim.types.Selectable;
import com.stellarith.gaia.sim.types.Visuality;
import com.stellarith.gaia.sim.SimulationRound;
import com.stellarith.gaia.sim.types.mut.DistrictMut;
import com.stellarith.gaia.sim.types.mut.EvacuationZoneMut;
import com.stellarith.gaia.sim.types.mut.NodeMut;
import com.stellarith.gaia.sim.types.mut.PlaceMut;
import com.stellarith.gaia.sim.types.mut.RoadMut;
import com.stellarith.gaia.sim.types.mut.StorageMut;
import com.stellarith.gui.Theme;
import com.stellarith.gui.color.DiffuseColor;
import com.stellarith.hash.Hashers;
import com.stellarith.math.Constants;
import com.stellarith.math.EarthquakeMath;
import com.stellarith.math.Vector2;
import com.stellarith.starjust.render2d.Renderer2D;
import com.stellarith.starjust.render2d.Sculpture2D;
import com.stellarith.starjust.render2d.World2D;
import com.stellarith.starjust.render2d.gui.WorldView2D;
import com.stellarith.util.Opt;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.StringJoiner;
import java.util.function.Supplier;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.SwingUtilities;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class SimView2D extends WorldView2D {
    private static final double BORDER_WIDTH = 1.0;
    private static final double WIDTH_SMALL = 2.0;
    private static final double WIDTH = 6.0;
    private static final double STORAGE_SIZE = 8.0;
    private static final double ZOOM = 4000.0;
    private static final double LEYLINE_DETECTION_RANGE = 100.0;
    private static final double PLACE_DETECTION_RANGE = 100.0;

    private static final int GRID_Z_INDEX = -10;
    private static final int ROAD_Z_INDEX = -5;
    private static final int NODE_Z_INDEX = 0;
    private static final int DISTRICT_Z_INDEX = 5;
    private static final int EVAC_Z_INDEX = 10;
    private static final int STORAGE_Z_INDEX = 15;
    private static final int QUAKE_Z_INDEX = 20;

    private final SimWindow window;

    private final JTextArea hoverText;
    private final JTextPane selectionText;
    private final JTextPane summaryText;
    private final HashMap<String, Supplier<Boolean>> layers;
    private final HashMap<NodeMut, Sculpture2D.Instance> nodeInstances;
    private final HashMap<RoadMut, Sculpture2D.Instance> roadInstances;
    private final HashMap<DistrictMut, Sculpture2D.Instance> districtInstances;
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
    private Selectable<SimulationRound> selected;
    private Hoverable<SimulationRound> hovered;

    public SimView2D(World2D<Graphics2D> world, SimWindow window) {
        super(world);
        this.window = window;
        this.setLayout(null);
        JTextArea hoverText = new JTextArea();
        hoverText.setEditable(false);
        this.add(hoverText);
        this.hoverText = hoverText;
        JTextPane statusText = new JTextPane();
        statusText.setEditable(false);
        statusText.setVisible(false);
        this.add(statusText);
        this.selectionText = statusText;
        JTextPane summaryText = new JTextPane();
        summaryText.setEditable(false);
        summaryText.setVisible(false);
        this.add(summaryText);
        this.summaryText = summaryText;
        this.layers = new HashMap<>(Hashers.STRING);
        this.leyLineInstances = new HashMap<>(Place.HASHER);
        this.quakes = new Vec<>();
        this.nodeInstances = new HashMap<>(NodeMut.HASHER);
        this.roadInstances = new HashMap<>(RoadMut.HASHER);
        this.districtInstances = new HashMap<>(DistrictMut.HASHER);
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
                    } else if (hovered instanceof Selectable<SimulationRound> selectable) {
                        SimView2D.this.select(selectable);
                    }
                }
            }
        });
    }

    private static String getInfo(List<Pair<String, Supplier<Object>>> fields) {
        var joiner = new StringJoiner("\n");
        var translator = Application.getTranslator();
        for (Pair<String, Supplier<Object>> infoField : fields) {
            joiner.add(translator.translate(infoField.key()) +
                       ": " +
                       infoField.value().get());
        }
        return joiner.toString();
    }

    private static String getInfo(Infoable infoable) {
        return getInfo(infoable.getInfoFields());
    }

    @Override
    public void doLayout() {
        super.doLayout();

        int margin = 10;

        this.selectionText.setSize(Short.MAX_VALUE, Short.MAX_VALUE);
        Dimension statusSize = this.selectionText.getPreferredSize();
        this.selectionText.setBounds(
            margin,
            margin,
            statusSize.width,
            statusSize.height
        );

        this.summaryText.setSize(Short.MAX_VALUE, Short.MAX_VALUE);
        Dimension summarySize = this.summaryText.getPreferredSize();
        this.summaryText.setBounds(
            margin,
            this.getHeight() - summarySize.height - margin,
            summarySize.width,
            summarySize.height
        );
    }

    private Vector2 realToDrawPos(Vector2 pos) {
        var sce = this.window.getSimulation().getScenario();
        return pos
            .sub(Vector2.X_AXIS.mul(sce.getMedianLatitude()))
            .sub(Vector2.Y_AXIS.mul(sce.getMedianLongitude()))
            .mul(ZOOM);
    }

    private double kmToDraw(double km) {
        return Math.toDegrees(Math.max(0.0, km) / Constants.EARTH_RADIUS) *
               ZOOM;
    }

    public Simulation getSimulation() {
        return this.window.getSimulation();
    }

    public SimulationRound getPlayground() {
        return this.window.getPlayground();
    }

    public int getGeneration() {
        return this.getPlayground().getGeneration();
    }

    private void drawLeyLines() {
        var baseColor = new DiffuseColor(
            this.getThemeSupplier(),
            "road.diffuse"
        );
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

        this.leyLineInstances = this.window
            .getSimulation()
            .generateLeyLines()
            .map(
                (id, leyLine) -> {
                    var inst = sculpt.instantiate();
                    inst.setPosition(this.realToDrawPos(leyLine.getPosition()));
                    return Pair.of(leyLine, inst);
                }, () -> new HashMap<>(Place.HASHER)
            );

        this.getWorld().addSculpture(sculpt);
    }

    private void drawRoads() {
        var themeSupplier = this.getThemeSupplier();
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

        var sim = this.getSimulation();
        sim.getRegistrar().getRoads().forEachRemaining(p -> {
            Road road = p.value();
            var angle = -road
                .getStart()
                .getPosition()
                .sub(road.getEnd().getPosition())
                .angleTo(Vector2.Y_AXIS);
            var inst = regularSculpt.instantiate();
            inst.setPosition(this.realToDrawPos(road.getPosition()));
            inst.setRotation(angle);
            inst.setScale(inst
                .getScale()
                .mul(new Vector2(1.0, road.getLength() / ZOOM * 16.0)));
            this.roadInstances.insert(
                (RoadMut) road.asMut(this.getGeneration()),
                inst
            );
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

    private void drawNodes() {
        var baseColor = new DiffuseColor(
            this.getThemeSupplier(),
            "node.diffuse"
        );
        var sculpt = new Sculpture2D<>(new CircleRenderer2D(
            baseColor,
            baseColor.contrasted(),
            BORDER_WIDTH,
            WIDTH_SMALL
        ));
        sculpt.setZIndex(NODE_Z_INDEX);
        this.getSimulation().getRegistrar().getNodes().forEachRemaining(p -> {
            Node node = p.value();
            var inst = sculpt.instantiate();
            inst.setPosition(this.realToDrawPos(node.getPosition()));
            this.nodeInstances.insert(
                (NodeMut) node.asMut(this.getGeneration()),
                inst
            );
        });
        this.getWorld().addSculpture(sculpt);
    }

    private void drawDistricts() {
        var themeSupplier = this.getThemeSupplier();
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

        this
            .getSimulation()
            .getRegistrar()
            .getDistricts()
            .forEachRemaining(dist -> {
                District district = dist.value();
                var districtMut = (DistrictMut) district.asMut(this.getGeneration());
                var inst = regular.instantiate();
                inst.setPosition(this.nodeInstances
                    .get(districtMut.getNode())
                    .getPosition());
                this.districtInstances.insert(districtMut, inst);
            });
        this.getWorld().addSculpture(regular);
        this.regularDistrict = regular;
        this.getWorld().addSculpture(isolated);
        this.isolatedDistrict = isolated;
    }

    private void drawEvacZones() {
        var baseColor = new DiffuseColor(
            this.getThemeSupplier(),
            "evac.diffuse"
        );
        var sculpt = new Sculpture2D<>(new BoxRenderer2D(
            baseColor,
            baseColor.contrasted(),
            BORDER_WIDTH,
            WIDTH,
            WIDTH
        ));
        sculpt.setZIndex(EVAC_Z_INDEX);
        this
            .getSimulation()
            .getRegistrar()
            .getEvacuationZones()
            .forEachRemaining(evac -> {
                var evacMut = (EvacuationZoneMut) evac
                    .value()
                    .asMut(this.getGeneration());
                sculpt
                    .instantiate()
                    .setPosition(this.nodeInstances
                        .get(evacMut.getNode())
                        .getPosition());
            });
        this.getWorld().addSculpture(sculpt);
    }

    private void drawStorages() {
        var baseColor = new DiffuseColor(
            this.getThemeSupplier(),
            "storage.diffuse"
        );
        var sculpt = new Sculpture2D<>(new PolygonRenderer2D(
            baseColor,
            baseColor.contrasted(),
            BORDER_WIDTH,
            STORAGE_SIZE,
            STORAGE_SIZE,
            3
        ));
        sculpt.setZIndex(STORAGE_Z_INDEX);
        this.window
            .getSimulation()
            .getRegistrar()
            .getStorages()
            .forEachRemaining(storage -> {
                var storageMut = (StorageMut) storage
                    .value()
                    .asMut(this.getGeneration());
                sculpt
                    .instantiate()
                    .setPosition(this.nodeInstances
                        .get(storageMut.getNode())
                        .getPosition());
            });
        this.getWorld().addSculpture(sculpt);
    }

    private Supplier<Theme> getThemeSupplier() {
        return this.window::getTheme;
    }

    public void drawEarthquake(
        Earthquake quake
    ) {
        var baseColor = new DiffuseColor(
            this.getThemeSupplier(),
            "earthquake.diffuse"
        );
        var rangeColor = new DiffuseColor(
            this.getThemeSupplier(),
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
            this.kmToDraw(first),
            1.0,
            WIDTH_SMALL,
            0.0
        ), new DashedCircleRenderer2D(
            rangeColor,
            rangeColor.contrasted(),
            1.0,
            this.kmToDraw(second),
            1.0,
            WIDTH_SMALL * 4.0,
            WIDTH_SMALL * 3.0
        ), new DashedCircleRenderer2D(
            rangeColor,
            rangeColor.contrasted(),
            1.0,
            this.kmToDraw(third),
            1.0,
            WIDTH_SMALL,
            WIDTH_SMALL * 3.0
        )
        ));
        sculpt.setZIndex(QUAKE_Z_INDEX);
        this.getWorld().addSculpture(sculpt);

        this.quakes.push(Pair.of(quake, sculpt));
        sculpt.instantiate().setPosition(this.realToDrawPos(quake.position()));
    }

    private void clearQuakes() {
        for (var quake : this.quakes) {
            quake.value().free();
        }
        this.quakes.clear();
    }

    public void repopulate() {
        this.deHover();
        this.deselect();
        var sim = this.getPlayground();
        sim.getStruckEvent().clearListeners();
        sim.getStruckEvent().addListener(e -> {
            this.drawEarthquake(e.key());
            this.updateVisuals((Visuality.all()));
            this.updateSummary();
        });
        sim.getResetEvent().clearListeners();
        sim.getResetEvent().addListener(e -> {
            this.clearQuakes();
        });

        this.leyLineInstances = null;
        this.roadInstances.clear();
        this.nodeInstances.clear();
        this.getWorld().clear();
        this.drawLeyLines();
        this.drawRoads();
        this.drawNodes();
        this.drawDistricts();
        this.drawEvacZones();
        this.drawStorages();
        this.window
            .getPlayground()
            .getEarthquakes()
            .forEachRemaining(quake -> this.drawEarthquake(quake.key()));

        this.updateVisuals(Visuality.all());
        this.updateSummary();
    }

    public void showEvacPath(DistrictMut district) {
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
                var inst = this.roadInstances.get((RoadMut) road.asMut(this.getGeneration()));
                if (inst != null) {
                    inst.transferTo(this.evacRoad);
                }
            });
        }
    }

    public void showDistroPath(StorageMut storage) {
        if (!Opt.mapOr(this.layers.get("distribution"), Supplier::get, true)) {
            return;
        }

        var path = storage.getDistributionPath();
        if (path == null) {
            return;
        }

        var roads = path.roads();
        if (roads == null) {
            return;
        }

        roads.forEachRemaining(road -> {
            var inst = this.roadInstances.get((RoadMut) road.asMut(this.getGeneration()));
            if (inst != null) {
                inst.transferTo(this.distroRoad);
            }
        });
    }

    private void updateRoadVisuals() {
        for (Pair<RoadMut, Sculpture2D.Instance> pair : this.roadInstances) {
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
            )) {
                var criticality = pair.key().getCritical();
                if (criticality.orElse(false)) {
                    pair.value().transferTo(this.criticalRoad);
                } else {
                    pair.value().transferTo(this.regularRoad);
                }
            } else {
                pair.value().transferTo(this.regularRoad);
            }
        }

        if (this.selected instanceof DistrictMut district) {
            this.showEvacPath(district);
        }
        if (this.hovered instanceof DistrictMut district) {
            this.showEvacPath(district);
        }

        if (this.selected instanceof StorageMut storage) {
            this.showDistroPath(storage);
        }
        if (this.hovered instanceof StorageMut storage) {
            this.showDistroPath(storage);
        }
    }

    private void updateDistrictVisuals() {
        for (Pair<DistrictMut, Sculpture2D.Instance> pair : this.districtInstances) {
            if (Opt.mapOr(this.layers.get("isolation"), Supplier::get, true)) {
                var iso = pair.key().getIsolation();
                if (iso.orElse(true)) {
                    pair.value().transferTo(this.isolatedDistrict);
                    continue;
                }
            }
            pair.value().transferTo(this.regularDistrict);
        }
    }

    private void updateDistributionVisuals() {
        // TODO: implement
    }

    private void updateQuakeVisuals() {
        boolean vis = Opt.mapOr(this.layers.get("damage"), Supplier::get, true);
        for (Pair<Earthquake, Sculpture2D<Graphics2D>> quake : this.quakes) {
            quake.value().setVisible(vis);
        }
    }

    public void updateVisuals(byte flags) {
        if ((flags & Visuality.ROADS) != 0) {
            this.updateRoadVisuals();
        }
        if ((flags & Visuality.DISTRICTS) != 0) {
            this.updateDistrictVisuals();
        }
        if ((flags & Visuality.DISTRIBUTION) != 0) {
            this.updateDistributionVisuals();
        }
        if ((flags & Visuality.EARTHQUAKES) != 0) {
            this.updateQuakeVisuals();
        }
    }

    public void setLayerGetter(String key, Supplier<Boolean> value) {
        this.layers.insert(key, value);
    }

    public void setLayer(String key, boolean value) {
        this.setLayerGetter(key, () -> value);
    }

    public void select(@Nullable Selectable<SimulationRound> selectable) {
        byte visuals = Visuality.none();
        if (this.selected instanceof PlaceMut<?> oldPlace) {
            visuals |= oldPlace.updateVisualsOnSelect();
        }
        this.deHover();
        if (selectable == null || !selectable.onSelect(this.getPlayground())) {
            this.selected = null;
            this.updateVisuals(visuals);
            this.selectionText.setVisible(false);
            return;
        }
        visuals |= selectable.updateVisualsOnSelect();
        this.selected = selectable;

        var doc = this.selectionText.getStyledDocument();
        var boldAttr = new SimpleAttributeSet();
        this.selectionText.setText("");
        StyleConstants.setBold(boldAttr, true);
        try {
            doc.insertString(
                doc.getLength(),
                Application.getTranslator().translate("selected") + "\n",
                boldAttr
            );
            doc.insertString(doc.getLength(), getInfo(selectable), null);
        } catch (BadLocationException e) {
            throw new RuntimeException(e);
        }
        this.selectionText.setSize(this.selectionText.getPreferredSize());
        this.selectionText.setLocation(10, 10);
        this.selectionText.setVisible(true);

        this.updateVisuals(visuals);
    }

    public void deselect() {
        this.select(null);
    }

    @Nullable
    private Pair<LeyLine, Double> findClosestLeyLine(
        Vector2 pos,
        double length
    ) {
        Dimension size = this.getSize();
        var half = new Vector2(
            (double) size.width / 2.0,
            (double) size.height / 2.0
        );
        var cam = this.getWorld().getMainCamera();
        double bestLeyLineLength = length *
                                   this
                                       .getWorld()
                                       .getMainCamera()
                                       .getZoom()
                                       .lengthSquared();
        LeyLine bestLeyLine = null;
        if (this.leyLineInstances != null) {
            for (Pair<LeyLine, Sculpture2D.Instance> leyLineInstance : this.leyLineInstances) {
                double len = cam
                    .toScreenPosition(
                        half,
                        leyLineInstance.value().getPosition()
                    )
                    .sub(pos)
                    .lengthSquared();
                if (bestLeyLineLength > len) {
                    bestLeyLineLength = len;
                    bestLeyLine = leyLineInstance.key();
                }
            }
        }

        if (bestLeyLine == null) {
            return null;
        }

        return Pair.of(bestLeyLine, bestLeyLineLength);
    }

    @Nullable
    private Pair<PlaceMut<?>, Double> findClosestPlace(
        Vector2 pos,
        double length
    ) {
        Dimension size = this.getSize();
        var half = new Vector2(
            (double) size.width / 2.0,
            (double) size.height / 2.0
        );
        var cam = this.getWorld().getMainCamera();
        double bestLength = length *
                            this
                                .getWorld()
                                .getMainCamera()
                                .getZoom()
                                .lengthSquared();
        NodeMut best = null;
        for (Pair<NodeMut, Sculpture2D.Instance> nodeInstance : this.nodeInstances) {
            double len = cam
                .toScreenPosition(half, nodeInstance.value().getPosition())
                .sub(pos)
                .lengthSquared();
            if (bestLength > len) {
                bestLength = len;
                best = nodeInstance.key();
            }
        }

        if (best == null) {
            return null;
        }

        var assoc = best.getAssociated();
        return Pair.of(assoc == null ? best : assoc, bestLength);
    }

    private void deHover() {
        this.hoverText.setVisible(false);
        if (this.hovered == null) {
            return;
        }

        byte visuals = this.hovered.updateVisualsOnHover();
        this.hovered = null;
        this.updateVisuals(visuals);
    }

    private void hover(
        @NotNull Hoverable<SimulationRound> hoverable,
        Point pos
    ) {
        if (this.hovered == hoverable) {
            return;
        }

        byte visuals = Visuality.none();
        if (this.hovered != null) {
            visuals |= this.hovered.updateVisualsOnHover();
        }
        visuals |= hoverable.updateVisualsOnHover();
        this.hovered = hoverable;
        this.updateVisuals(visuals);

        this.hoverText.setText(getInfo(hoverable));
        this.hoverText.setSize(this.hoverText.getPreferredSize());
        this.hoverText.setLocation(pos);
        this.hoverText.setVisible(true);
    }

    private void updateHover() {
        if (this.selected != null) {
            return;
        }

        var mousePosRaw = this.getMousePosition();
        if (mousePosRaw == null) {
            this.deHover();
            return;
        }
        var mousePos = new Vector2(mousePosRaw.x, mousePosRaw.y);
        mousePosRaw.translate(10, 10);
        this.hoverText.setLocation(mousePosRaw);

        var bestPlace = this.findClosestPlace(mousePos, PLACE_DETECTION_RANGE);
        if (bestPlace != null &&
            bestPlace.right() < PLACE_DETECTION_RANGE / 3.0) {
            this.hover(bestPlace.left(), mousePosRaw);
            return;
        }

        var bestLeyLine = this.findClosestLeyLine(
            mousePos,
            LEYLINE_DETECTION_RANGE
        );
        if (bestLeyLine != null &&
            bestLeyLine.right() <
            Opt.mapOr(bestPlace, Pair::right, Double.MAX_VALUE)) {
            this.hover(bestLeyLine.left(), mousePosRaw);
            return;
        } else if (bestPlace != null) {
            this.hover(bestPlace.left(), mousePosRaw);
            return;
        }

        this.deHover();
    }

    public void updateBehavior(double _dt) {
        this.updateHover();
    }

    public boolean selectNodeById(String id) {
        for (Pair<NodeMut, Sculpture2D.Instance> pair : this.nodeInstances) {
            var assoc = pair.key().getAssociated();
            PlaceMut<?> place = assoc == null ? pair.key() : assoc;
            if (pair.key().asImmutable().getId().equals(id) ||
                (assoc != null && assoc.asImmutable().getId().equals(id))) {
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

    public void updateSummary() {
        this.summaryText.setVisible(true);
        var doc = this.summaryText.getStyledDocument();
        var boldAttr = new SimpleAttributeSet();
        StyleConstants.setBold(boldAttr, true);
        this.summaryText.setText("");
        if (this.getPlayground().getEarthquakeCount() < 1) {
            return;
        }
        try {
            doc.insertString(
                doc.getLength(),
                Application.getTranslator().translate("earthquake.summary") +
                "\n",
                boldAttr
            );
            doc.insertString(
                doc.getLength(),
                this.getPlayground().getLastEarthquake().right().toPretty(),
                null
            );
        } catch (BadLocationException e) {
            throw new RuntimeException(e);
        }
    }
}
