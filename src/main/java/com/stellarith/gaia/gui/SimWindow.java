package com.stellarith.gaia.gui;

import com.stellarith.gaia.gui.behavior.CameraController2D;
import com.stellarith.gaia.sim.Simulation;
import com.stellarith.gui.Theme;
import com.stellarith.starjust.render2d.Scene2D;
import java.awt.BorderLayout;
import java.awt.Graphics2D;
import java.awt.event.ItemListener;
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

        JFrame frame = new JFrame(sim.getScenario().getName() + " - Gaia");

        frame.setSize(1200, 800);
        frame.setLocationRelativeTo(null);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.sim = sim;
        this.scene = scene;
        this.frame = frame;
        this.repopulate();
    }

    public SimView2D getSimView() {
        return simView;
    }

    public Scene2D<Graphics2D> getScene() {
        return this.scene;
    }

    private void repopulate() {
        this.scene.clear();

        JPanel main = new JPanel(new BorderLayout());
        //main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        this.frame.setContentPane(main);

        SimView2D simView = new SimView2D(this.scene.getWorld());
        simView.setBackground(this.theme.getColor("background"));
        var camController = new CameraController2D(() -> simView
            .getWorld()
            .getMainCamera());
        simView.addMouseWheelListener(camController::applyMouseWheelEvent);
        this.scene.addBehavior(camController);
        this.scene.addBehavior(simView::updateBehavior);
        simView.repopulate(this.sim, () -> this.theme);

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
        var reset = new JMenuItem(Application
            .getTranslator()
            .translate("simulation.reset"));
        reset.addActionListener(e -> {
            this.sim.reset();
            simView.updateVisuals();
        });
        sceMenu.add(reset);
        JMenu selectMenu = new JMenu(Application
            .getTranslator()
            .translate("selection.title"));
        selectMenu.add(new JMenuItem(Application
            .getTranslator()
            .translate("selection.earthquake_by_id")));
        selectMenu.add(new JMenuItem(Application
            .getTranslator()
            .translate("selection.worst_earthquake")));
        JMenu viewMenu = new JMenu(Application
            .getTranslator()
            .translate("view.title"));
        JMenu layersMenu = new JMenu(Application
            .getTranslator()
            .translate("view.layers"));
        viewMenu.add(layersMenu);
        ItemListener updateVisualsEvent = e -> simView.updateVisuals();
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
