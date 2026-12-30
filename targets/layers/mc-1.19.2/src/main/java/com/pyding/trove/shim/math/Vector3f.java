package com.pyding.trove.shim.math;

public class Vector3f {
    public float x, y, z;

    public Vector3f() {}

    public Vector3f(float x, float y, float z) {
        set(x, y, z);
    }

    public Vector3f(Vector3f v) {
        this(v.x, v.y, v.z);
    }

    public float x() {
        return x;
    }

    public float y() {
        return y;
    }

    public float z() {
        return z;
    }

    public Vector3f set(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    public Vector3f set(Vector3f v) {
        return set(v.x, v.y, v.z);
    }

    public Vector3f zero() {
        return set(0, 0, 0);
    }

    public Vector3f add(float dx, float dy, float dz) {
        return set(x + dx, y + dy, z + dz);
    }

    public Vector3f add(Vector3f v) {
        return add(v.x, v.y, v.z);
    }

    public Vector3f sub(float dx, float dy, float dz) {
        return add(-dx, -dy, -dz);
    }

    public Vector3f sub(Vector3f v) {
        return add(-v.x, -v.y, -v.z);
    }

    public Vector3f mul(float s) {
        return set(x * s, y * s, z * s);
    }

    public Vector3f div(float s) {
        return mul(1 / s);
    }

    public Vector3f negate() {
        return mul(-1);
    }

    public Vector3f lerp(Vector3f to, float t) {
        return set(x + (to.x - x) * t, y + (to.y - y) * t, z + (to.z - z) * t);
    }

    public float dot(Vector3f v) {
        return x * v.x + y * v.y + z * v.z;
    }

    public Vector3f cross(Vector3f v) {
        return set(y * v.z - z * v.y, z * v.x - x * v.z, x * v.y - y * v.x);
    }

    public float lengthSquared() {
        return dot(this);
    }

    public float length() {
        return (float) Math.sqrt(lengthSquared());
    }

    public Vector3f normalize() {
        return div(length());
    }

    public float distance(float px, float py, float pz) {
        float dx = x - px, dy = y - py, dz = z - pz;
        return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    public float distance(Vector3f v) {
        return distance(v.x, v.y, v.z);
    }
}
