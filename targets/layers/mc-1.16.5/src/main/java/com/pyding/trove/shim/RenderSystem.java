package com.pyding.trove.shim;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;

public final class RenderSystem {
    private static final FloatBuffer BUFFER = BufferUtils.createFloatBuffer(16);
    private static final PoseStack MODEL_VIEW = new PoseStack();
    private static final int SMOOTH = 7425, FLAT = 7424, PROJECTION = 5889, MODEL = 5888;

    public static void enableBlend() {
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
    }

    public static void defaultBlendFunc() {
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
    }

    public static void blendFunc(GlStateManager.SourceFactor from, GlStateManager.DestFactor to) {
        com.mojang.blaze3d.systems.RenderSystem.blendFunc(from, to);
    }

    public static void enableDepthTest() {
        com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
    }

    public static void disableDepthTest() {
        com.mojang.blaze3d.systems.RenderSystem.disableDepthTest();
    }

    public static void depthMask(boolean write) {
        com.mojang.blaze3d.systems.RenderSystem.depthMask(write);
    }

    public static void enableCull() {
        com.mojang.blaze3d.systems.RenderSystem.enableCull();
    }

    public static void disableCull() {
        com.mojang.blaze3d.systems.RenderSystem.disableCull();
    }

    public static void enableScissor(int x, int y, int width, int height) {
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        GL11.glScissor(x, y, Math.max(0, width), Math.max(0, height));
    }

    public static void disableScissor() {
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    public static void clear(int mask, boolean checkError) {
        com.mojang.blaze3d.systems.RenderSystem.clear(mask, checkError);
    }

    public static void setShaderColor(float r, float g, float b, float a) {
        com.mojang.blaze3d.systems.RenderSystem.color4f(r, g, b, a);
    }

    public static void setShaderTexture(int unit, ResourceLocation texture) {
        Minecraft.getInstance().getTextureManager().bind(texture);
    }

    public static void setShaderLights(Vector3f first, Vector3f second) {
        Matrix4f identity = new Matrix4f();
        identity.setIdentity();
        GlStateManager.setupLevelDiffuseLighting(first, second, identity);
    }

    static void beginDraw(boolean textured) {
        com.mojang.blaze3d.systems.RenderSystem.disableAlphaTest();
        com.mojang.blaze3d.systems.RenderSystem.disableLighting();
        com.mojang.blaze3d.systems.RenderSystem.shadeModel(SMOOTH);
        if (textured) com.mojang.blaze3d.systems.RenderSystem.enableTexture();
        else com.mojang.blaze3d.systems.RenderSystem.disableTexture();
    }

    static void endDraw() {
        com.mojang.blaze3d.systems.RenderSystem.shadeModel(FLAT);
        com.mojang.blaze3d.systems.RenderSystem.enableTexture();
        com.mojang.blaze3d.systems.RenderSystem.enableAlphaTest();
        com.mojang.blaze3d.systems.RenderSystem.defaultAlphaFunc();
    }

    private static Matrix4f read(int matrix) {
        BUFFER.clear();
        GL11.glGetFloatv(matrix, BUFFER);
        com.pyding.trove.shim.math.Matrix4f result = new com.pyding.trove.shim.math.Matrix4f();
        BUFFER.get(result.m);
        BUFFER.clear();
        return Poses.vanilla(result);
    }

    private static void write(Matrix4f matrix) {
        com.mojang.blaze3d.systems.RenderSystem.loadIdentity();
        com.mojang.blaze3d.systems.RenderSystem.multMatrix(matrix);
    }

    public static Matrix4f getProjectionMatrix() {
        return read(GL11.GL_PROJECTION_MATRIX);
    }

    public static void setProjectionMatrix(Matrix4f matrix) {
        com.mojang.blaze3d.systems.RenderSystem.matrixMode(PROJECTION);
        write(matrix);
        com.mojang.blaze3d.systems.RenderSystem.matrixMode(MODEL);
    }

    public static PoseStack getModelViewStack() {
        if (MODEL_VIEW.clear()) Poses.set(MODEL_VIEW, read(GL11.GL_MODELVIEW_MATRIX));
        return MODEL_VIEW;
    }

    public static void applyModelViewMatrix() {
        write(MODEL_VIEW.last().pose());
    }

    private RenderSystem() {}
}
