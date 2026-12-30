package com.pyding.trove.shim.math;

public class Matrix3f {
    private final Matrix4f full = new Matrix4f();

    public Matrix3f rotationZYX(float z, float y, float x) {
        full.identity().rotateZ(z).rotateY(y).rotateX(x);
        return this;
    }

    public Vector3f transform(Vector3f v) {
        return full.transformDirection(v.x, v.y, v.z, v);
    }
}
