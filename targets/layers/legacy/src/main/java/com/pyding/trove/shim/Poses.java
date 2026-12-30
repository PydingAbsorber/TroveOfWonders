package com.pyding.trove.shim;

import com.pyding.trove.mc.PoseStack;
import com.pyding.trove.shim.math.Matrix4f;
import org.lwjgl.opengl.GL11;

public final class Poses {
    public static <T> T vanilla(T value) {
        return value;
    }

    public static Matrix4f of(PoseStack pose) {
        return new Matrix4f(pose.last().pose());
    }

    public static void mul(PoseStack pose, Matrix4f matrix) {
        pose.last().pose().mul(matrix);
    }

    public static void setModelView(PoseStack stack, Matrix4f matrix) {
        stack.last().pose().set(matrix);
        RenderSystem.applyModelViewMatrix();
    }

    public static void gl(PoseStack pose, Runnable draw) {
        gl(pose.last().pose(), draw);
    }

    public static void gl(Matrix4f pose, Runnable draw) {
        GL11.glPushMatrix();
        RenderSystem.multiply(pose);
        draw.run();
        GL11.glPopMatrix();
    }

    private Poses() {}
}
