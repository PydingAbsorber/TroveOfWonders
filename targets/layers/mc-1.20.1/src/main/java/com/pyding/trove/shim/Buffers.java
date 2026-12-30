package com.pyding.trove.shim;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexFormat;

import java.util.ArrayList;
import java.util.List;

public final class Buffers {
    private static final List<BufferBuilder> POOL = new ArrayList<>();

    public static BufferBuilder begin(VertexFormat.Mode mode, VertexFormat format) {
        BufferBuilder free = null;
        for (BufferBuilder buffer : POOL) if (!buffer.building()) free = buffer;
        if (free == null) POOL.add(free = new BufferBuilder(4096));
        free.begin(mode, format);
        return free;
    }

    private Buffers() {}
}
