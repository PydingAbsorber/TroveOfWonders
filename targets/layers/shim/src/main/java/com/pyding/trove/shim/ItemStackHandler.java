package com.pyding.trove.shim;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public abstract class ItemStackHandler implements IItemHandler, INBTSerializable<CompoundTag> {
    protected NonNullList<ItemStack> stacks;

    protected ItemStackHandler(int size) {
        setSize(size);
    }

    public void setSize(int size) {
        stacks = NonNullList.withSize(size, ItemStack.EMPTY);
    }

    @Override
    public int getSlots() {
        return stacks.size();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return stacks.get(slot);
    }

    public void setStackInSlot(int slot, ItemStack stack) {
        stacks.set(slot, stack);
        onContentsChanged(slot);
    }

    public void setSilently(int slot, ItemStack stack) {
        stacks.set(slot, stack);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack existing = stacks.get(slot);
        if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(stack, existing)) return stack;
        int moved = Math.min(stack.getCount(), getStackLimit(slot, stack) - existing.getCount());
        if (moved <= 0) return stack;
        if (!simulate) {
            stacks.set(slot, stack.copyWithCount(existing.getCount() + moved));
            onContentsChanged(slot);
        }
        return moved == stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - moved);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        ItemStack existing = stacks.get(slot);
        int moved = Math.min(amount, Math.min(existing.getCount(), existing.getMaxStackSize()));
        if (moved <= 0) return ItemStack.EMPTY;
        ItemStack taken = existing.copyWithCount(moved);
        if (!simulate) {
            stacks.set(slot, moved == existing.getCount() ? ItemStack.EMPTY : existing.copyWithCount(existing.getCount() - moved));
            onContentsChanged(slot);
        }
        return taken;
    }

    public int getSlotLimit(int slot) {
        return 64;
    }

    protected int getStackLimit(int slot, ItemStack stack) {
        return Math.min(getSlotLimit(slot), stack.getMaxStackSize());
    }

    protected void onLoad() {}

    protected void onContentsChanged(int slot) {}

    public abstract CompoundTag serializeNBT(HolderLookup.Provider provider);

    public abstract void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt);
}
