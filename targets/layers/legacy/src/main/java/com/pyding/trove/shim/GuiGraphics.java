package com.pyding.trove.shim;

import com.pyding.trove.mc.BufferBuilder;
import com.pyding.trove.mc.Component;
import com.pyding.trove.mc.DefaultVertexFormat;
import com.pyding.trove.mc.Font;
import com.pyding.trove.mc.FormattedText;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.mc.MultiBufferSource;
import com.pyding.trove.mc.PoseStack;
import com.pyding.trove.mc.TextComponent;
import com.pyding.trove.old.Gl;
import com.pyding.trove.old.VC;
import com.pyding.trove.shim.math.Matrix4f;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GuiGraphics {
    public static final int FULL_BRIGHT = 0xF000F0;
    private static final MultiBufferSource.BufferSource BUFFERS = new MultiBufferSource.BufferSource();
    private final PoseStack pose;

    public GuiGraphics(PoseStack pose) {
        this.pose = pose;
    }

    public PoseStack pose() {
        return pose;
    }

    public MultiBufferSource.BufferSource bufferSource() {
        return BUFFERS;
    }

    public void flush() {
        BUFFERS.endBatch();
    }

    private BufferBuilder corner(BufferBuilder buffer, float x, float y, int argb) {
        return buffer.vertex(pose.last().pose(), x, y, 0).color(argb >> 16 & 255, argb >> 8 & 255, argb & 255, argb >>> 24);
    }

    public void fill(int x1, int y1, int x2, int y2, int argb) {
        fillGradient(x1, y1, x2, y2, argb, argb);
    }

    public void fillGradient(int x1, int y1, int x2, int y2, int from, int to) {
        flush();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        BufferBuilder buffer = Buffers.begin(DefaultVertexFormat.POSITION_COLOR);
        corner(buffer, x1, y1, from).endVertex();
        corner(buffer, x1, y2, to).endVertex();
        corner(buffer, x2, y2, to).endVertex();
        corner(buffer, x2, y1, from).endVertex();
        Buffers.draw(buffer);
        RenderSystem.enableCull();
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
        Gl.bind(texture);
        float[] c = RenderSystem.COLOR;
        int argb = (int) (c[3] * 255) << 24 | (int) (c[0] * 255) << 16 | (int) (c[1] * 255) << 8 | (int) (c[2] * 255);
        float u0 = u / textureWidth, u1 = (u + regionWidth) / textureWidth, v0 = v / textureHeight, v1 = (v + regionHeight) / textureHeight;
        RenderSystem.disableCull();
        BufferBuilder buffer = Buffers.begin(DefaultVertexFormat.POSITION_TEX_COLOR);
        corner(buffer, x, y, argb).uv(u0, v0).endVertex();
        corner(buffer, x, y + height, argb).uv(u0, v1).endVertex();
        corner(buffer, x + width, y + height, argb).uv(u1, v1).endVertex();
        corner(buffer, x + width, y, argb).uv(u1, v0).endVertex();
        Buffers.draw(buffer);
        RenderSystem.enableCull();
    }

    public void setColor(float r, float g, float b, float a) {
        flush();
        RenderSystem.setShaderColor(r, g, b, a);
    }

    public void drawString(Font font, String text, int x, int y, int argb) {
        drawString(font, text, x, y, argb, true);
    }

    public void drawString(Font font, String text, int x, int y, int argb, boolean shadow) {
        drawString(font, new TextComponent(text), x, y, argb, shadow);
    }

    public void drawString(Font font, FormattedText text, int x, int y, int argb) {
        drawString(font, text, x, y, argb, true);
    }

    public void drawString(Font font, FormattedText text, int x, int y, int argb, boolean shadow) {
        flush();
        int color = (argb >>> 24) == 0 ? argb | 0xFF000000 : argb;
        RenderSystem.disableDepthTest();
        text(pose.last().pose(), () -> font.draw(text, x, y, color, shadow));
        RenderSystem.enableDepthTest();
    }

    private static void text(Matrix4f pose, Runnable draw) {
        Gl.lighting(false);
        Gl.texture(true);
        Gl.alpha(true, 0.1F);
        Gl.blend(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        Poses.gl(pose, draw);
        RenderSystem.enableCull();
        Gl.resetColor();
        Gl.blend(true);
    }

    public static void outlined(Font font, FormattedText text, float x, float y, int argb, int outline, Matrix4f pose, MultiBufferSource buffers, int light) {
        ((MultiBufferSource.BufferSource) buffers).endBatch();
        FormattedText plain = new TextComponent(text.getString());
        text(pose, () -> {
            for (int dx = -1; dx <= 1; dx++) for (int dy = -1; dy <= 1; dy++) if (dx != 0 || dy != 0) font.draw(plain, x + dx, y + dy, outline, false);
        });
        text(new Matrix4f(pose).translate(0, 0, 0.03F), () -> font.draw(text, x, y, argb, false));
    }

    public void renderItem(ItemStack stack, int x, int y) {
        if (stack.isEmpty()) return;
        flush();
        Poses.gl(pose, () -> {
            GL11.glTranslatef(x, y, 50);
            VC.item(stack.raw());
        });
        afterItem();
    }

    public static void afterItem() {
        Gl.lighting(false);
        Gl.alpha(true, 0.1F);
        Gl.depth(true);
        Gl.depthMask(true);
        Gl.cull(true);
        Gl.resetColor();
        Gl.blend(true);
        RenderSystem.defaultBlendFunc();
    }
}
