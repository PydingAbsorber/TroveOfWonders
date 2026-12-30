package com.pyding.trove.shim;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.platform.DestFactor;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.SourceFactor;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.pyding.trove.TroveOfWonders;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class RenderSystem {
    private record Mode(boolean textured, boolean additive, boolean depthTest, boolean depthMask) {}

    private record Key(Mode mode, @Nullable Identifier texture) {}

    private static final BlendFunction ADDITIVE = new BlendFunction(SourceFactor.SRC_ALPHA, DestFactor.ONE, SourceFactor.ZERO, DestFactor.ONE);
    private static final Map<Mode, RenderPipeline> PIPELINES = new HashMap<>();
    private static final Map<Key, RenderType> TYPES = new HashMap<>();
    private static final Matrix4f PROJECTION = new Matrix4f();
    private static boolean depthTest, depthMask = true, additive;
    private static Identifier texture;
    private static int color = -1;
    private static GpuTexture colorTexture, depthTexture;
    private static GpuTextureView colorView, depthView;
    private static ProjectionMatrixBuffer projections;
    private static GpuBuffer lights;
    private static FogRenderer fog;

    static RenderPipeline pipeline(boolean textured, boolean additive, boolean depthTest, boolean depthMask) {
        return PIPELINES.computeIfAbsent(new Mode(textured, additive, depthTest, depthMask), mode -> {
            var builder = RenderPipeline.builder(textured ? RenderPipelines.GUI_TEXTURED_SNIPPET : RenderPipelines.GUI_SNIPPET)
                    .withLocation(TroveOfWonders.id("pipeline/game" + (textured ? "_textured" : "") + (additive ? "_additive" : "") + (depthTest ? "_test" : "") + (depthMask ? "_mask" : "")))
                    .withCull(false).withColorTargetState(new ColorTargetState(additive ? ADDITIVE : BlendFunction.TRANSLUCENT));
            if (depthTest || depthMask) builder.withDepthStencilState(new DepthStencilState(depthTest ? CompareOp.LESS_THAN_OR_EQUAL : CompareOp.ALWAYS_PASS, depthMask));
            return builder.build();
        });
    }

    private static RenderType type(boolean textured, boolean additive, boolean depthTest, boolean depthMask, @Nullable Identifier texture) {
        return TYPES.computeIfAbsent(new Key(new Mode(textured, additive, depthTest, depthMask), texture), key -> {
            var setup = RenderSetup.builder(pipeline(textured, additive, depthTest, depthMask)).bufferSize(RenderType.SMALL_BUFFER_SIZE);
            if (texture != null) setup.withTexture("Sampler0", texture, () -> com.mojang.blaze3d.systems.RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST, texture.getPath().contains("atlas")));
            return RenderType.create("trove_game", setup.createRenderSetup());
        });
    }

    static RenderType fill() {
        return type(false, false, true, true, null);
    }

    static RenderType blit(Identifier texture) {
        return type(true, additive, false, false, texture);
    }

    static RenderType quad(boolean additive) {
        return type(false, additive, false, false, null);
    }

    static RenderType mesh(com.mojang.blaze3d.vertex.VertexFormat format) {
        boolean textured = format == DefaultVertexFormat.POSITION_TEX_COLOR;
        return type(textured, additive, depthTest, depthTest && depthMask, textured ? texture : null);
    }

    static int color() {
        return color;
    }

    static boolean isAdditive() {
        return additive;
    }

    static GpuTextureView view() {
        return colorView;
    }

    static void begin(int width, int height) {
        var device = com.mojang.blaze3d.systems.RenderSystem.getDevice();
        if (colorTexture == null || colorTexture.getWidth(0) != width || colorTexture.getHeight(0) != height) {
            if (colorTexture != null) {
                colorView.close();
                colorTexture.close();
                depthView.close();
                depthTexture.close();
            }
            int target = GpuTexture.USAGE_RENDER_ATTACHMENT | GpuTexture.USAGE_TEXTURE_BINDING | GpuTexture.USAGE_COPY_DST;
            colorTexture = device.createTexture(() -> "Trove game", target, TextureFormat.RGBA8, width, height, 1, 1);
            colorView = device.createTextureView(colorTexture);
            depthTexture = device.createTexture(() -> "Trove game depth", target, Minecraft.getInstance().getMainRenderTarget().getDepthTexture().getFormat(), width, height, 1, 1);
            depthView = device.createTextureView(depthTexture);
        }
        device.createCommandEncoder().clearColorAndDepthTextures(colorTexture, 0, depthTexture, 1);
        com.mojang.blaze3d.systems.RenderSystem.outputColorTextureOverride = colorView;
        com.mojang.blaze3d.systems.RenderSystem.outputDepthTextureOverride = depthView;
        com.mojang.blaze3d.systems.RenderSystem.backupProjectionMatrix();
        if (fog == null) fog = new FogRenderer();
        com.mojang.blaze3d.systems.RenderSystem.setShaderFog(fog.getBuffer(FogRenderer.FogMode.NONE));
        getModelViewStack().pushMatrix().identity();
        reset();
    }

    static void end() {
        getModelViewStack().popMatrix();
        disableScissor();
        com.mojang.blaze3d.systems.RenderSystem.restoreProjectionMatrix();
        com.mojang.blaze3d.systems.RenderSystem.outputColorTextureOverride = null;
        com.mojang.blaze3d.systems.RenderSystem.outputDepthTextureOverride = null;
    }

    static void reset() {
        depthTest = false;
        depthMask = true;
    }

    public static void clearDepth() {
        com.mojang.blaze3d.systems.RenderSystem.getDevice().createCommandEncoder().clearDepthTexture(depthTexture, 1);
    }

    public static Matrix4fStack getModelViewStack() {
        return com.mojang.blaze3d.systems.RenderSystem.getModelViewStack();
    }

    public static void applyModelViewMatrix() {}

    public static Matrix4f getProjectionMatrix() {
        return new Matrix4f(PROJECTION);
    }

    public static VertexSorting getVertexSorting() {
        return VertexSorting.ORTHOGRAPHIC_Z;
    }

    public static void setProjectionMatrix(Matrix4f matrix, VertexSorting sorting) {
        if (projections == null) projections = new ProjectionMatrixBuffer("trove_game");
        PROJECTION.set(matrix);
        com.mojang.blaze3d.systems.RenderSystem.setProjectionMatrix(projections.getBuffer(matrix), sorting == VertexSorting.ORTHOGRAPHIC_Z ? ProjectionType.ORTHOGRAPHIC : ProjectionType.PERSPECTIVE);
    }

    public static void setShaderLights(Vector3f first, Vector3f second) {
        var device = com.mojang.blaze3d.systems.RenderSystem.getDevice();
        if (lights == null) lights = device.createBuffer(() -> "Trove lights", GpuBuffer.USAGE_COPY_DST | GpuBuffer.USAGE_UNIFORM, Lighting.UBO_SIZE);
        GpuBufferSlice slice = lights.slice(0, Lighting.UBO_SIZE);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            device.createCommandEncoder().writeToBuffer(slice, Std140Builder.onStack(stack, Lighting.UBO_SIZE).putVec3(first).putVec3(second).get());
        }
        com.mojang.blaze3d.systems.RenderSystem.setShaderLights(slice);
    }

    public static void enableScissor(int x, int y, int width, int height) {
        com.mojang.blaze3d.systems.RenderSystem.enableScissorForRenderTypeDraws(x, y, width, height);
    }

    public static void disableScissor() {
        com.mojang.blaze3d.systems.RenderSystem.disableScissorForRenderTypeDraws();
    }

    public static void setShaderTexture(int slot, Identifier id) {
        texture = id;
    }

    public static void setShaderColor(float r, float g, float b, float a) {
        color = Math.round(a * 255) << 24 | Math.round(r * 255) << 16 | Math.round(g * 255) << 8 | Math.round(b * 255);
    }

    public static void additive() {
        additive = true;
    }

    public static void defaultBlendFunc() {
        additive = false;
    }

    public static void enableDepthTest() {
        depthTest = true;
    }

    public static void disableDepthTest() {
        depthTest = false;
    }

    public static void depthMask(boolean mask) {
        depthMask = mask;
    }

    public static void enableBlend() {}

    public static void enableCull() {}

    public static void disableCull() {}

    private RenderSystem() {}
}
