package com.stellarith.gaia.gui;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.stellarith.gaia.gui.renderer.BoxRenderer2D;
import com.stellarith.gaia.gui.renderer.LineRenderer2D;
import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gui.Theme;
import com.stellarith.gui.color.DiffuseColor;
import com.stellarith.math.Vector2;
import com.stellarith.starjust.Behavior;
import com.stellarith.starjust.render2d.Scene2D;
import com.stellarith.starjust.render2d.Sculpture2D;
import java.awt.BorderLayout;
import java.awt.Graphics2D;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.swing.JCheckBoxMenuItem;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JToolBar;

public class SimWindow {
    private final JFrame frame;
    private final Scene2D<Graphics2D> scene;
    private final Simulation sim;
    private SimView2D simView;
    private Theme theme;

    public SimWindow(Simulation sim) {
        this.theme = Themes.DEFAULT;
        Scene2D<Graphics2D> scene = new Scene2D<>();

        // road
        var baseColor = new DiffuseColor(() -> this.theme, "road.diffuse");
        var sculpt = new Sculpture2D<>(new LineRenderer2D(
            baseColor,
            baseColor.contrasted(),
            2,
            8.0,
            120.0
        ));
        sculpt.instantiate();
        scene.getWorld().addSculpture(sculpt);

        // evac zone

        JFrame frame = new JFrame(sim.getScenario().getName() + " - Gaia");

        frame.setSize(1200, 800);
        frame.setLocationRelativeTo(null);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.sim = sim;
        this.scene = scene;
        this.frame = frame;
        this.repopulate();
    }

    public Scene2D<Graphics2D> getScene() {
        return this.scene;
    }

    private void repopulate() {
        JPanel main = new JPanel(new BorderLayout());
        //main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        this.frame.setContentPane(main);

        JPanel header = new JPanel(new BorderLayout());
        JMenuBar toolbar = new JMenuBar();
        JMenu fileMenu = new JMenu(Application
            .getTranslator()
            .translate("file.title"));
        fileMenu.add(new JMenuItem(Application
            .getTranslator()
            .translate("file.load")));
        fileMenu.add(new JMenuItem(Application
            .getTranslator()
            .translate("file.export")));
        JMenu sceMenu = new JMenu(Application
            .getTranslator()
            .translate("simulation.title"));
        sceMenu.add(new JMenuItem(Application
            .getTranslator()
            .translate("simulation.start")));
        sceMenu.add(new JMenuItem(Application
            .getTranslator()
            .translate("simulation.reset")));
        JMenu selectMenu = new JMenu(Application
            .getTranslator()
            .translate("selection.title"));
        selectMenu.add(new JMenuItem(Application
            .getTranslator()
            .translate("selection.earthquakeById")));
        selectMenu.add(new JMenuItem(Application
            .getTranslator()
            .translate("selection.worstEarthquake")));
        JMenu viewMenu = new JMenu(Application
            .getTranslator()
            .translate("view.title"));
        JMenu layersMenu = new JMenu(Application
            .getTranslator()
            .translate("view.layers"));
        viewMenu.add(layersMenu);
        layersMenu.add(new JCheckBoxMenuItem(
            Application
                .getTranslator()
                .translate("layers.damage"), true
        ));
        layersMenu.add(new JCheckBoxMenuItem(
            Application
                .getTranslator()
                .translate("layers.assignment"), true
        ));
        layersMenu.add(new JCheckBoxMenuItem(
            Application
                .getTranslator()
                .translate("layers.isolated"), true
        ));
        layersMenu.add(new JCheckBoxMenuItem(
            Application
                .getTranslator()
                .translate("layers.critical"), true
        ));
        layersMenu.add(new JCheckBoxMenuItem(
            Application
                .getTranslator()
                .translate("layers.distribution"),
            true
        ));
        JMenu helpMenu = new JMenu(Application
            .getTranslator()
            .translate("help.title"));
        JMenu languageMenu = new JMenu(Application
            .getTranslator()
            .translate("help.selectLanguage"));
        Application.getTranslator().forEachLocale((locale, translations) -> {
            String label = translations
                .getAsJsonObject("meta")
                .get("name")
                .getAsString();

            JMenuItem item = new JMenuItem(label);
            item.addActionListener(e -> Application
                .getTranslator()
                .setLocale(locale));
            languageMenu.add(item);
        });
        helpMenu.add(languageMenu);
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

        JToolBar footer = new JToolBar();
        footer.add(new JLabel(Application
            .getTranslator()
            .translate("footer.progress")));
        var prog = new JProgressBar();
        prog.setValue(100);
        footer.add(prog);
        footer.add(new JLabel("300/300 | " +
                              Application
                                  .getTranslator()
                                  .translate("footer.progress.finished")));
        main.add(footer, BorderLayout.SOUTH);

        JPanel left = new JPanel(new BorderLayout());
        left.setBackground(this.theme.getColor("background"));

        JPanel right = new JPanel();
        right.setBackground(this.theme.getColor("background"));
        right.add(new JLabel("Summary"));
        var stats = new JTextArea("Lorem ipsum dolor sit amet");
        stats.setEditable(false);
        right.add(stats);

        SimView2D simView = new SimView2D(this.scene.getWorld());
        this.scene.addBehavior(simView::updateBehavior);
        simView.repopulate(this.sim, () -> this.theme);
        left.add(simView);
        this.simView = simView;

        JSplitPane split = new JSplitPane(
            JSplitPane.HORIZONTAL_SPLIT,
            left,
            right
        );
        split.setResizeWeight(0.6);
        //split.setDividerSize(0);
        main.add(split, BorderLayout.CENTER);

        this.frame.setVisible(true);
    }

    public Theme getTheme() {
        return this.theme;
    }

    public void setTheme(Theme theme) {
        this.theme = theme;
        this.repopulate();
    }
}
