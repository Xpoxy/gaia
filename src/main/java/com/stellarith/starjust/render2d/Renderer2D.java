package com.stellarith.starjust.render2d;

import com.stellarith.math.Vector2;

public interface Renderer2D<T> {
    void redraw(
        T context,
        Vector2 screenPosition,
        double rotation,
        Vector2 screenScale
    );

    class Dummy<T> implements Renderer2D<T> {
        public Dummy() {
        }

        @Override
        public void redraw(
            T context,
            Vector2 screenPosition,
            double rotation,
            Vector2 screenScale
        ) {
        }
    }
}
