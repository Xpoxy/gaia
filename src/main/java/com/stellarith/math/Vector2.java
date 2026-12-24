package com.stellarith.math;

import com.stellarith.hash.Hasher;

public class Vector2 {
    public static final Hasher<Vector2> HASHER;
    public static final Vector2 ZERO;
    public static final Vector2 ONE;
    public static final Vector2 X_AXIS;
    public static final Vector2 Y_AXIS;

    static {
        HASHER = new Hasher<>() {
            @Override
            public int hash(Vector2 value) {
                long h = this.mix(this.bits(value.x));
                h = this.mix(h + this.bits(value.y));
                return (int) h;
            }

            @Override
            public boolean similar(Vector2 lhs, Vector2 rhs) {
                return lhs.equals(rhs);
            }

            private long bits(double d) {
                return Double.doubleToLongBits(d + 0.0);
            }

            private long mix(long z) {
                // MurmurHash3 64-bit finalizer
                z = (z ^ (z >>> 33)) * 0xff51afd7ed558ccdL;
                z = (z ^ (z >>> 33)) * 0xc4ceb9fe1a85ec53L;
                return z ^ (z >>> 33);
            }
        };
        ZERO = new Vector2(0.0, 0.0);
        ONE = new Vector2(1.0, 1.0);
        X_AXIS = new Vector2(1.0, 0.0);
        Y_AXIS = new Vector2(0.0, 1.0);
    }

    public double x;
    public double y;

    public Vector2(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public static Vector2 splat(double n) {
        return new Vector2(n, n);
    }

    public double lengthSquared() {
        return this.x * this.x + this.y * this.y;
    }

    public double length() {
        return Math.sqrt(this.lengthSquared());
    }

    public Vector2 normalized() {
        double len = this.length();
        return new Vector2(this.x / len, this.y / len);
    }

    public Vector2 add(Vector2 rhs) {
        return new Vector2(this.x + rhs.x, this.y + rhs.y);
    }

    public Vector2 sub(Vector2 rhs) {
        return new Vector2(this.x - rhs.x, this.y - rhs.y);
    }

    public Vector2 mul(Vector2 rhs) {
        return new Vector2(this.x * rhs.x, this.y * rhs.y);
    }

    public Vector2 mul(double rhs) {
        return new Vector2(this.x * rhs, this.y * rhs);
    }

    public Vector2 div(Vector2 rhs) {
        return new Vector2(this.x / rhs.x, this.y / rhs.y);
    }

    public Vector2 div(double rhs) {
        return new Vector2(this.x / rhs, this.y / rhs);
    }

    public double dot(Vector2 rhs) {
        return this.x * rhs.x + this.y * rhs.y;
    }

    public Vector2 floor() {
        return new Vector2(Math.floor(this.x), Math.floor(this.y));
    }

    public Vector2 ceil() {
        return new Vector2(Math.ceil(this.x), Math.ceil(this.y));
    }

    public Vector2 round() {
        return new Vector2(Math.round(this.x), Math.round(this.y));
    }

    @Override
    public String toString() {
        return "{" + this.x + ", " + this.y + '}';
    }

    public double angleTo(Vector2 rhs) {
        return Math.acos(this.dot(rhs) / this.length() / rhs.length());
    }

    public double angle() {
        return this.angleTo(Vector2.X_AXIS);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }
        Vector2 vector2 = (Vector2) o;
        return Double.compare(this.x, vector2.x) == 0 &&
               Double.compare(this.y, vector2.y) == 0;
    }
}
