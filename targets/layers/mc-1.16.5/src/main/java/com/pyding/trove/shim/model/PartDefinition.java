package com.pyding.trove.shim.model;

import java.util.LinkedHashMap;
import java.util.Map;

public final class PartDefinition {
    private final CubeListBuilder cubes;
    private final PartPose pose;
    private final Map<String, PartDefinition> children = new LinkedHashMap<>();

    PartDefinition(CubeListBuilder cubes, PartPose pose) {
        this.cubes = cubes;
        this.pose = pose;
    }

    public PartDefinition addOrReplaceChild(String name, CubeListBuilder cubes, PartPose pose) {
        PartDefinition child = new PartDefinition(cubes, pose);
        children.put(name, child);
        return child;
    }

    public PartDefinition getChild(String name) {
        return children.get(name);
    }

    ModelPart bake(int width, int height) {
        Map<String, ModelPart> baked = new LinkedHashMap<>();
        children.forEach((name, child) -> baked.put(name, child.bake(width, height)));
        return new ModelPart(cubes, pose, baked, width, height);
    }
}
