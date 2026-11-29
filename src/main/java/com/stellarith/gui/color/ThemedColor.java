package com.stellarith.gui.color;

import com.stellarith.gui.Theme;
import java.awt.Color;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;

public abstract class ThemedColor {
    protected final Supplier<Theme> themeSupplier;

    public ThemedColor(Supplier<Theme> themeSupplier) {
        this.themeSupplier = themeSupplier;
    }

    public Theme getTheme() {
        return this.themeSupplier.get();
    }

    @NotNull
    public abstract Color get();
}
