package com.pyding.trove.dev;

import com.pyding.trove.block.TroveChestBlockEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;

final class SmokeSave {
    static boolean keeps(TroveChestBlockEntity be) {
        CompoundTag tag = be.saveWithFullMetadata(be.getLevel().registryAccess());
        return BlockEntity.loadStatic(be.getBlockPos(), be.getBlockState(), tag, be.getLevel().registryAccess()) instanceof TroveChestBlockEntity copy
                && copy.inventory().getStackInSlot(0).getCount() == be.inventory().getStackInSlot(0).getCount();
    }

    private SmokeSave() {}
}
