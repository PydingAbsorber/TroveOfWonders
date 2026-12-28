package com.pyding.trove.block;

import com.pyding.trove.ChestType;
import com.pyding.trove.TroveConfig;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

public class BulkItemHandler extends ItemStackHandler {
    public static final int SIZE = 54;
    public static int syncedMultiplier;

    private final ChestType type;
    private final boolean clientSide;

    public BulkItemHandler(ChestType type, boolean clientSide) {
        super(SIZE);
        this.type = type;
        this.clientSide = clientSide;
    }

    public int multiplier() {
        return clientSide ? currentMultiplier() : TroveConfig.BULK_MULTIPLIER.get();
    }

    public static int currentMultiplier() {
        return syncedMultiplier > 0 ? syncedMultiplier : TroveConfig.BULK_MULTIPLIER.get();
    }

    public int stackLimit(ItemStack stack) {
        return stack.getMaxStackSize() * (stack.is(type.bulkTag) ? multiplier() : 1);
    }

    public boolean isBulk(ItemStack stack) {
        return stackLimit(stack) > stack.getMaxStackSize();
    }

    public int comparatorSignal() {
        float filled = 0;
        for (ItemStack stack : stacks) if (!stack.isEmpty()) filled += Math.min(1, stack.getCount() / (float) stackLimit(stack));
        return filled == 0 ? 0 : 1 + Mth.floor(filled / stacks.size() * 14);
    }

    @Override
    public int getSlotLimit(int slot) {
        return Item.ABSOLUTE_MAX_STACK_SIZE * multiplier();
    }

    @Override
    protected int getStackLimit(int slot, ItemStack stack) {
        return stackLimit(stack);
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        ListTag list = new ListTag();
        for (int i = 0; i < getSlots(); i++) {
            ItemStack stack = stacks.get(i);
            if (stack.isEmpty()) continue;
            CompoundTag tag = new CompoundTag();
            tag.putInt("Slot", i);
            tag.putInt("Amount", stack.getCount());
            tag.put("Item", stack.copyWithCount(1).save(provider));
            list.add(tag);
        }
        CompoundTag nbt = new CompoundTag();
        nbt.put("Items", list);
        return nbt;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt) {
        setSize(SIZE);
        ListTag list = nbt.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag tag = list.getCompound(i);
            int slot = tag.getInt("Slot");
            if (slot < 0 || slot >= SIZE) continue;
            ItemStack.parse(provider, tag.getCompound("Item")).ifPresent(stack -> stacks.set(slot, stack.copyWithCount(Math.max(1, tag.getInt("Amount")))));
        }
        onLoad();
    }
}
