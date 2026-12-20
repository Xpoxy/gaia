package com.stellarith.gaia.gui;

import com.stellarith.gaia.sim.Simulation;
import com.stellarith.i18n.Translator;
import java.nio.file.Path;
import javax.swing.JFileChooser;
import javax.swing.JFrame;

public class Application {
    private static final Translator translator;
    private static SimWindow simWindow = null;

    static {
        translator = new Translator();
    }

    public static SimWindow getSimWindow() {
        return simWindow;
    }

    public static void run() {
        chooseSim(null);
    }

    public static Translator getTranslator() {
        return translator;
    }

    public static void chooseSim(JFrame parent) {
        JFileChooser chooser = new JFileChooser(System.getProperty("user.dir"));
        chooser.setDialogTitle(getTranslator().translate("file.load.title"));
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        chooser.setAcceptAllFileFilterUsed(false);

        int result = chooser.showOpenDialog(parent);

        if (result == JFileChooser.APPROVE_OPTION) {
            showSim(chooser.getSelectedFile().toPath());
        }
    }

    public static void showSim(Path path) {
        if (simWindow != null) {
            simWindow.dispose();
        }
        var sim = new Simulation(path);
        System.out.println(sim.bakeForAllLeyLines(p -> {
        }));
        simWindow = new SimWindow(sim);
    }
}
