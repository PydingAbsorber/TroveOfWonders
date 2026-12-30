package com.pyding.trove.shim;

import net.minecraft.util.ResourceLocation;

public record TagKey<T>(ResourceLocation location) {
    public static <T> TagKey<T> create(Object registry, ResourceLocation id) {
        return new TagKey<>(id);
    }
}
