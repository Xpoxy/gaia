package com.stellarith.starjust.render2d;

import com.stellarith.math.Vector2;

public interface Renderer2D<T> {
    void redraw(
        T context,
        Vector2 screenPosition,
        double rotation,
        Vector2 screenScale
    );
}
