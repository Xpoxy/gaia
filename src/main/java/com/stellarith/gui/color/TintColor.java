package com.stellarith.gui.color;

import java.awt.Color;
import org.jetbrains.annotations.NotNull;

public class TintColor extends ThemedColor {
    private final String tintSpecifier;
    private final ThemedColor base;

    public TintColor(ThemedColor base, String tintSpecifier) {
        super(base.themeSupplier);
        this.tintSpecifier = tintSpecifier;
        this.base = base;
    }

    private static Color multiply(Color a, Color b) {
        return new Color(
            a.getRed() * b.getRed() / 255,
            a.getGreen() * b.getGreen() / 255,
            a.getBlue() * b.getBlue() / 255,
            a.getAlpha() * b.getAlpha() / 255
        );
    }

    @Override
    @NotNull
    public Color get() {
        Color c = this.getTheme().getColor(this.tintSpecifier);
        assert c != null;
        return multiply(this.base.get(), c);
    }
}
