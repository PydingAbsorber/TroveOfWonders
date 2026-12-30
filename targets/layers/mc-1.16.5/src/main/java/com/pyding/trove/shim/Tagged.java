package com.pyding.trove.shim;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.Tag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public final class Tagged {
    public static boolean is(ItemStack stack, TagKey<Item> key) {
        Tag<Item> tag = ItemTags.getAllTags().getTag(key.location());
        return tag != null && tag.contains(stack.getItem());
    }

    public static boolean is(ItemStack stack, Item item) {
        return stack.getItem() == item;
    }

    public static boolean is(BlockState state, TagKey<Block> key) {
        Tag<Block> tag = BlockTags.getAllTags().getTag(key.location());
        return tag != null && tag.contains(state.getBlock());
    }

    public static List<Item> items(TagKey<Item> key) {
        Tag<Item> tag = ItemTags.getAllTags().getTag(key.location());
        return tag == null ? List.of() : tag.getValues();
    }

    public static Optional<Item> first(TagKey<Item> key) {
        return items(key).stream().min(Comparator.comparing(Registry.ITEM::getKey));
    }

    public static Stream<ResourceLocation> tags(ItemStack stack) {
        return ItemTags.getAllTags().getMatchingTags(stack.getItem()).stream();
    }

    public static boolean same(ItemStack a, ItemStack b) {
        return ItemStack.isSame(a, b) && ItemStack.tagMatches(a, b);
    }

    private Tagged() {}
}
