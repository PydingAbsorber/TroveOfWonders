package com.pyding.trove.shim.model;

import com.pyding.trove.mc.PoseStack;
import com.pyding.trove.mc.VertexConsumer;
import com.pyding.trove.shim.math.Matrix4f;
import com.pyding.trove.shim.math.Vector3f;

final class PartVertices {
    private static final Vector3f NORMAL = new Vector3f(), POINT = new Vector3f();

    static void transform(PoseStack pose, ModelPart part) {
        Matrix4f m = pose.last().pose();
        m.translate(part.x / 16, part.y / 16, part.z / 16);
        if (part.zRot != 0) m.rotateZ(part.zRot);
        if (part.yRot != 0) m.rotateY(part.yRot);
        if (part.xRot != 0) m.rotateX(part.xRot);
        if (part.xScale != 1 || part.yScale != 1 || part.zScale != 1) m.scale(part.xScale, part.yScale, part.zScale);
    }

    static void quad(PoseStack pose, VertexConsumer out, float[] quad, int light, int overlay) {
        Matrix4f m = pose.last().pose();
        m.transformDirection(quad[20], quad[21], quad[22], NORMAL).normalize();
        for (int i = 0; i < 20; i += 5) {
            m.transformPosition(quad[i] / 16, quad[i + 1] / 16, quad[i + 2] / 16, POINT);
            out.vertex(POINT.x, POINT.y, POINT.z, 1, 1, 1, 1, quad[i + 3], quad[i + 4], overlay, light, NORMAL.x, NORMAL.y, NORMAL.z);
        }
    }

    private PartVertices() {}
}
