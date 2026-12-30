package com.pyding.trove.mc;

public record TextureAtlasSprite(float u0, float v0, float u1, float v1) {
    public float getU(float at) {
        return u0 + (u1 - u0) * at;
    }

    public float getV(float at) {
        return v0 + (v1 - v0) * at;
    }
}
