package com.stellarith.gaia.gui;

import com.stellarith.gaia.gui.renderer.BoxRenderer2D;
import com.stellarith.gaia.gui.renderer.LineRenderer2D;
import com.stellarith.gui.Theme;
import com.stellarith.gui.Themes;
import com.stellarith.gui.color.DiffuseColor;
import com.stellarith.math.Vector2;
import com.stellarith.starjust.render2d.Scene2D;
import com.stellarith.starjust.render2d.Sculpture2D;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

public class SimWindow {
    private final JFrame frame;
    private Scene2D<Graphics2D> scene;
    private SimView2D simView;
    private Theme theme;
    public SimWindow() {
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
        var baseColor2 = new DiffuseColor(
            () -> this.theme,
            "evac_zone.diffuse"
        );
        var sculpt2 = new Sculpture2D<>(new BoxRenderer2D(
            baseColor2,
            baseColor2.contrasted(),
            2,
            40.0,
            40.0
        ));
        var inst = sculpt2.instantiate();
        inst.setPosition(inst.getPosition().add(Vector2.X_AXIS.mul(40.0)));
        scene.getWorld().addSculpture(sculpt2);

        JFrame frame = new JFrame("Gaia");

        frame.setSize(1200, 800);
        frame.setLocationRelativeTo(null);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.scene = scene;
        this.frame = frame;
        this.repopulate();
    }

    public Scene2D<Graphics2D> getScene() {
        return scene;
    }

    private void repopulate() {
        JPanel main = new JPanel(new BorderLayout());
        //main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        this.frame.setContentPane(main);

        JPanel header = new JPanel(new BorderLayout());
        header.setPreferredSize(new Dimension(0, 80));
        JPanel toolbar = new JPanel();
        toolbar.add(new JButton("Load Scenario"));
        toolbar.add(new JButton("Reset Simulation"));
        toolbar.add(new JButton("Start Simulation"));
        toolbar.add(new JButton("Select Worst Quake"));
        toolbar.add(new JButton("Export Stats"));
        header.add(toolbar, BorderLayout.NORTH);
        JPanel view = new JPanel();
        view.add(new JLabel("Quake #:"));
        view.add(new JTextField("Enter Quake ID"));
        view.add(new JLabel("Layers:"));
        view.add(new JCheckBox("Damage", true));
        view.add(new JCheckBox("Assignment", true));
        view.add(new JCheckBox("Isolated", true));
        view.add(new JCheckBox("Critical", true));
        view.add(new JCheckBox("Distribution", true));
        header.add(view, BorderLayout.SOUTH);
        main.add(header, BorderLayout.NORTH);

        JPanel footer = new JPanel();
        footer.setPreferredSize(new Dimension(0, 40));
        footer.add(new JLabel("Progress:"));
        var prog = new JProgressBar();
        prog.setValue(100);
        footer.add(prog);
        footer.add(new JLabel("300/300 | Finished"));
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

    public void setTheme(Theme theme) {
        this.theme = theme;
        this.repopulate();
    }
}
