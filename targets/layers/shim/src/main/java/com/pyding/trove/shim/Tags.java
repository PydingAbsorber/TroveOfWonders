package com.pyding.trove.shim;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class Tags {
    public static final class Items {
        public static final TagKey<Item> TOOLS_SHIELD = tag("tools/shield"), TOOLS_BOW = tag("tools/bow"), TOOLS_CROSSBOW = tag("tools/crossbow"),
                MELEE_WEAPON_TOOLS = tag("tools/melee_weapon"), HIDDEN_FROM_RECIPE_VIEWERS = tag("hidden_from_recipe_viewers");

        private static TagKey<Item> tag(String path) {
            return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path));
        }
    }

    public static final class Blocks {
        public static final TagKey<Block> GLASS_BLOCKS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "glass_blocks"));
    }
}
