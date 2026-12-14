package com.stellarith.gaia.sim.earthquake;

import com.stellarith.math.Vector2;

/**
 * @param position point in space
 */
public record Earthquake(
    Vector2 position,
    double magnitude
)
{}
