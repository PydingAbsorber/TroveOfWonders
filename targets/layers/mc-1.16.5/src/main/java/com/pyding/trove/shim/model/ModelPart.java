package com.pyding.trove.shim.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public final class ModelPart {
    public float x, y, z, xRot, yRot, zRot, xScale, yScale, zScale;
    public boolean visible = true;
    private final List<float[]> quads = new ArrayList<>();
    private final Map<String, ModelPart> children;
    private final PartPose initial;

    ModelPart(CubeListBuilder cubes, PartPose pose, Map<String, ModelPart> children, int width, int height) {
        this.children = children;
        this.initial = pose;
        for (CubeListBuilder.Cube cube : cubes.cubes) box(cube, width, height);
        resetPose();
    }

    private void box(CubeListBuilder.Cube c, int width, int height) {
        float x0 = c.x() - c.grow().x(), y0 = c.y() - c.grow().y(), z0 = c.z() - c.grow().z();
        float x1 = c.x() + c.w() + c.grow().x(), y1 = c.y() + c.h() + c.grow().y(), z1 = c.z() + c.d() + c.grow().z();
        if (c.mirror()) {
            float swap = x1;
            x1 = x0;
            x0 = swap;
        }
        float[] a = {x0, y0, z0}, b = {x1, y0, z0}, d = {x1, y1, z0}, e = {x0, y1, z0};
        float[] f = {x0, y0, z1}, g = {x1, y0, z1}, h = {x1, y1, z1}, i = {x0, y1, z1};
        float u0 = c.u(), u1 = u0 + c.d(), u2 = u1 + c.w(), u3 = u2 + c.w(), u4 = u2 + c.d(), u5 = u4 + c.w();
        float v0 = c.v(), v1 = v0 + c.d(), v2 = v1 + c.h();
        quad(c.mirror(), width, height, u2, v1, u4, v2, 1, 0, 0, g, b, d, h);
        quad(c.mirror(), width, height, u0, v1, u1, v2, -1, 0, 0, a, f, i, e);
        quad(c.mirror(), width, height, u1, v0, u2, v1, 0, -1, 0, g, f, a, b);
        quad(c.mirror(), width, height, u2, v1, u3, v0, 0, 1, 0, d, e, i, h);
        quad(c.mirror(), width, height, u1, v1, u2, v2, 0, 0, -1, b, a, e, d);
        quad(c.mirror(), width, height, u4, v1, u5, v2, 0, 0, 1, f, g, h, i);
    }

    private void quad(boolean mirror, float width, float height, float u0, float v0, float u1, float v1, float nx, float ny, float nz, float[]... corners) {
        float[] us = {u1, u0, u0, u1}, vs = {v0, v0, v1, v1}, out = new float[23];
        for (int n = 0; n < 4; n++) {
            int k = mirror ? 3 - n : n;
            System.arraycopy(corners[k], 0, out, n * 5, 3);
            out[n * 5 + 3] = us[k] / width;
            out[n * 5 + 4] = vs[k] / height;
        }
        out[20] = mirror ? -nx : nx;
        out[21] = ny;
        out[22] = nz;
        quads.add(out);
    }

    public void resetPose() {
        x = initial.x();
        y = initial.y();
        z = initial.z();
        xRot = initial.xRot();
        yRot = initial.yRot();
        zRot = initial.zRot();
        xScale = yScale = zScale = 1;
    }

    public boolean hasChild(String name) {
        return children.containsKey(name);
    }

    public ModelPart getChild(String name) {
        return children.get(name);
    }

    public Stream<ModelPart> getAllParts() {
        return Stream.concat(Stream.of(this), children.values().stream().flatMap(ModelPart::getAllParts));
    }

    public void render(PoseStack pose, VertexConsumer out, int light, int overlay) {
        if (!visible || quads.isEmpty() && children.isEmpty()) return;
        pose.pushPose();
        PartVertices.transform(pose, this);
        for (float[] quad : quads) PartVertices.quad(pose, out, quad, light, overlay);
        for (ModelPart child : children.values()) child.render(pose, out, light, overlay);
        pose.popPose();
    }
}
