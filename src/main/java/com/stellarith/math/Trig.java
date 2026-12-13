package com.stellarith.math;

public class Trig {
    public static double wrapRotation(double angle) {
        return Math.IEEEremainder(angle, Math.TAU);
    }
}
