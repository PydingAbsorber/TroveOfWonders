package com.pyding.trove.shim.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;

final class PartVertices {
    static void transform(PoseStack pose, ModelPart part) {
        pose.translate(part.x / 16, part.y / 16, part.z / 16);
        if (part.zRot != 0) pose.mulPose(Vector3f.ZP.rotation(part.zRot));
        if (part.yRot != 0) pose.mulPose(Vector3f.YP.rotation(part.yRot));
        if (part.xRot != 0) pose.mulPose(Vector3f.XP.rotation(part.xRot));
        if (part.xScale != 1 || part.yScale != 1 || part.zScale != 1) pose.scale(part.xScale, part.yScale, part.zScale);
    }

    static void quad(PoseStack pose, VertexConsumer out, float[] quad, int light, int overlay) {
        Vector3f normal = new Vector3f(quad[20], quad[21], quad[22]);
        normal.transform(pose.last().normal());
        for (int i = 0; i < 20; i += 5) {
            Vector4f point = new Vector4f(quad[i] / 16, quad[i + 1] / 16, quad[i + 2] / 16, 1);
            point.transform(pose.last().pose());
            out.vertex(point.x(), point.y(), point.z(), 1, 1, 1, 1, quad[i + 3], quad[i + 4], overlay, light, normal.x(), normal.y(), normal.z());
        }
    }

    private PartVertices() {}
}
