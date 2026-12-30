package com.pyding.trove.shim;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Matrix4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

public class GuiGraphics extends GuiComponent {
    public static final int FULL_BRIGHT = 0xF000F0;
    private final PoseStack pose;
    private final Minecraft minecraft = Minecraft.getInstance();

    public GuiGraphics(PoseStack pose) {
        this.pose = pose;
    }

    public PoseStack pose() {
        return pose;
    }

    public MultiBufferSource.BufferSource bufferSource() {
        return minecraft.renderBuffers().bufferSource();
    }

    public void flush() {
        RenderSystem.disableDepthTest();
        bufferSource().endBatch();
        RenderSystem.enableDepthTest();
    }

    public void fill(int x1, int y1, int x2, int y2, int argb) {
        flush();
        RenderSystem.beginDraw(false);
        fill(pose, x1, y1, x2, y2, argb);
        RenderSystem.endDraw();
        RenderSystem.enableBlend();
    }

    public void fillGradient(int x1, int y1, int x2, int y2, int from, int to) {
        flush();
        fillGradient(pose, x1, y1, x2, y2, from, to);
        RenderSystem.enableBlend();
        RenderSystem.endDraw();
    }

    public void renderOutline(int x, int y, int width, int height, int argb) {
        fill(x, y, x + width, y + 1, argb);
        fill(x, y + height - 1, x + width, y + height, argb);
        fill(x, y + 1, x + 1, y + height - 1, argb);
        fill(x + width - 1, y + 1, x + width, y + height - 1, argb);
    }

    public void blit(ResourceLocation texture, int x, int y, int u, int v, int width, int height) {
        blit(texture, x, y, width, height, u, v, width, height, 256, 256);
    }

    public void blit(ResourceLocation texture, int x, int y, int width, int height, float u, float v, int regionWidth, int regionHeight, int textureWidth, int textureHeight) {
        flush();
        RenderSystem.setShaderTexture(0, texture);
        RenderSystem.beginDraw(true);
        blit(pose, x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight);
        RenderSystem.endDraw();
    }

    public void setColor(float r, float g, float b, float a) {
        flush();
        RenderSystem.setShaderColor(r, g, b, a);
    }

    public void drawString(Font font, String text, int x, int y, int argb) {
        drawString(font, text, x, y, argb, true);
    }

    public void drawString(Font font, String text, int x, int y, int argb, boolean shadow) {
        font.drawInBatch(text, x, y, argb, shadow, pose.last().pose(), bufferSource(), false, 0, FULL_BRIGHT);
        flush();
    }

    public void drawString(Font font, Component text, int x, int y, int argb, boolean shadow) {
        drawString(font, text.getVisualOrderText(), x, y, argb, shadow);
    }

    public void drawString(Font font, FormattedCharSequence text, int x, int y, int argb) {
        drawString(font, text, x, y, argb, true);
    }

    private void drawString(Font font, FormattedCharSequence text, int x, int y, int argb, boolean shadow) {
        font.drawInBatch(text, x, y, argb, shadow, pose.last().pose(), bufferSource(), false, 0, FULL_BRIGHT);
        flush();
    }

    public static void outlined(Font font, FormattedCharSequence text, float x, float y, int argb, int outline, Matrix4f pose, MultiBufferSource buffers, int light) {
        FormattedCharSequence plain = sink -> text.accept((index, style, code) -> sink.accept(index, style.withColor((TextColor) null), code));
        Matrix4f front = new Matrix4f(pose);
        front.multiply(Matrix4f.createTranslateMatrix(0, 0, 0.03F));
        for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) if (dx != 0 || dy != 0) font.drawInBatch(plain, x + dx, y + dy, outline, false, pose, buffers, false, 0, light);
        font.drawInBatch(text, x, y, argb, false, front, buffers, false, 0, light);
    }

    public void renderItem(ItemStack stack, int x, int y) {
        if (stack.isEmpty()) return;
        BakedModel model = minecraft.getItemRenderer().getModel(stack, minecraft.level, minecraft.player);
        minecraft.getTextureManager().bind(TextureAtlas.LOCATION_BLOCKS);
        minecraft.getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).setFilter(false, false);
        com.mojang.blaze3d.systems.RenderSystem.enableRescaleNormal();
        com.mojang.blaze3d.systems.RenderSystem.enableAlphaTest();
        com.mojang.blaze3d.systems.RenderSystem.defaultAlphaFunc();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        pose.pushPose();
        pose.translate(x + 8, y + 8, model.isGui3d() ? 200 : 150);
        pose.last().normal().setIdentity();
        Poses.mul(pose, new com.pyding.trove.shim.math.Matrix4f().scale(1, -1, 1));
        pose.scale(16, 16, 16);
        boolean flat = !model.usesBlockLight();
        if (flat) Lighting.setupForFlatItems();
        else Lighting.setupFor3DItems();
        minecraft.getItemRenderer().render(stack, ItemTransforms.TransformType.GUI, false, pose, bufferSource(), FULL_BRIGHT, OverlayTexture.NO_OVERLAY, model);
        RenderSystem.enableDepthTest();
        bufferSource().endBatch();
        if (flat) Lighting.setupFor3DItems();
        com.mojang.blaze3d.systems.RenderSystem.disableRescaleNormal();
        pose.popPose();
    }
}
