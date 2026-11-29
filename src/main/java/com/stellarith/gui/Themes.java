package com.stellarith.gui;

import java.awt.Color;

public record Themes() {
    public static final Theme DARK;
    public static final Theme LIGHT;

    public static final Theme DEFAULT;

    static {
        LIGHT = new Theme.Builder().background(Color.WHITE).build();
        DARK = new Theme.Builder().background(Color.BLACK).build();

        DEFAULT = DARK;
    }
}
