package com.pyding.trove.shim;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlas;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.OptionalDouble;
import java.util.OptionalInt;

public final class VertexBuffer implements AutoCloseable {
    private GpuBuffer vertices;
    private int count;

    public static void draw(MeshData mesh) {
        com.pyding.trove.shim.RenderSystem.mesh(mesh.drawState().format()).draw(mesh);
    }

    public void upload(MeshData mesh) {
        try (mesh) {
            count = mesh.drawState().indexCount();
            vertices = RenderSystem.getDevice().createBuffer(() -> "Trove scene", GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer());
        }
    }

    public void draw() {
        var transforms = RenderSystem.getDynamicUniforms().writeTransform(RenderSystem.getModelViewMatrix(), new Vector4f(1), new Vector3f(), new Matrix4f());
        var indices = RenderSystem.getSequentialBuffer(VertexFormat.Mode.QUADS);
        GpuBuffer index = indices.getBuffer(count);
        try (var pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Trove scene", RenderSystem.outputColorTextureOverride, OptionalInt.empty(),
                RenderSystem.outputDepthTextureOverride, OptionalDouble.empty())) {
            pass.setPipeline(com.pyding.trove.shim.RenderSystem.pipeline(true, false, true, true));
            RenderSystem.bindDefaultUniforms(pass);
            pass.setUniform("DynamicTransforms", transforms);
            pass.bindTexture("Sampler0", Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS).getTextureView(),
                    RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST, true));
            pass.setVertexBuffer(0, vertices);
            pass.setIndexBuffer(index, indices.type());
            pass.drawIndexed(0, 0, count, 1);
        }
    }

    @Override
    public void close() {
        if (vertices != null) vertices.close();
        vertices = null;
    }
}
