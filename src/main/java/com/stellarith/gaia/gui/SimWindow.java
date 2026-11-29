package com.stellarith.gaia.gui;

import com.stellarith.gui.Theme;
import com.stellarith.gui.Themes;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSplitPane;

public class SimWindow {
    private static int count = 0;
    private final JFrame frame;
    private Theme theme;

    public SimWindow(String projectName) {
        JFrame frame = new JFrame(projectName + " - Gaia");

        frame.setSize(1200, 800);
        frame.setLocationRelativeTo(null);

        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        this.frame = frame;
        this.setTheme(Themes.DEFAULT);
        count++;
    }

    private void redraw() {
        JPanel main = new JPanel(new BorderLayout());
        //        main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        this.frame.setContentPane(main);

        JPanel header = new JPanel();
        header.setPreferredSize(new Dimension(0, 40));
        main.add(header, BorderLayout.NORTH);

        JPanel footer = new JPanel();
        footer.setPreferredSize(new Dimension(0, 40));
        main.add(footer, BorderLayout.SOUTH);

        JPanel left = new JPanel();
        left.setBackground(this.theme.background);
        JPanel right = new JPanel();
        right.setBackground(Color.BLUE);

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
        this.redraw();
    }
}
