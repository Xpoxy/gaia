package com.stellarith.gaia.gui;

import com.stellarith.gaia.gui.renderer.BoxRenderer2D;
import com.stellarith.gui.Theme;
import com.stellarith.gui.Themes;
import com.stellarith.gui.color.DiffuseColor;
import com.stellarith.starjust.render2d.Sculpture2D;
import com.stellarith.starjust.render2d.World2D;
import com.stellarith.starjust.render2d.gui.WorldView2D;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSplitPane;

public class SimWindow {
    private static int count = 0;
    private final JFrame frame;
    private World2D<Graphics2D> world;
    private WorldView2D worldView;
    private Theme theme;

    public SimWindow(String projectName) {
        World2D<Graphics2D> world = new World2D<>();
        var sculpt = new Sculpture2D<>(new BoxRenderer2D(
            new DiffuseColor(
            () -> this.theme,
            "foreground"
        ), 40.0, 40.0
        ));
        sculpt.instantiate();
        world.addSculpture(sculpt);

        JFrame frame = new JFrame(projectName + " - Gaia");

        frame.setSize(1200, 800);
        frame.setLocationRelativeTo(null);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.world = world;
        this.frame = frame;
        this.setTheme(Themes.DEFAULT);
        count++;
    }

    private void repopulate() {
        JPanel main = new JPanel(new BorderLayout());
        //main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        this.frame.setContentPane(main);

        JPanel header = new JPanel();
        header.setPreferredSize(new Dimension(0, 40));
        main.add(header, BorderLayout.NORTH);

        JPanel footer = new JPanel();
        footer.setPreferredSize(new Dimension(0, 40));
        main.add(footer, BorderLayout.SOUTH);

        JPanel left = new JPanel(new BorderLayout());
        left.setBackground(this.theme.getColor("background"));
        JPanel right = new JPanel();
        right.setBackground(Color.BLUE);

        WorldView2D worldView = new WorldView2D(this.world);
        worldView.setBackground(Color.RED);
        left.add(worldView);
        this.worldView = worldView;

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

    public void update() {
        this.world.update();
    }
}
