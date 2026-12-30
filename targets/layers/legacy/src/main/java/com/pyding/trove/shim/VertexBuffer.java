package com.pyding.trove.shim;

import com.pyding.trove.mc.BufferBuilder;
import com.pyding.trove.shim.math.Matrix4f;
import org.lwjgl.opengl.GL11;

public final class VertexBuffer implements AutoCloseable {
    private final int list = GL11.glGenLists(1);

    public void bind() {}

    public void upload(BufferBuilder data) {
        GL11.glNewList(list, GL11.GL_COMPILE);
        data.draw();
        GL11.glEndList();
    }

    public void drawWithShader(Matrix4f view, Matrix4f projection) {
        RenderSystem.beginDraw(true);
        GL11.glCallList(list);
        RenderSystem.endDraw();
    }

    public static void unbind() {}

    @Override
    public void close() {
        GL11.glDeleteLists(list, 1);
    }
}
