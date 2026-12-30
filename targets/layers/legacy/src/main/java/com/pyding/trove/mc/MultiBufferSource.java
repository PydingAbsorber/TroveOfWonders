package com.pyding.trove.mc;

import com.pyding.trove.old.Gl;
import com.pyding.trove.shim.RenderSystem;

import java.util.LinkedHashMap;
import java.util.Map;

public interface MultiBufferSource {
    VertexConsumer getBuffer(RenderType type);

    final class BufferSource implements MultiBufferSource {
        private final Map<RenderType, BufferBuilder> buffers = new LinkedHashMap<>();

        @Override
        public VertexConsumer getBuffer(RenderType type) {
            return buffers.computeIfAbsent(type, t -> new BufferBuilder(DefaultVertexFormat.POSITION_TEX_COLOR));
        }

        public void endBatch() {
            for (Map.Entry<RenderType, BufferBuilder> entry : buffers.entrySet()) {
                BufferBuilder buffer = entry.getValue();
                if (buffer.isEmpty()) continue;
                boolean translucent = entry.getKey().translucent();
                Gl.bind(entry.getKey().texture());
                RenderSystem.beginDraw(true);
                Gl.alpha(true, 0.1F);
                Gl.blend(translucent);
                if (translucent) RenderSystem.defaultBlendFunc();
                Gl.cull(false);
                buffer.draw();
                Gl.cull(true);
                RenderSystem.endDraw();
                buffer.clear();
            }
        }
    }
}
