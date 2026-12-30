package com.pyding.trove.mc;

import net.minecraft.util.ResourceLocation;

public record RenderType(ResourceLocation texture, boolean translucent) {
    public static RenderType entityTranslucent(ResourceLocation texture) {
        return new RenderType(texture, true);
    }

    public static RenderType entityCutoutNoCull(ResourceLocation texture) {
        return new RenderType(texture, false);
    }
}
