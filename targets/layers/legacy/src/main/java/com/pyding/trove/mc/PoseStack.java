package com.pyding.trove.mc;

import com.pyding.trove.shim.math.Matrix4f;

import java.util.ArrayDeque;
import java.util.Deque;

public class PoseStack {
    public record Pose(Matrix4f pose) {}

    private final Deque<Pose> stack = new ArrayDeque<>();

    public PoseStack() {
        stack.push(new Pose(new Matrix4f()));
    }

    public Pose last() {
        return stack.peek();
    }

    public void pushPose() {
        stack.push(new Pose(new Matrix4f(last().pose)));
    }

    public void popPose() {
        stack.pop();
    }

    public void translate(double x, double y, double z) {
        last().pose.translate((float) x, (float) y, (float) z);
    }

    public void scale(float x, float y, float z) {
        last().pose.scale(x, y, z);
    }

    public void mulPose(Quaternion rotation) {
        rotation.apply(last().pose);
    }
}
