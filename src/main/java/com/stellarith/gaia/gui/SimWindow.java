package com.stellarith.gaia.gui;

import com.stellarith.collections.HashMap;
import com.stellarith.collections.List;
import com.stellarith.collections.Pair;
import com.stellarith.collections.Vec;
import com.stellarith.gaia.gui.behavior.CameraController2D;
import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import com.stellarith.gaia.sim.types.District;
import com.stellarith.gaia.sim.types.Place;
import com.stellarith.gaia.sim.types.Visuality;
import com.stellarith.gaia.sim.SimulationRound;
import com.stellarith.gui.Theme;
import com.stellarith.starjust.render2d.Scene2D;
import java.awt.BorderLayout;
import java.awt.Graphics2D;
import java.awt.event.ItemListener;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.concurrent.CompletableFuture;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;

public class SimWindow {
    private final JFrame frame;
    private final Scene2D<Graphics2D> scene;
    private final Simulation sim;
    private final SimulationRound playground;
    private SimView2D simView;
    private Theme theme;
    private Path outputDir;

    public SimWindow(Simulation sim) {
        this.theme = Themes.DEFAULT;
        Scene2D<Graphics2D> scene = new Scene2D<>();

        JFrame frame = new JFrame(sim.getScenario().getName() + " - Gaia");

        frame.setSize(1200, 800);
        frame.setLocationRelativeTo(null);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.sim = sim;
        this.playground = sim.createRound();
        this.scene = scene;
        this.frame = frame;
        this.repopulate();

        new Timer(16, event -> this.scene.update()).start();
    }

    private static void writeOutputFile(Path path, String content) {
        if (!path.endsWith(".txt")) {
            path = path.resolveSibling(path.getFileName() + ".txt");
        }
        try {
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.writeString(path, content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(
                "Failed to write " +
                                           "output file to " +
                                           path, e
            );
        }
    }

    public Simulation getSimulation() {
        return this.sim;
    }

    public SimulationRound getPlayground() {
        return this.playground;
    }

    public SimView2D getSimView() {
        return this.simView;
    }

    public Scene2D<Graphics2D> getScene() {
        return this.scene;
    }

    private void repopulate() {
        this.scene.clear();

        JPanel main = new JPanel(new BorderLayout());
        this.frame.setContentPane(main);

        SimView2D simView = new SimView2D(this.getScene().getWorld(), this);
        simView.setBackground(this.theme.getColor("background"));
        var camController = new CameraController2D(() -> simView
            .getWorld()
            .getMainCamera());
        simView.addMouseWheelListener(camController::applyMouseWheelEvent);
        this.scene.addBehavior(camController);
        this.scene.addBehavior(simView::updateBehavior);
        simView.repopulate();

        JPanel header = new JPanel(new BorderLayout());
        JMenuBar toolbar = new JMenuBar();
        JMenu fileMenu = new JMenu(Application
            .getTranslator()
            .translate("file.title"));
        var loadFile = new JMenuItem(Application
            .getTranslator()
            .translate("file.load"));
        loadFile.addActionListener(e -> {
            Application.chooseSim(this.frame);
        });
        fileMenu.add(loadFile);
        var exportEarthquake = new JMenuItem(Application
            .getTranslator()
            .translate("file.export"));
        exportEarthquake.addActionListener(e -> this.saveEarthquake());
        fileMenu.add(exportEarthquake);
        JMenu sceMenu = new JMenu(Application
            .getTranslator()
            .translate("simulation.title"));
        var reset = new JMenuItem(Application
            .getTranslator()
            .translate("simulation.reset"));
        reset.addActionListener(e -> {
            this.playground.reset();
            simView.updateVisuals(Visuality.all());
            simView.updateSummary();
        });
        sceMenu.add(reset);
        sceMenu.addSeparator();
        var bakeMenu = new JMenu(Application
            .getTranslator()
            .translate("simulation.bake"));
        var bakeAllButton = new JMenuItem(Application
            .getTranslator()
            .translate("simulation.bake.all"));

        // this shit keeps growing. fix.
        // i fixed it -- yarkin
        bakeAllButton.addActionListener(l -> {
            this.askForRangedInteger(
                1,
                Math.max(Runtime.getRuntime().availableProcessors() - 1, 1),
                "input.thread_count"
            ).ifPresent(this::bakeForAllLeyLinesAsync);
        });
        bakeMenu.add(bakeAllButton);
        sceMenu.add(bakeMenu);
        JMenu selectMenu = new JMenu(Application
            .getTranslator()
            .translate("selection.title"));
        var selectById = new JMenuItem(Application
            .getTranslator()
            .translate("selection.earthquake_by_id"));
        selectById.addActionListener(e -> Earthquake.promptAndStrike(
            this.getPlayground(),
            1,
            this.sim.getLeyLineCount()
        ));
        selectMenu.add(selectById);
        var selectNode = new JMenuItem(Application
            .getTranslator()
            .translate("selection.node_by_id"));
        selectNode.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(
                this.frame,
                Application.getTranslator().translate("input.node_id")
            );

            if (input == null || input.isEmpty()) {
                return;
            }

            if (!this.getSimView().selectNodeById(input)) {
                JOptionPane.showMessageDialog(
                    this.frame,
                    Application
                        .getTranslator()
                        .translate("error.node_not_found"),
                    Application.getTranslator().translate("error"),
                    JOptionPane.ERROR_MESSAGE
                );
            }
        });
        selectMenu.addSeparator();
        selectMenu.add(selectNode);
        JMenu viewMenu = new JMenu(Application
            .getTranslator()
            .translate("view.title"));
        JMenu layersMenu = new JMenu(Application
            .getTranslator()
            .translate("view.layers"));
        viewMenu.add(layersMenu);
        ItemListener updateVisualsEvent = e -> simView.updateVisuals(Visuality.all());
        var damage = new JCheckBoxMenuItem(
            Application
                .getTranslator()
                .translate("layers.damage"), true
        );
        layersMenu.add(damage);
        damage.addItemListener(updateVisualsEvent);
        simView.setLayerGetter("damage", damage::getState);
        var assignment = new JCheckBoxMenuItem(
            Application
                .getTranslator()
                .translate("layers.assignment"), true
        );
        layersMenu.add(assignment);
        assignment.addItemListener(updateVisualsEvent);
        simView.setLayerGetter("assignment", assignment::getState);
        var isolation = new JCheckBoxMenuItem(
            Application
                .getTranslator()
                .translate("layers.isolation"), true
        );
        layersMenu.add(isolation);
        isolation.addItemListener(updateVisualsEvent);
        simView.setLayerGetter("isolation", isolation::getState);
        var critical = new JCheckBoxMenuItem(
            Application
                .getTranslator()
                .translate("layers.critical"), true
        );
        layersMenu.add(critical);
        critical.addItemListener(updateVisualsEvent);
        simView.setLayerGetter("critical", critical::getState);
        var distribution = new JCheckBoxMenuItem(
            Application
                .getTranslator()
                .translate("layers.distribution"), true
        );
        layersMenu.add(distribution);
        distribution.addItemListener(updateVisualsEvent);
        simView.setLayerGetter("distribution", distribution::getState);
        distribution.addItemListener(updateVisualsEvent);
        JMenu helpMenu = new JMenu(Application
            .getTranslator()
            .translate("help.title"));
        JMenu languageMenu = new JMenu(Application
            .getTranslator()
            .translate("help.select_language"));
        Application.getTranslator().forEachLocale((locale, translations) -> {
            String label = translations
                .getAsJsonObject("meta")
                .get("name")
                .getAsString();

            JMenuItem item = new JMenuItem(label);
            item.addActionListener(e -> {
                Application.getTranslator().setLocale(locale);
                this.repopulate();
            });
            languageMenu.add(item);
        });
        helpMenu.add(languageMenu);
        JMenu themeMenu = new JMenu(Application
            .getTranslator()
            .translate("help.select_theme"));
        var lightTheme = new JMenuItem(Application
            .getTranslator()
            .translate("theme.light"));
        lightTheme.addActionListener(e -> this.setTheme(Themes.LIGHT));
        themeMenu.add(lightTheme);
        var darkTheme = new JMenuItem(Application
            .getTranslator()
            .translate("theme.dark"));
        darkTheme.addActionListener(e -> this.setTheme(Themes.DARK));
        themeMenu.add(darkTheme);
        helpMenu.add(themeMenu);
        helpMenu.add(new JMenuItem(Application
            .getTranslator()
            .translate("help.about")));
        toolbar.add(fileMenu);
        toolbar.add(sceMenu);
        toolbar.add(selectMenu);
        toolbar.add(viewMenu);
        toolbar.add(helpMenu);

        this.frame.setJMenuBar(toolbar);
        main.add(header, BorderLayout.NORTH);

        //        JToolBar footer = new JToolBar();
        //        footer.add(new JLabel(Application
        //            .getTranslator()
        //            .translate("footer.progress")));
        //        var prog = new JProgressBar();
        //        prog.setValue(100);
        //        footer.add(prog);
        //        footer.add(new JLabel("300/300 | " +
        //                              Application
        //                                  .getTranslator()
        //                                  .translate("footer.progress.finished")));
        //        main.add(footer, BorderLayout.SOUTH);

        //        JPanel left = new JPanel(new BorderLayout());
        //        left.setBackground(this.theme.getColor("background"));
        //
        //        JPanel right = new JPanel();
        //        right.setBackground(this.theme.getColor("background"));
        //        right.add(new JLabel("Summary"));
        //        var stats = new JTextArea("Lorem ipsum dolor sit amet");
        //        stats.setEditable(false);
        //        right.add(stats);

        main.add(simView);
        this.simView = simView;

        //        JSplitPane split = new JSplitPane(
        //            JSplitPane.HORIZONTAL_SPLIT,
        //            left,
        //            right
        //        );
        //        split.setResizeWeight(0.6);
        //        //split.setDividerSize(0);
        //        main.add(split, BorderLayout.CENTER);

        this.frame.setVisible(true);
    }

    private Path chooseOutputDir() {
        Path defaultDir = Path
            .of(System.getProperty("user.dir"))
            .resolve(Application
                .getTranslator()
                .translate("output.default_output_dir"));

        try {
            Files.createDirectories(defaultDir);
        } catch (IOException e) {
            System.out.println("Failed to create output directory " +
                               e.getMessage());
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(Application
            .getTranslator()
            .translate("output.choose.title"));
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setCurrentDirectory(defaultDir.getParent().toFile());
        chooser.setSelectedFile(defaultDir.toFile());

        Path chosen = chooser.showOpenDialog(this.frame) ==
                      JFileChooser.APPROVE_OPTION ? chooser
                                                    .getSelectedFile()
                                                    .toPath() : defaultDir;

        try {
            Files.createDirectories(chosen);
        } catch (IOException e) {
            System.out.println("Failed to create output directory " +
                               e.getMessage());
        }

        this.outputDir = chosen;
        return chosen;
    }

    private void saveEarthquake() {
        var lastEarthquake = this.getPlayground().getLastEarthquake();
        if (lastEarthquake == null) {
            return;
        }

        Path outDir = this.outputDir != null
            ? this.outputDir
            : this.chooseOutputDir();
        Path quakeDir = outDir.resolve(Application
                                           .getTranslator()
                                           .translate("output.earthquake.prefix") +
                                       "_" +
                                       lastEarthquake.right().getId());
        writeOutputFile(
            quakeDir.resolve(Application
                .getTranslator()
                .translate("output.earthquake.summary")),
            lastEarthquake.right().toFullString()
        );
        writeOutputFile(
            quakeDir.resolve(Application
                .getTranslator()
                .translate("output.earthquake.damage_report")),
            lastEarthquake.right().damageReportOutput()
        );
        writeOutputFile(
            quakeDir.resolve(Application
                .getTranslator()
                .translate("output.earthquake.isolated_districts")),
            lastEarthquake.right().isolatedDistrictsOutput()
        );
        writeOutputFile(
            quakeDir.resolve(Application
                .getTranslator()
                .translate("output.earthquake.critical_roads")),
            lastEarthquake.right().criticalRoadsOutput()
        );
        writeOutputFile(
            quakeDir.resolve(Application
                .getTranslator()
                .translate("output.earthquake.distribution_network")),
            lastEarthquake.right().distributionNetworkOutput()
        );
        writeOutputFile(
            quakeDir.resolve(Application
                .getTranslator()
                .translate("output.earthquake.assignments")),
            lastEarthquake.right().assignmentsOutput(this.sim.getRegistrar())
        );
    }

    private void bakeForAllLeyLinesAsync(
        int threadCount
    ) {
        List<String> miniStrings = new Vec<>();
        var dialog = new BakeProgressDialog(this.frame);

        var doFortifications = this.askForBoolean(
            Application
                .getTranslator()
                .translate("bake" + ".ask_fortification"), true
        );

        if (doFortifications.isEmpty()) {
            return;
        }

        var resFut = CompletableFuture.supplyAsync(() -> {
            var res = this.sim.bakeForAllLeyLines(
                threadCount, doFortifications.get(), p -> {
                    miniStrings.push(p.right().toMiniString(p.key()));
                }, dialog
            );
            miniStrings.bubbleSort(Comparator.comparingInt(s -> Integer.parseInt(
                s.split(";")[0])));
            return res;
        });

        dialog.setOnExport(() -> {
            Path outDir = this.chooseOutputDir();

            var res = resFut.join();

            // populate directory
            System.out.println("poping");

            // sim summary
            Path simSummaryPath = outDir.resolve(Application
                                                     .getTranslator()
                                                     .translate(
                                                         "output.sim_summary_file_name") +
                                                 ".txt");
            res.createSimSummaryFile(simSummaryPath);

            // earthquakes
            var iter = miniStrings.iterator();
            StringBuilder content = new StringBuilder();
            while (iter.hasNext()) {
                var next = iter.next();
                content.append(next).append("\n");
            }

            Path earthquakesPath = outDir.resolve(Application
                                                      .getTranslator()
                                                      .translate(
                                                          "output.earthquakes_file_name") +
                                                  ".txt");
            writeOutputFile(earthquakesPath, content.toString());

            // risk districts
            StringBuilder riskDistrictsContent = new StringBuilder();

            res.getRiskDistricts().iterator().forEachRemaining(pair -> {
                var district = pair.key();
                var isolated = pair.value().left();
                var unplaced = pair.value().right();

                riskDistrictsContent.append(String.join(
                    ";",
                    district.getId(),
                    String.valueOf(isolated),
                    String.valueOf(unplaced)
                )).append("\n");
            });
            writeOutputFile(
                outDir.resolve(Application
                                   .getTranslator()
                                   .translate("output.risk_districts_file_name") +
                               ".txt"), riskDistrictsContent.toString()
            );

            // risk roads
            StringBuilder riskRoadsContent = new StringBuilder();

            res.getRiskRoads().iterator().forEachRemaining(pair -> {
                var road = pair.key();
                var destroyedCount = pair.value().left();
                var criticalCount = pair.value().right();

                riskRoadsContent.append(String.join(
                    ";",
                    road.getId(),
                    String.valueOf(destroyedCount),
                    String.valueOf(criticalCount)
                )).append("\n");
            });
            writeOutputFile(
                outDir.resolve(Application
                                   .getTranslator()
                                   .translate("output" +
                                              ".risk_roads_file_name") +
                               ".txt"), riskRoadsContent.toString()
            );

            // risk zones
            StringBuilder riskZonesContent = new StringBuilder();

            res.getRiskZones().iterator().forEachRemaining(pair -> {
                var zone = pair.key();
                var full = pair.value();

                riskZonesContent
                    .append(String.join(
                        ";",
                        zone.getId(),
                        String.valueOf(full)
                    ))
                    .append("\n");
            });
            writeOutputFile(
                outDir.resolve(Application
                                   .getTranslator()
                                   .translate("output" +
                                              ".risk_zones_file_name") +
                               ".txt"), riskZonesContent.toString()
            );
        });

        dialog.setOnSelectWorst(() -> Pair.of(
            this.getSimView(),
            resFut.join().worstEarthquake()
        ));

        dialog.setVisible(true);
    }

    public Theme getTheme() {
        return this.theme;
    }

    public void setTheme(Theme theme) {
        this.theme = theme;
        this.repopulate();
    }

    public void dispose() {
        this.playground.close();
        this.frame.dispose();
    }

    public OptionalInt askForRangedInteger(int min, int max, String question) {
        int id = 0;
        String input = JOptionPane.showInputDialog(
            this.frame,
            String.format(
                Application.getTranslator().translate(question) +
                " " +
                Application.getTranslator().translate("input.integer_ranged"),
                min,
                max
            ),
            Application.getTranslator().translate("input"),
            JOptionPane.QUESTION_MESSAGE
        );

        if (input == null || input.isEmpty()) {
            return OptionalInt.empty();
        }

        try {
            id = Integer.parseInt(input.trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                this.frame,
                String.format(
                    Application
                        .getTranslator()
                        .translate("error.invalid_integer"), input
                ),
                Application.getTranslator().translate("error"),
                JOptionPane.ERROR_MESSAGE
            );
            return OptionalInt.empty();
        }

        return OptionalInt.of(id);
    }

    public Optional<Boolean> askForBoolean(String message, boolean def) {
        Object[] options = {
            Application.getTranslator().translate("yes"),
            Application.getTranslator().translate("no"),
            Application.getTranslator().translate("cancel")
        };

        int result = JOptionPane.showOptionDialog(
            this.frame,
            message,
            Application.getTranslator().translate("question"),
            JOptionPane.YES_NO_CANCEL_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            def ? options[0] : options[1]
        );

        return switch (result) {
            case 0 -> Optional.of(true);
            case 1 -> Optional.of(false);
            default -> Optional.empty();
        };
    }
}