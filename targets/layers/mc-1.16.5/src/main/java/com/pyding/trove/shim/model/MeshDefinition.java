package com.pyding.trove.shim.model;

public final class MeshDefinition {
    private final PartDefinition root = new PartDefinition(CubeListBuilder.create(), PartPose.ZERO);

    public PartDefinition getRoot() {
        return root;
    }
}
