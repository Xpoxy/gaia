package com.stellarith.gui.color;

import com.stellarith.gui.Theme;
import java.awt.Color;
import java.util.function.Supplier;
import org.jetbrains.annotations.NotNull;

public abstract class ThemedColor {
    protected final @NotNull Supplier<@NotNull Theme> themeSupplier;

    public ThemedColor(@NotNull Supplier<@NotNull Theme> themeSupplier) {
        this.themeSupplier = themeSupplier;
    }

    @NotNull
    public Theme getTheme() {
        return this.themeSupplier.get();
    }

    @NotNull
    public abstract Color get();

    public ModulatedColor darker() {
        return new ModulatedColor(this, Color::darker);
    }

    public ModulatedColor brighter() {
        return new ModulatedColor(this, Color::brighter);
    }

    public ModulatedColor contrasted() {
        return new ModulatedColor(this, this.getTheme().getContrast());
    }
}
