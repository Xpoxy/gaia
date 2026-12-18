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

    class Combined<T> implements Renderer2D<T> {
        private Renderer2D<T>[] renderers;

        public Combined(Renderer2D<T>... renderers) {
            this.renderers = renderers;
        }

        @Override
        public void redraw(
            T context,
            Vector2 screenPosition,
            double rotation,
            Vector2 screenScale
        ) {
            for (Renderer2D<T> renderer : this.renderers) {
                renderer.redraw(context, screenPosition, rotation, screenScale);
            }
        }
    }
}
