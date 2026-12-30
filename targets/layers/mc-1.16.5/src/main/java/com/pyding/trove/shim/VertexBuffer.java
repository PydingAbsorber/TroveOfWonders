package com.pyding.trove.shim;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.math.Matrix4f;

public final class VertexBuffer implements AutoCloseable {
    private final com.mojang.blaze3d.vertex.VertexBuffer buffer = new com.mojang.blaze3d.vertex.VertexBuffer(DefaultVertexFormat.POSITION_TEX_COLOR);

    public void bind() {}

    public void upload(BufferBuilder data) {
        buffer.upload(data);
    }

    public void drawWithShader(Matrix4f view, Matrix4f projection) {
        RenderSystem.beginDraw(true);
        buffer.bind();
        DefaultVertexFormat.POSITION_TEX_COLOR.setupBufferState(0);
        buffer.draw(view, Buffers.QUADS);
        com.mojang.blaze3d.vertex.VertexBuffer.unbind();
        DefaultVertexFormat.POSITION_TEX_COLOR.clearBufferState();
        RenderSystem.endDraw();
    }

    public static void unbind() {}

    @Override
    public void close() {
        buffer.close();
    }
}
