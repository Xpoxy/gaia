package com.stellarith.gui;

import java.awt.Color;

public class Theme {
    public final Color background;

    private Theme(Color background) {
        this.background = background;
    }

    public static class Builder {
        private Color background;

        public Builder background(Color c) {
            this.background = c;
            return this;
        }

        public Theme build() {
            return new Theme(this.background);
        }
    }
}
