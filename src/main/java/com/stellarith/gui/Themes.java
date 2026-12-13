package com.stellarith.gui;

import java.awt.Color;

public record Themes() {
    public static final Theme DARK;
    public static final Theme LIGHT;

    public static final Theme DEFAULT;

    static {
        LIGHT = new Theme.Builder()
            .withColor("background", Color.WHITE)
            .withColor("foreground", Color.BLACK)
            .build();
        DARK = new Theme.Builder()
            .withColor("background", Color.BLACK)
            .withColor("foreground", Color.WHITE)
            .build();

        DEFAULT = LIGHT;
    }
}
