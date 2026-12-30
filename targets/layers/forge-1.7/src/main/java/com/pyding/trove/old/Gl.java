package com.pyding.trove.old;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public final class Gl {
    private static void set(int flag, boolean on) {
        if (on) GL11.glEnable(flag);
        else GL11.glDisable(flag);
    }

    public static void bind(ResourceLocation texture) {
        VC.mc().getTextureManager().bindTexture(texture);
    }

    public static void alpha(boolean on, float above) {
        set(GL11.GL_ALPHA_TEST, on);
        GL11.glAlphaFunc(GL11.GL_GREATER, above);
    }

    public static void blend(boolean on) {
        set(GL11.GL_BLEND, on);
    }

    public static void blendFunc(int from, int to) {
        OpenGlHelper.glBlendFunc(from, to, 1, 0);
    }

    public static void depth(boolean on) {
        set(GL11.GL_DEPTH_TEST, on);
    }

    public static void depthMask(boolean on) {
        GL11.glDepthMask(on);
    }

    public static void cull(boolean on) {
        set(GL11.GL_CULL_FACE, on);
    }

    public static void lighting(boolean on) {
        if (on) RenderHelper.enableStandardItemLighting();
        else RenderHelper.disableStandardItemLighting();
    }

    public static void texture(boolean on) {
        set(GL11.GL_TEXTURE_2D, on);
    }

    public static void color(float r, float g, float b) {
        GL11.glColor4f(r, g, b, 1);
    }

    public static void resetColor() {
        color(1, 1, 1);
    }

    private Gl() {}
}
