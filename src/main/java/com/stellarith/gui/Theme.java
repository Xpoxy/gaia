package com.stellarith.gui;

import com.stellarith.collections.HashMap;
import com.stellarith.hash.Hashers;
import java.awt.Color;
import java.util.function.Function;
import org.jetbrains.annotations.Nullable;

public class Theme {
    private final HashMap<String, Color> colors;
    private final Function<Color, Color> contrast;

    private Theme(
        HashMap<String, Color> colors,
        Function<Color, Color> contrast
    ) {
        this.colors = colors;
        this.contrast = contrast;
    }

    public Function<Color, Color> getContrast() {
        return contrast;
    }

    @Nullable
    public Color getColor(String specifier) {
        return this.colors.get(specifier);
    }

    @Nullable
    public Color getColorOr(String specifier, Color def) {
        Color has = this.colors.get(specifier);
        if (has != null) {
            return has;
        }
        return def;
    }

    public static class Builder {
        private final HashMap<String, Color> colors;
        private Function<Color, Color> contrast;

        public Builder(boolean ignoreCase) {
            this.colors = new HashMap<>(ignoreCase
                ? Hashers.STRING_CASE_INSENSITIVE
                : Hashers.STRING);
            this.contrast = Color::darker;
        }

        public Builder() {
            this(true);
        }

        public Builder withColor(String specifier, Color c) {
            this.colors.insert(specifier, c);
            return this;
        }

        public Builder withContrast(Function<Color, Color> contrast) {
            this.contrast = contrast;
            return this;
        }

        public Theme build() {
            return new Theme(this.colors, this.contrast);
        }
    }
}
