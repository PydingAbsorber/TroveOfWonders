package com.pyding.trove.shim;

import com.pyding.trove.mc.BufferBuilder;
import com.pyding.trove.mc.DefaultVertexFormat;
import com.pyding.trove.mc.VertexFormat;

public final class Buffers {
    public static BufferBuilder begin(VertexFormat format) {
        return new BufferBuilder(format);
    }

    public static BufferBuilder end(BufferBuilder buffer) {
        return buffer;
    }

    public static void draw(BufferBuilder buffer) {
        RenderSystem.beginDraw(buffer.format != DefaultVertexFormat.POSITION_COLOR);
        buffer.draw();
        RenderSystem.endDraw();
    }

    private Buffers() {}
}
