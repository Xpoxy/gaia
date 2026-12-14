package com.stellarith.gui.color;

import java.awt.Color;
import java.util.function.Function;
import org.jetbrains.annotations.NotNull;

public class ModulatedColor extends ThemedColor {
    private final ThemedColor base;
    private final Function<Color, Color> modulator;

    public ModulatedColor(ThemedColor base, Function<Color, Color> modulator) {
        super(base.themeSupplier);
        this.base = base;
        this.modulator = modulator;
    }

    @Override
    public @NotNull Color get() {
        return this.modulator.apply(this.base.get());
    }
}
