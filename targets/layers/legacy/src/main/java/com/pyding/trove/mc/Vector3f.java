package com.pyding.trove.mc;

public record Vector3f(int axis) {
    public static final Vector3f XP = new Vector3f(0), YP = new Vector3f(1), ZP = new Vector3f(2);

    public Quaternion rotation(float radians) {
        return new Quaternion(axis, radians);
    }

    public Quaternion rotationDegrees(float degrees) {
        return rotation(degrees * (float) Math.PI / 180);
    }
}
