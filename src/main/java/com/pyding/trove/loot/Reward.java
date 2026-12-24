package com.pyding.trove.loot;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public record Reward(ItemStack stack, LootRarity rarity) {
    public static final StreamCodec<RegistryFriendlyByteBuf, Reward> STREAM_CODEC = StreamCodec.composite(
            ItemStack.STREAM_CODEC, Reward::stack, LootRarity.STREAM_CODEC, Reward::rarity, Reward::new);

    public Reward multiplied(int times) {
        return new Reward(stack.copyWithCount(stack.getCount() * times), rarity);
    }

    public List<ItemStack> split() {
        return split(stack);
    }

    public static List<ItemStack> split(ItemStack source) {
        List<ItemStack> out = new ArrayList<>();
        int left = source.getCount();
        while (left > 0) {
            int part = Math.min(left, source.getMaxStackSize());
            out.add(source.copyWithCount(part));
            left -= part;
        }
        return out;
    }
}
