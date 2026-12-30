package com.pyding.trove.mc;

public final class OverlayTexture {
    public static final int NO_OVERLAY = 0;

    public static int v(boolean hurt) {
        return hurt ? 1 : 0;
    }

    public static int pack(int u, int v) {
        return v;
    }

    private OverlayTexture() {}
}
