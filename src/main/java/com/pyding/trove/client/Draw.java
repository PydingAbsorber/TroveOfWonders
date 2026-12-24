package com.pyding.trove.client;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import com.pyding.trove.ChestType;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.client.render.ChestModels;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.joml.Matrix4f;

public final class Draw {
    private static final ResourceLocation GLOW = gui("glow");

    public static ResourceLocation gui(String name) {
        return TroveOfWonders.id("textures/gui/" + name + ".png");
    }

    public static int argb(int rgb, float alpha) {
        return (int) (Mth.clamp(alpha, 0, 1) * 255) << 24 | rgb & 0xFFFFFF;
    }

    public static int mix(int a, int b, float t) {
        int r = (int) Mth.lerp(t, a >> 16 & 255, b >> 16 & 255), g = (int) Mth.lerp(t, a >> 8 & 255, b >> 8 & 255), l = (int) Mth.lerp(t, a & 255, b & 255);
        return r << 16 | g << 8 | l;
    }

    public static void texture(GuiGraphics g, ResourceLocation texture, float x, float y, int width, int height) {
        texture(g, texture, x, y, width, height, 0, 0, width, height, width, height);
    }

    public static void texture(GuiGraphics g, ResourceLocation texture, float x, float y, float width, float height, int u, int v, int uw, int vh, int texW, int texH) {
        g.flush();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(width / uw, height / vh, 1);
        g.blit(texture, 0, 0, uw, vh, u, v, uw, vh, texW, texH);
        g.pose().popPose();
    }

    public static void starTexture(GuiGraphics g, ResourceLocation texture, float cx, float cy, float size) {
        texture(g, texture, cx - size / 2, cy - size / 2, size, size, 0, 0, 16, 16, 16, 16);
    }

    public static void glow(GuiGraphics g, float cx, float cy, float size, int rgb, float alpha) {
        if (alpha <= 0 || size <= 0) return;
        g.flush();
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.setShaderColor((rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F, Math.min(1, alpha));
        g.pose().pushPose();
        g.pose().translate(cx - size / 2, cy - size / 2, 0);
        g.pose().scale(size / 64, size / 64, 1);
        g.blit(GLOW, 0, 0, 64, 64, 0, 0, 64, 64, 64, 64);
        g.pose().popPose();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.defaultBlendFunc();
    }

    public static void quad(GuiGraphics g, boolean additive, float ax, float ay, int ac, float bx, float by, int bc, float cx, float cy, int cc, float dx, float dy, int dc) {
        g.flush();
        RenderSystem.enableBlend();
        if (additive) RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        else RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        Matrix4f m = g.pose().last().pose();
        BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        buffer.addVertex(m, ax, ay, 0).setColor(ac);
        buffer.addVertex(m, bx, by, 0).setColor(bc);
        buffer.addVertex(m, cx, cy, 0).setColor(cc);
        buffer.addVertex(m, dx, dy, 0).setColor(dc);
        BufferUploader.drawWithShader(buffer.buildOrThrow());
        RenderSystem.enableCull();
        RenderSystem.defaultBlendFunc();
    }

    public static void beam(GuiGraphics g, float x1, float y1, float w1, float x2, float y2, float w2, int rgb, float alpha) {
        float dx = x2 - x1, dy = y2 - y1, len = Mth.sqrt(dx * dx + dy * dy);
        if (len < 0.01F || alpha <= 0) return;
        float nx = -dy / len, ny = dx / len;
        int near = argb(rgb, alpha), side = argb(rgb, 0);
        quad(g, true, x1, y1, near, x2, y2, side, x2 + nx * w2, y2 + ny * w2, side, x1 + nx * w1, y1 + ny * w1, side);
        quad(g, true, x1, y1, near, x2, y2, side, x2 - nx * w2, y2 - ny * w2, side, x1 - nx * w1, y1 - ny * w1, side);
    }

    public static void cap(GuiGraphics g, float x, float y, float dx, float dy, float radius, int rgb, float alpha) {
        float middle = (float) Mth.atan2(-dy, -dx);
        int near = argb(rgb, alpha), edge = argb(rgb, 0);
        int n = 10;
        for (int i = 0; i < n; i++) {
            float a = middle + Mth.PI * ((float) i / n - 0.5F), b = middle + Mth.PI * ((i + 1F) / n - 0.5F);
            quad(g, true, x, y, near, x + Mth.cos(a) * radius, y + Mth.sin(a) * radius, edge, x + Mth.cos(b) * radius, y + Mth.sin(b) * radius, edge, x, y, near);
        }
    }

    public static void ring(GuiGraphics g, float cx, float cy, float radius, float width, int rgb, float alpha) {
        if (alpha <= 0 || radius <= 0) return;
        int mid = argb(rgb, alpha), edge = argb(rgb, 0);
        float inner = Math.max(0, radius - width), outer = radius + width;
        int n = 32;
        for (int i = 0; i < n; i++) {
            float a = Mth.TWO_PI * i / n, b = Mth.TWO_PI * (i + 1) / n;
            float ca = Mth.cos(a), sa = Mth.sin(a), cb = Mth.cos(b), sb = Mth.sin(b);
            quad(g, true, cx + ca * inner, cy + sa * inner, edge, cx + ca * radius, cy + sa * radius, mid, cx + cb * radius, cy + sb * radius, mid, cx + cb * inner, cy + sb * inner, edge);
            quad(g, true, cx + ca * radius, cy + sa * radius, mid, cx + ca * outer, cy + sa * outer, edge, cx + cb * outer, cy + sb * outer, edge, cx + cb * radius, cy + sb * radius, mid);
        }
    }

    public static String itemName(ItemStack stack) {
        ItemEnchantments stored = stack.get(DataComponents.STORED_ENCHANTMENTS);
        if (stored != null && !stored.isEmpty()) {
            var first = stored.entrySet().iterator().next();
            return Enchantment.getFullname(first.getKey(), first.getIntValue()).getString();
        }
        return stack.getHoverName().getString();
    }

    public static void item(GuiGraphics g, ItemStack stack, float cx, float cy, float scale, float degrees, boolean count) {
        if (scale <= 0.01F) return;
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(cx, cy, 0);
        if (degrees != 0) pose.mulPose(Axis.ZP.rotationDegrees(degrees));
        pose.scale(scale, scale, 1);
        pose.translate(-8, -8, -100);
        g.renderItem(stack, 0, 0);
        if (count && stack.getCount() > 1) {
            String text = String.valueOf(stack.getCount());
            float s = text.length() > 2 ? 0.7F : 1;
            Font font = Minecraft.getInstance().font;
            pose.translate(17 - font.width(text) * s, 17 - 8 * s, 200);
            pose.scale(s, s, 1);
            g.drawString(font, text, 0, 0, 0xFFFFFFFF, true);
        }
        g.flush();
        pose.popPose();
    }

    public static void centered(GuiGraphics g, Component text, float cx, float y, float scale, int argb) {
        if ((argb >>> 24) < 8) return;
        Font font = Minecraft.getInstance().font;
        g.pose().pushPose();
        g.pose().translate(cx, y, 0);
        g.pose().scale(scale, scale, 1);
        g.drawString(font, text, -font.width(text) / 2, 0, argb, true);
        g.flush();
        g.pose().popPose();
    }

    public static void chest(GuiGraphics g, ChestType type, String animation, float seconds, float cx, float bottom, float size, float yaw) {
        g.flush();
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(cx, bottom, 60);
        pose.scale(size, -size, size);
        pose.mulPose(Axis.XP.rotationDegrees(22));
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.translate(-0.5F, 0, -0.5F);
        RenderSystem.enableDepthTest();
        Lighting.setupFor3DItems();
        ChestModels.render(type, animation, seconds, Direction.SOUTH, pose, g.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        g.flush();
        pose.popPose();
    }

    private Draw() {}
}
