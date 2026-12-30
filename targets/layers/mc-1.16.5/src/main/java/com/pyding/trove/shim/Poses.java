package com.pyding.trove.shim;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pyding.trove.shim.math.Matrix4f;
import com.pyding.trove.shim.math.Vector3f;

import java.nio.FloatBuffer;

public final class Poses {
    public static com.mojang.math.Matrix4f vanilla(Matrix4f matrix) {
        com.mojang.math.Matrix4f result = new com.mojang.math.Matrix4f();
        load(result, matrix.m);
        return result;
    }

    private static void load(com.mojang.math.Matrix4f out, float[] m) {
        out.m00 = m[0];
        out.m10 = m[1];
        out.m20 = m[2];
        out.m30 = m[3];
        out.m01 = m[4];
        out.m11 = m[5];
        out.m21 = m[6];
        out.m31 = m[7];
        out.m02 = m[8];
        out.m12 = m[9];
        out.m22 = m[10];
        out.m32 = m[11];
        out.m03 = m[12];
        out.m13 = m[13];
        out.m23 = m[14];
        out.m33 = m[15];
    }

    static void set(PoseStack pose, com.mojang.math.Matrix4f matrix) {
        pose.last().pose().setIdentity();
        pose.last().pose().multiply(matrix);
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
        load(stack.last().pose(), matrix.m);
        RenderSystem.applyModelViewMatrix();
    }

    private Poses() {}
}
