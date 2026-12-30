package com.pyding.trove.shim;

import com.mojang.serialization.MapCodec;
import com.pyding.trove.TroveConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Optional;

public final class StackData {
    public enum TradesEnabled implements LootItemCondition {
        INSTANCE;

        public static final MapCodec<TradesEnabled> CODEC = MapCodec.unit(INSTANCE);

        @Override
        public MapCodec<TradesEnabled> codec() {
            return CODEC;
        }

        @Override
        public boolean test(LootContext context) {
            return TroveConfig.KEYS_OBTAINABLE.get() && TroveConfig.KEY_TRADES.get();
        }
    }

    public static Tag save(ItemStack stack, HolderLookup.Provider registries) {
        return ItemStack.CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), stack).getOrThrow();
    }

    public static Optional<ItemStack> parse(HolderLookup.Provider registries, Tag tag) {
        return ItemStack.CODEC.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag).result();
    }

    public static Tag writeBlockPos(BlockPos pos) {
        return new IntArrayTag(new int[]{pos.getX(), pos.getY(), pos.getZ()});
    }

    public static Optional<BlockPos> readBlockPos(CompoundTag tag, String key) {
        return tag.getIntArray(key).filter(a -> a.length == 3).map(a -> new BlockPos(a[0], a[1], a[2]));
    }

    private StackData() {}
}
