package com.pyding.trove.shim;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class Tags {
    public static final class Items {
        public static final TagKey<Item> TOOLS_SHIELD = tag("tools/shields"), TOOLS_BOW = tag("tools/bows"), TOOLS_CROSSBOW = tag("tools/crossbows"),
                MELEE_WEAPON_TOOLS = tag("tools/melee_weapons"), HIDDEN_FROM_RECIPE_VIEWERS = tag("hidden_from_recipe_viewers");

        private static TagKey<Item> tag(String path) {
            return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", path));
        }
    }

    public static final class Blocks {
        public static final TagKey<Block> GLASS_BLOCKS = TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("forge", "glass"));
    }
}
