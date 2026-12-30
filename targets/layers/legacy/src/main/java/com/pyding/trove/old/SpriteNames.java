package com.pyding.trove.old;

import com.pyding.trove.mc.TextureAtlasSprite;
import net.minecraft.util.ResourceLocation;

import java.util.Map;

public final class SpriteNames {
    private static final Map<String, String> NAMES = Flat.read("sprites");

    public static TextureAtlasSprite sprite(ResourceLocation id) {
        String full = id.toString(), name = full.substring(full.lastIndexOf('/') + 1);
        String old = NAMES.getOrDefault(name, name);
        return full.startsWith("minecraft:") && !old.startsWith("tycoon/") ? VC.sprite("minecraft", old) : old.startsWith("tycoon/") ? VC.sprite("trove_of_wonders", old) : VC.sprite("trove_of_wonders", full.substring(full.indexOf("tycoon/")));
    }

    private SpriteNames() {}
}
