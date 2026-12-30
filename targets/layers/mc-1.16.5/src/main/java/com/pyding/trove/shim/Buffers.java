package com.pyding.trove.shim;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class Buffers {
    static final int QUADS = 7;
    private static final List<BufferBuilder> POOL = new ArrayList<>();
    private static final Map<BufferBuilder, VertexFormat> FORMATS = new IdentityHashMap<>();

    public static BufferBuilder begin(VertexFormat format) {
        BufferBuilder free = null;
        for (BufferBuilder buffer : POOL) if (!buffer.building()) free = buffer;
        if (free == null) POOL.add(free = new BufferBuilder(4096));
        free.begin(QUADS, format);
        FORMATS.put(free, format);
        return free;
    }

    public static BufferBuilder end(BufferBuilder buffer) {
        buffer.end();
        return buffer;
    }

    public static void draw(BufferBuilder buffer) {
        RenderSystem.beginDraw(FORMATS.get(buffer) != DefaultVertexFormat.POSITION_COLOR);
        BufferUploader.end(buffer);
        RenderSystem.endDraw();
    }

    private Buffers() {}
}
