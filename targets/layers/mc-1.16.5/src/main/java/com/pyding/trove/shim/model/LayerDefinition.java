package com.pyding.trove.shim.model;

public record LayerDefinition(MeshDefinition mesh, int width, int height) {
    public static LayerDefinition create(MeshDefinition mesh, int width, int height) {
        return new LayerDefinition(mesh, width, height);
    }

    public ModelPart bakeRoot() {
        return mesh.getRoot().bake(width, height);
    }
}
