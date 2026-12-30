package com.pyding.trove.shim;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

public final class Poses {
    public static void mul(PoseStack pose, Matrix4f matrix) {
        pose.last().pose().mul(matrix);
        pose.last().normal().mul(new Matrix3f(matrix));
    }

    public static void setModelView(PoseStack stack, Matrix4f matrix) {
        stack.last().pose().set(matrix);
        RenderSystem.applyModelViewMatrix();
    }

    private Poses() {}
}
