package com.stellarith.gui.color;

import com.stellarith.gui.Theme;
import java.awt.Color;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;

public class DiffuseColor extends ThemedColor {
    private final String specifier;

    public DiffuseColor(Supplier<Theme> themeSupplier, String specifier) {
        super(themeSupplier);
        this.specifier = specifier;
    }

    @Override
    @NotNull
    public Color get() {
        Color c = this.getTheme().getColor(this.specifier);
        assert c != null;
        return c;
    }
}
