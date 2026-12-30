package com.pyding.trove.shim;

import com.pyding.trove.TroveOfWonders;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

public record UnitSprite(TextureAtlasSprite sprite) {
    private static String older(String name) {
        return switch (name) {
            case "deepslate_tiles" -> "polished_blackstone_bricks";
            case "polished_deepslate" -> "polished_blackstone";
            case "short_grass" -> "grass";
            case "cherry_log" -> "crimson_stem";
            case "cherry_leaves" -> "pink_wool";
            default -> null;
        };
    }

    public static UnitSprite of(Function<ResourceLocation, TextureAtlasSprite> atlas, ResourceLocation id) {
        TextureAtlasSprite sprite = atlas.apply(id);
        if (missing(sprite)) {
            String older = older(id.getPath().replace("block/", ""));
            if (older != null) sprite = atlas.apply(new ResourceLocation("block/" + older));
            if (missing(sprite)) TroveOfWonders.LOGGER.warn("Missing scene texture {}", id);
        }
        return new UnitSprite(sprite);
    }

    private static boolean missing(TextureAtlasSprite sprite) {
        return sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation());
    }

    public float getU(float at) {
        return sprite.getU(at * 16);
    }

    public float getV(float at) {
        return sprite.getV(at * 16);
    }
}
