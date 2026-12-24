package com.stellarith.gaia.gui;

import com.stellarith.collections.Pair;
import com.stellarith.gaia.sim.earthquake.Earthquake;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;

public class BakeProgressDialog extends JDialog {
    private final JProgressBar[] bars = new JProgressBar[2];
    private Runnable onExport = null;
    private Supplier<Pair<SimView2D, Integer>> onSelectWorst = null;

    public BakeProgressDialog(Window parent) {
        super(
            parent,
            Application.getTranslator().translate("progress"),
            ModalityType.MODELESS
        );

        String[] titles = {
            Application.getTranslator().translate("bake.simulation.progress"),
            Application.getTranslator().translate("bake.fortification.progress")
        };

        JPanel barPanel = new JPanel(new GridLayout(
            this.bars.length,
            1,
            0,
            16
        ));
        for (int i = 0;
             i < this.bars.length;
             i++
        ) {
            this.bars[i] = new JProgressBar(0, 100);
            this.bars[i].setStringPainted(true);

            JPanel row = new JPanel(new BorderLayout(0, 4));
            row.add(new javax.swing.JLabel(titles[i]), BorderLayout.NORTH);
            row.add(this.bars[i], BorderLayout.CENTER);
            barPanel.add(row);
        }

        JPanel center = new JPanel(new java.awt.GridBagLayout());
        java.awt.GridBagConstraints constraints = new java.awt.GridBagConstraints();
        constraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        center.add(barPanel, constraints);

        JButton selectWorstButton = new JButton(Application
            .getTranslator()
            .translate("action.select_worst_earthquake"));
        selectWorstButton.addActionListener(event -> {
            var view = this.onSelectWorst.get();
            Earthquake.strike(view.left().getPlayground(), view.right());
        });

        JButton exportButton = new JButton(Application
            .getTranslator()
            .translate("action.export"));
        exportButton.addActionListener(event -> {
            this.export();
        });

        JButton okButton = new JButton(Application
            .getTranslator()
            .translate("action.ok"));
        okButton.addActionListener(event -> this.dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(selectWorstButton);
        buttons.add(exportButton);
        buttons.add(okButton);

        selectWorstButton.setEnabled(false);
        exportButton.setEnabled(false);
        okButton.setEnabled(false);
        this.setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        for (var bar : this.bars) {
            bar.addChangeListener(event -> {
                boolean complete = true;
                for (var other : this.bars) {
                    complete &= other.getValue() >= other.getMaximum();
                }
                selectWorstButton.setEnabled(complete);
                exportButton.setEnabled(complete);
                okButton.setEnabled(complete);
                this.setDefaultCloseOperation(complete
                    ? DISPOSE_ON_CLOSE
                    : DO_NOTHING_ON_CLOSE);
            });
        }

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        content.add(center, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        this.setContentPane(content);

        this.getRootPane().setDefaultButton(okButton);
        this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        this.setSize(680, 360);
        this.setResizable(false);
        this.setLocationRelativeTo(parent);
    }

    public void setOnSelectWorst(Supplier<Pair<SimView2D, Integer>> onSelectWorst) {
        this.onSelectWorst = onSelectWorst;
    }

    public void setBarMax(int barIndex, int value) {
        if (SwingUtilities.isEventDispatchThread()) {
            this.bars[barIndex].setMaximum(value);
        } else {
            SwingUtilities.invokeLater(() -> this.bars[barIndex].setMaximum(
                value));
        }
    }

    public void addBarProgress(int barIndex, int value) {
        var bar = this.bars[barIndex];
        if (SwingUtilities.isEventDispatchThread()) {
            bar.setValue(bar.getValue() + value);
        } else {
            SwingUtilities.invokeLater(() -> bar.setValue(bar.getValue() +
                                                          value));
        }
    }

    public void setOnExport(Runnable onExport) {
        this.onExport = onExport;
    }

    private void export() {
        this.onExport.run();
    }

    public void completeProgress(int barIndex) {
        var bar = this.bars[barIndex];
        if (SwingUtilities.isEventDispatchThread()) {
            bar.setValue(bar.getMaximum());
        } else {
            SwingUtilities.invokeLater(() -> bar.setValue(bar.getMaximum()));
        }
    }
}
