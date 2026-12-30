package com.pyding.trove.mc;

import com.pyding.trove.shim.RenderSystem;
import com.pyding.trove.shim.math.Matrix4f;
import com.pyding.trove.shim.math.Vector3f;
import org.lwjgl.opengl.GL11;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Arrays;

public class BufferBuilder implements VertexConsumer {
    private static final int FLOATS = 6, BYTES = FLOATS * 4;
    private static ByteBuffer shared = ByteBuffer.allocateDirect(1 << 16).order(ByteOrder.nativeOrder());
    private static final Vector3f POINT = new Vector3f();
    public final VertexFormat format;
    private int[] data = new int[FLOATS * 64];
    private int size;
    private float x, y, z, u, v;
    private int color;

    public BufferBuilder(VertexFormat format) {
        this.format = format;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public BufferBuilder vertex(float x, float y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
        return this;
    }

    public BufferBuilder vertex(Matrix4f matrix, float x, float y, float z) {
        matrix.transformPosition(x, y, z, POINT);
        return vertex(POINT.x, POINT.y, POINT.z);
    }

    public BufferBuilder uv(float u, float v) {
        this.u = u;
        this.v = v;
        return this;
    }

    public BufferBuilder color(int r, int g, int b, int a) {
        color = ByteOrder.nativeOrder() == ByteOrder.LITTLE_ENDIAN ? a << 24 | b << 16 | g << 8 | r : r << 24 | g << 16 | b << 8 | a;
        return this;
    }

    public void endVertex() {
        if (size + FLOATS > data.length) data = Arrays.copyOf(data, data.length * 2);
        data[size++] = Float.floatToRawIntBits(x);
        data[size++] = Float.floatToRawIntBits(y);
        data[size++] = Float.floatToRawIntBits(z);
        data[size++] = Float.floatToRawIntBits(u);
        data[size++] = Float.floatToRawIntBits(v);
        data[size++] = color;
    }

    @Override
    public void vertex(float x, float y, float z, float r, float g, float b, float a, float u, float v, int overlay, int light, float nx, float ny, float nz) {
        float shade = RenderSystem.shade(nx, ny, nz) * 255;
        boolean hurt = overlay != OverlayTexture.NO_OVERLAY;
        vertex(x, y, z).uv(u, v).color(channel(hurt ? r * 0.7F + 0.3F : r, shade), channel(hurt ? g * 0.5F : g, shade), channel(hurt ? b * 0.5F : b, shade), (int) (a * 255)).endVertex();
    }

    private static int channel(float value, float shade) {
        return Math.min(255, (int) (value * shade));
    }

    public void draw() {
        if (size == 0) return;
        if (shared.capacity() < size * 4) shared = ByteBuffer.allocateDirect(size * 8).order(ByteOrder.nativeOrder());
        shared.clear();
        shared.asIntBuffer().put(data, 0, size);
        FloatBuffer floats = shared.asFloatBuffer();
        boolean textured = format == VertexFormat.TEXTURED;
        GL11.glEnableClientState(GL11.GL_VERTEX_ARRAY);
        GL11.glVertexPointer(3, BYTES, floats);
        GL11.glEnableClientState(GL11.GL_COLOR_ARRAY);
        shared.position(20);
        GL11.glColorPointer(4, true, BYTES, shared);
        if (textured) {
            GL11.glEnableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
            floats.position(3);
            GL11.glTexCoordPointer(2, BYTES, floats);
        }
        GL11.glDrawArrays(GL11.GL_QUADS, 0, size / FLOATS);
        GL11.glDisableClientState(GL11.GL_VERTEX_ARRAY);
        GL11.glDisableClientState(GL11.GL_COLOR_ARRAY);
        if (textured) GL11.glDisableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
        shared.clear();
    }

    public void clear() {
        size = 0;
    }
}
