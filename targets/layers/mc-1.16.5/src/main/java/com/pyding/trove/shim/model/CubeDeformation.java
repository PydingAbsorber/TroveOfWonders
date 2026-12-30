package com.pyding.trove.shim.model;

public record CubeDeformation(float x, float y, float z) {
    public static final CubeDeformation NONE = new CubeDeformation(0);

    public CubeDeformation(float grow) {
        this(grow, grow, grow);
    }
}
