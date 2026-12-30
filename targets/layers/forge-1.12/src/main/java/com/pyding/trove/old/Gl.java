package com.pyding.trove.old;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

public final class Gl {
    public static void bind(ResourceLocation texture) {
        VC.mc().getTextureManager().bindTexture(texture);
    }

    public static void alpha(boolean on, float above) {
        if (on) GlStateManager.enableAlpha();
        else GlStateManager.disableAlpha();
        GlStateManager.alphaFunc(516, above);
    }

    public static void blend(boolean on) {
        if (on) GlStateManager.enableBlend();
        else GlStateManager.disableBlend();
    }

    public static void blendFunc(int from, int to) {
        GlStateManager.tryBlendFuncSeparate(from, to, 1, 0);
    }

    public static void depth(boolean on) {
        if (on) GlStateManager.enableDepth();
        else GlStateManager.disableDepth();
    }

    public static void depthMask(boolean on) {
        GlStateManager.depthMask(on);
    }

    public static void cull(boolean on) {
        if (on) GlStateManager.enableCull();
        else GlStateManager.disableCull();
    }

    public static void lighting(boolean on) {
        if (on) net.minecraft.client.renderer.RenderHelper.enableStandardItemLighting();
        else net.minecraft.client.renderer.RenderHelper.disableStandardItemLighting();
    }

    public static void texture(boolean on) {
        if (on) GlStateManager.enableTexture2D();
        else GlStateManager.disableTexture2D();
    }

    public static void color(float r, float g, float b) {
        GlStateManager.resetColor();
        GlStateManager.color(r, g, b, 1);
    }

    public static void resetColor() {
        color(1, 1, 1);
    }

    private Gl() {}
}
