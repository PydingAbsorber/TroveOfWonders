package com.pyding.trove.shim;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.pyding.trove.shim.math.Matrix4f;
import com.pyding.trove.shim.math.Vector3f;

import java.nio.FloatBuffer;

public final class Poses {
    public static com.mojang.math.Matrix4f vanilla(Matrix4f matrix) {
        com.mojang.math.Matrix4f result = new com.mojang.math.Matrix4f();
        result.load(FloatBuffer.wrap(matrix.m));
        return result;
    }

    public static com.mojang.math.Vector3f vanilla(Vector3f v) {
        return new com.mojang.math.Vector3f(v.x, v.y, v.z);
    }

    public static Matrix4f of(PoseStack pose) {
        Matrix4f result = new Matrix4f();
        pose.last().pose().store(FloatBuffer.wrap(result.m));
        return result;
    }

    public static void mul(PoseStack pose, Matrix4f matrix) {
        com.mojang.math.Matrix4f vanilla = vanilla(matrix);
        pose.last().pose().multiply(vanilla);
        pose.last().normal().mul(new com.mojang.math.Matrix3f(vanilla));
    }

    public static void setModelView(PoseStack stack, Matrix4f matrix) {
        stack.last().pose().load(vanilla(matrix));
        RenderSystem.applyModelViewMatrix();
    }

    private Poses() {}
}
