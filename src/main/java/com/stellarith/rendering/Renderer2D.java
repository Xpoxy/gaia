package com.stellarith.rendering;

import com.stellarith.math.Vector2;

public interface Renderer2D {
    void redraw(Vector2 screenPosition, double rotation);
}
