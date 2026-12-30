package com.pyding.trove.old;

import com.pyding.trove.block.BulkItemHandler;
import com.pyding.trove.mc.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;

public record ItemView(BulkItemHandler items) implements IItemHandlerModifiable {
    @Override
    public void setStackInSlot(int slot, net.minecraft.item.ItemStack stack) {
        items.setStackInSlot(slot, ItemStack.of(stack));
    }

    @Override
    public int getSlots() {
        return items.getSlots();
    }

    @Override
    public net.minecraft.item.ItemStack getStackInSlot(int slot) {
        return items.getStackInSlot(slot).raw();
    }

    @Override
    public net.minecraft.item.ItemStack insertItem(int slot, net.minecraft.item.ItemStack stack, boolean simulate) {
        return items.insertItem(slot, ItemStack.of(stack), simulate).raw();
    }

    @Override
    public net.minecraft.item.ItemStack extractItem(int slot, int amount, boolean simulate) {
        return items.extractItem(slot, amount, simulate).raw();
    }

    @Override
    public int getSlotLimit(int slot) {
        return items.getSlotLimit(slot);
    }
}
