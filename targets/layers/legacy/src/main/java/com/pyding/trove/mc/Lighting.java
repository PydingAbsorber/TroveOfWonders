package com.pyding.trove.mc;

import com.pyding.trove.shim.RenderSystem;

public final class Lighting {
    public static void setupFor3DItems() {
        RenderSystem.guiLights();
    }

    private Lighting() {}
}
