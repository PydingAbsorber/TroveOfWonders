package com.pyding.trove.shim.model;

import java.util.ArrayList;
import java.util.List;

public final class CubeListBuilder {
    record Cube(int u, int v, float x, float y, float z, float w, float h, float d, CubeDeformation grow, boolean mirror) {}

    final List<Cube> cubes = new ArrayList<>();
    private int u;
    private int v;
    private boolean mirror;

    public static CubeListBuilder create() {
        return new CubeListBuilder();
    }

    public CubeListBuilder texOffs(int u, int v) {
        this.u = u;
        this.v = v;
        return this;
    }

    public CubeListBuilder mirror() {
        return mirror(true);
    }

    public CubeListBuilder mirror(boolean mirror) {
        this.mirror = mirror;
        return this;
    }

    public CubeListBuilder addBox(float x, float y, float z, float w, float h, float d) {
        return addBox(x, y, z, w, h, d, CubeDeformation.NONE);
    }

    public CubeListBuilder addBox(float x, float y, float z, float w, float h, float d, CubeDeformation grow) {
        cubes.add(new Cube(u, v, x, y, z, w, h, d, grow, mirror));
        return this;
    }
}
