package com.pyding.trove.mc;

import com.pyding.trove.shim.math.Matrix4f;

public record Quaternion(int axis, float angle) {
    void apply(Matrix4f matrix) {
        if (axis == 0) matrix.rotateX(angle);
        else if (axis == 1) matrix.rotateY(angle);
        else matrix.rotateZ(angle);
    }
}
