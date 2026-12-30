package com.pyding.trove.shim;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public record TagKey<T>(ResourceLocation location) {
    public static <T> TagKey<T> create(ResourceKey<?> registry, ResourceLocation id) {
        return new TagKey<>(id);
    }
}
