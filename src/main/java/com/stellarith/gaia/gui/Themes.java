package com.stellarith.gaia.gui;

import com.stellarith.gui.Theme;
import java.awt.Color;

public record Themes() {
    public static final Theme DARK;
    public static final Theme LIGHT;

    public static final Theme DEFAULT;

    static {
        LIGHT = new Theme.Builder()
            .withColor("background", Color.WHITE)
            .withColor("foreground", Color.BLACK)
            .withColor("road.diffuse", Color.GRAY)
            .withColor("road.critical.diffuse", Color.ORANGE)
            .withColor("road.evac.diffuse", Color.BLUE)
            .withColor("road.destroyed.diffuse", Color.RED)
            .withColor("road.distro.diffuse", Color.GREEN)
            .withColor("node.diffuse", Color.GRAY)
            .withColor("district.diffuse", Color.BLUE)
            .withColor("district.isolated.diffuse", Color.RED)
            .withColor("district.isolated.border", Color.BLACK)
            .withColor("evac.diffuse", Color.GREEN)
            .withColor("storage.diffuse", Color.MAGENTA)
            .withColor("earthquake.diffuse", Color.RED)
            .withColor("earthquake.range.diffuse", Color.RED.darker())
            .withContrast(Color::darker)
            .build();
        DARK = new Theme.Builder()
            .withColor("background", Color.DARK_GRAY)
            .withColor("foreground", Color.WHITE)
            .withColor("road.diffuse", Color.GRAY)
            .withColor("road.critical.diffuse", Color.ORANGE)
            .withColor("road.evac.diffuse", Color.CYAN)
            .withColor("road.destroyed.diffuse", Color.RED)
            .withColor("road.distro.diffuse", Color.GREEN)
            .withColor("node.diffuse", Color.GRAY)
            .withColor("district.diffuse", Color.CYAN)
            .withColor("district.isolated.diffuse", Color.RED)
            .withColor("district.isolated.border", Color.BLACK)
            .withColor("evac.diffuse", Color.GREEN)
            .withColor("storage.diffuse", Color.PINK)
            .withColor("earthquake.diffuse", Color.RED)
            .withColor("earthquake.range.diffuse", Color.RED.darker())
            .withContrast(Color::brighter)
            .build();

        DEFAULT = LIGHT;
    }
}
