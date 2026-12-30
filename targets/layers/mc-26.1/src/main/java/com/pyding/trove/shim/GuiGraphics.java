package com.pyding.trove.shim;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;
import org.joml.Matrix4f;

public final class GuiGraphics {
    private final PoseStack pose = new PoseStack();
    private final MultiBufferSource.BufferSource buffers = Minecraft.getInstance().renderBuffers().bufferSource();
    @Nullable
    private final GuiGraphicsExtractor direct;

    public GuiGraphics(@Nullable GuiGraphicsExtractor direct) {
        this.direct = direct;
    }

    public static void screen(GuiGraphicsExtractor target, java.util.function.Consumer<GuiGraphics> drawing) {
        Window window = Minecraft.getInstance().getWindow();
        int width = window.getGuiScaledWidth(), height = window.getGuiScaledHeight();
        if (window.getWidth() <= 0 || window.getHeight() <= 0) return;
        RenderSystem.begin(window.getWidth(), window.getHeight());
        GuiGraphics g = new GuiGraphics(null);
        try {
            RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0, (float) window.getWidth() / window.getGuiScale(), (float) window.getHeight() / window.getGuiScale(), 0, -10000, 10000), VertexSorting.ORTHOGRAPHIC_Z);
            drawing.accept(g);
            g.flush();
        } finally {
            RenderSystem.end();
        }
        Elements.submit(target, new BlitRenderState(RenderPipelines.GUI_TEXTURED_PREMULTIPLIED_ALPHA,
                TextureSetup.singleTexture(RenderSystem.view(), com.mojang.blaze3d.systems.RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST)),
                new Matrix3x2f(target.pose()).scale((float) window.getWidth() / window.getGuiScale() / width, (float) window.getHeight() / window.getGuiScale() / height),
                0, 0, width, height, 0, 1, 1, 0, -1, null));
    }

    public PoseStack pose() {
        return pose;
    }

    public MultiBufferSource.BufferSource bufferSource() {
        return buffers;
    }

    public void flush() {
        if (direct != null) return;
        buffers.endBatch();
        RenderSystem.reset();
    }

    public void setColor(float r, float g, float b, float a) {
        RenderSystem.setShaderColor(r, g, b, a);
    }

    private void transformed(Runnable drawing) {
        Matrix4f m = pose.last().pose();
        direct.pose().pushMatrix();
        direct.pose().mul(new Matrix3x2f(m.m00(), m.m01(), m.m10(), m.m11(), m.m30(), m.m31()));
        drawing.run();
        direct.pose().popMatrix();
    }

    public void fill(int x0, int y0, int x1, int y1, int argb) {
        fillGradient(x0, y0, x1, y1, argb, argb);
    }

    public void fillGradient(int x0, int y0, int x1, int y1, int top, int bottom) {
        if (direct != null) {
            transformed(() -> direct.fillGradient(x0, y0, x1, y1, top, bottom));
            return;
        }
        Matrix4f m = pose.last().pose();
        VertexConsumer buffer = buffers.getBuffer(RenderSystem.fill());
        buffer.addVertex(m, x0, y0, 0).setColor(top);
        buffer.addVertex(m, x0, y1, 0).setColor(bottom);
        buffer.addVertex(m, x1, y1, 0).setColor(bottom);
        buffer.addVertex(m, x1, y0, 0).setColor(top);
    }

    public void renderOutline(int x, int y, int width, int height, int argb) {
        fill(x, y, x + width, y + 1, argb);
        fill(x, y + height - 1, x + width, y + height, argb);
        fill(x, y + 1, x + 1, y + height - 1, argb);
        fill(x + width - 1, y + 1, x + width, y + height - 1, argb);
    }

    public void quad(boolean additive, float ax, float ay, int ac, float bx, float by, int bc, float cx, float cy, int cc, float dx, float dy, int dc) {
        Matrix4f m = pose.last().pose();
        VertexConsumer buffer = buffers.getBuffer(RenderSystem.quad(additive));
        buffer.addVertex(m, ax, ay, 0).setColor(ac);
        buffer.addVertex(m, bx, by, 0).setColor(bc);
        buffer.addVertex(m, cx, cy, 0).setColor(cc);
        buffer.addVertex(m, dx, dy, 0).setColor(dc);
    }

    public void blit(Identifier texture, int x, int y, int width, int height, float u, float v, int uw, int vh, int texW, int texH) {
        int color = RenderSystem.color();
        if (direct != null) {
            var pipeline = RenderSystem.pipeline(true, RenderSystem.isAdditive(), false, false);
            transformed(() -> direct.blit(pipeline, texture, x, y, u, v, width, height, uw, vh, texW, texH, color));
            return;
        }
        Matrix4f m = pose.last().pose();
        VertexConsumer buffer = buffers.getBuffer(RenderSystem.blit(texture));
        float u0 = u / texW, u1 = (u + uw) / texW, v0 = v / texH, v1 = (v + vh) / texH;
        buffer.addVertex(m, x, y, 0).setUv(u0, v0).setColor(color);
        buffer.addVertex(m, x, y + height, 0).setUv(u0, v1).setColor(color);
        buffer.addVertex(m, x + width, y + height, 0).setUv(u1, v1).setColor(color);
        buffer.addVertex(m, x + width, y, 0).setUv(u1, v0).setColor(color);
    }

    public void blit(Identifier texture, int x, int y, int u, int v, int width, int height) {
        blit(texture, x, y, width, height, u, v, width, height, 256, 256);
    }

    public void drawString(Font font, String text, int x, int y, int argb) {
        drawString(font, text, x, y, argb, true);
    }

    public void drawString(Font font, String text, int x, int y, int argb, boolean shadow) {
        drawString(font, Component.literal(text), x, y, argb, shadow);
    }

    public void drawString(Font font, Component text, int x, int y, int rgb, boolean shadow) {
        int argb = (rgb & 0xFC000000) == 0 ? rgb | 0xFF000000 : rgb;
        if (direct != null) transformed(() -> direct.text(font, text, x, y, argb, shadow));
        else font.drawInBatch(text, x, y, argb, shadow, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightCoordsUtil.FULL_BRIGHT);
    }

    public void renderItem(ItemStack stack, int x, int y) {
        if (stack.isEmpty()) return;
        if (direct != null) {
            transformed(() -> direct.item(stack, x, y));
            return;
        }
        flush();
        pose.pushPose();
        pose.translate(x + 8, y + 8, 150);
        pose.scale(16, -16, 16);
        ItemStackRenderState state = state(stack);
        Minecraft.getInstance().gameRenderer.getLighting().setupFor(state.usesBlockLight() ? Lighting.Entry.ITEMS_3D : Lighting.Entry.ITEMS_FLAT);
        render(state, pose);
        pose.popPose();
        flush();
    }

    public static ItemStackRenderState state(ItemStack stack) {
        ItemStackRenderState state = new ItemStackRenderState();
        Minecraft mc = Minecraft.getInstance();
        mc.getItemModelResolver().updateForTopItem(state, stack, ItemDisplayContext.GUI, mc.level, null, 0);
        return state;
    }

    private static void render(ItemStackRenderState state, PoseStack pose) {
        var features = Minecraft.getInstance().gameRenderer.getFeatureRenderDispatcher();
        state.submit(pose, features.getSubmitNodeStorage(), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
        features.renderAllFeatures();
    }

    public static void renderItem(ItemStack stack, PoseStack pose) {
        render(state(stack), pose);
    }
}
