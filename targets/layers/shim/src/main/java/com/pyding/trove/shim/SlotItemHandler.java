package com.pyding.trove.shim;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class SlotItemHandler extends Slot {
    private final ItemStackHandler items;
    private final int index;

    public SlotItemHandler(ItemStackHandler items, int index, int x, int y) {
        super(new SimpleContainer(0), index, x, y);
        this.items = items;
        this.index = index;
    }

    @Override
    public ItemStack getItem() {
        return items.getStackInSlot(index);
    }

    @Override
    public void set(ItemStack stack) {
        items.setStackInSlot(index, stack);
        setChanged();
    }

    @Override
    public void setChanged() {
        items.onContentsChanged(index);
    }

    @Override
    public int getMaxStackSize() {
        return items.getSlotLimit(index);
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return items.getStackLimit(index, stack);
    }

    @Override
    public ItemStack remove(int amount) {
        return items.extractItem(index, amount, false);
    }

    @Override
    public boolean mayPickup(Player player) {
        return !getItem().isEmpty();
    }
}
