package com.pyding.trove.shim.model;

public record PartPose(float x, float y, float z, float xRot, float yRot, float zRot) {
    public static final PartPose ZERO = offset(0, 0, 0);

    public static PartPose offset(float x, float y, float z) {
        return new PartPose(x, y, z, 0, 0, 0);
    }

    public static PartPose offsetAndRotation(float x, float y, float z, float xRot, float yRot, float zRot) {
        return new PartPose(x, y, z, xRot, yRot, zRot);
    }
}
