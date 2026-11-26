package com.stellarith.math;

public class Vector2 {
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
}
