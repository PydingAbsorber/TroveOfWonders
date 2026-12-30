package com.pyding.trove.menu;

import com.pyding.trove.ChestType;
import com.pyding.trove.Platform;
import com.pyding.trove.block.BulkItemHandler;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.network.StackCountsPayload;
import com.pyding.trove.shim.Lists;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.ClickType;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IContainerListener;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;

public class TroveChestMenu extends Container {
    private static final int BIG = 100;
    private static final net.minecraft.item.ItemStack NONE = net.minecraft.item.ItemStack.EMPTY;
    public final ChestType type;
    public final BulkItemHandler handler;
    public boolean shrunk;
    private final TroveChestBlockEntity chest;
    private final EntityPlayerMP owner;
    private boolean clicked;

    public TroveChestMenu(InventoryPlayer inventory, TroveChestBlockEntity chest, boolean server) {
        this.type = chest.chestType();
        this.chest = chest;
        this.owner = server && inventory.player instanceof EntityPlayerMP player ? player : null;
        this.handler = server ? chest.inventory() : new BulkItemHandler(type, true);
        IInventory dummy = new InventoryBasic("", false, BulkItemHandler.SIZE);
        for (int i = 0; i < BulkItemHandler.SIZE; i++) addSlotToContainer(new BulkSlot(dummy, i, 8 + i % 9 * 18, 18 + i / 9 * 18));
        for (int i = 0; i < 27; i++) addSlotToContainer(new Slot(inventory, 9 + i, 8 + i % 9 * 18, 140 + i / 9 * 18));
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(inventory, i, 8 + i * 18, 198));
    }

    private void send(int slot) {
        Platform.send(owner, new StackCountsPayload(windowId, slot, handler.getStackInSlot(slot)));
    }

    @Override
    public void addListener(IContainerListener listener) {
        super.addListener(listener);
        if (listener == owner) for (int i = 0; i < BulkItemHandler.SIZE; i++) if (handler.getStackInSlot(i).getCount() > 64) send(i);
    }

    @Override
    public void detectAndSendChanges() {
        for (int i = 0; i < inventorySlots.size(); i++) {
            net.minecraft.item.ItemStack stack = inventorySlots.get(i).getStack();
            boolean changed = !net.minecraft.item.ItemStack.areItemStacksEqual(inventoryItemStacks.get(i), stack), bulk = i < BulkItemHandler.SIZE;
            if (changed) inventoryItemStacks.set(i, stack.copy());
            if (bulk && owner != null && (changed || clicked)) send(i);
            else if (!bulk && changed) for (IContainerListener listener : listeners) listener.sendSlotContents(this, i, stack.copy());
        }
        clicked = false;
    }

    @Override
    public boolean canDragIntoSlot(Slot slot) {
        return slot.slotNumber >= BulkItemHandler.SIZE || slot.getStack().getCount() < slot.getStack().getMaxStackSize();
    }

    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return !chest.isInvalid() && player.getDistanceSq(chest.at().getX() + 0.5, chest.at().getY() + 0.5, chest.at().getZ() + 0.5) <= 64;
    }

    @Override
    public void onContainerClosed(EntityPlayer player) {
        super.onContainerClosed(player);
        if (owner != null) chest.removeViewer();
    }

    @Override
    public net.minecraft.item.ItemStack transferStackInSlot(EntityPlayer player, int index) {
        Slot slot = inventorySlots.get(index);
        if (!slot.getHasStack()) return NONE;
        ItemStack stack = ItemStack.of(slot.getStack());
        if (index < BulkItemHandler.SIZE) {
            int before = Math.min(stack.getCount(), stack.getMaxStackSize());
            net.minecraft.item.ItemStack part = Lists.copy(stack, before).raw();
            mergeItemStack(part, BulkItemHandler.SIZE, inventorySlots.size(), true);
            int moved = before - part.getCount();
            if (moved == 0) return NONE;
            handler.setStackInSlot(index, moved == stack.getCount() ? ItemStack.EMPTY : Lists.copy(stack, stack.getCount() - moved));
            return Lists.copy(stack, moved).raw();
        }
        ItemStack rest = MenuLogic.store(handler, stack);
        if (rest.getCount() == stack.getCount()) return NONE;
        net.minecraft.item.ItemStack result = stack.copy().raw();
        slot.putStack(rest.raw());
        return result;
    }

    @Override
    public net.minecraft.item.ItemStack slotClick(int slotId, int button, ClickType click, EntityPlayer player) {
        clicked = true;
        if (slotId < 0 || slotId >= BulkItemHandler.SIZE) return super.slotClick(slotId, button, click, player);
        ItemStack stack = handler.getStackInSlot(slotId);
        if (click == ClickType.SWAP && stack.getCount() > stack.getMaxStackSize()) return NONE;
        if (click == ClickType.PICKUP && button < 2) {
            player.inventory.setItemStack(MenuLogic.pickup(handler, slotId, button, ItemStack.of(player.inventory.getItemStack())).raw());
            return NONE;
        }
        super.slotClick(slotId, button, click, player);
        return NONE;
    }

    private final class BulkSlot extends Slot {
        private final int index;

        BulkSlot(IInventory dummy, int index, int x, int y) {
            super(dummy, index, x, y);
            this.index = index;
        }

        @Override
        public net.minecraft.item.ItemStack getStack() {
            ItemStack stack = handler.getStackInSlot(index);
            return shrunk && stack.getCount() >= BIG ? Lists.copy(stack, 1).raw() : stack.raw();
        }

        @Override
        public void putStack(net.minecraft.item.ItemStack stack) {
            handler.setStackInSlot(index, ItemStack.of(stack));
        }

        @Override
        public void onSlotChanged() {}

        @Override
        public int getSlotStackLimit() {
            return handler.getSlotLimit(index);
        }

        @Override
        public int getItemStackLimit(net.minecraft.item.ItemStack stack) {
            return handler.stackLimit(ItemStack.of(stack));
        }

        @Override
        public net.minecraft.item.ItemStack decrStackSize(int amount) {
            return handler.extractItem(index, amount, false).raw();
        }
    }
}
