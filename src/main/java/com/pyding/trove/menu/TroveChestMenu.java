package com.pyding.trove.menu;

import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.block.BulkItemHandler;
import com.pyding.trove.block.TroveChestBlockEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;
import org.jetbrains.annotations.Nullable;

public class TroveChestMenu extends AbstractContainerMenu {
    public final ChestType type;
    private final BulkItemHandler handler;
    @Nullable
    private final TroveChestBlockEntity chest;

    public TroveChestMenu(int id, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(id, inventory, ChestType.STREAM_CODEC.decode(buf), null);
    }

    public TroveChestMenu(int id, Inventory inventory, TroveChestBlockEntity chest) {
        this(id, inventory, chest.chestType(), chest);
        chest.addViewer();
    }

    private TroveChestMenu(int id, Inventory inventory, ChestType type, @Nullable TroveChestBlockEntity chest) {
        super(ModRegistry.CHEST_MENU.get(), id);
        this.type = type;
        this.chest = chest;
        this.handler = chest == null ? new BulkItemHandler(type, true) : chest.inventory();
        for (int i = 0; i < BulkItemHandler.SIZE; i++) addSlot(new BulkSlot(handler, i, 8 + i % 9 * 18, 18 + i / 9 * 18));
        for (int i = 0; i < 27; i++) addSlot(new Slot(inventory, 9 + i, 8 + i % 9 * 18, 140 + i / 9 * 18));
        for (int i = 0; i < 9; i++) addSlot(new Slot(inventory, i, 8 + i * 18, 198));
    }

    @Override
    public boolean stillValid(Player player) {
        return chest == null || !chest.isRemoved() && player.distanceToSqr(chest.getBlockPos().getCenter()) <= 64;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (chest != null) chest.removeViewer();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        if (index < BulkItemHandler.SIZE) {
            ItemStack part = stack.copyWithCount(Math.min(stack.getCount(), stack.getMaxStackSize()));
            int before = part.getCount();
            moveItemStackTo(part, BulkItemHandler.SIZE, slots.size(), true);
            int moved = before - part.getCount();
            if (moved == 0) return ItemStack.EMPTY;
            ItemStack result = stack.copyWithCount(moved);
            slot.set(stack.copyWithCount(stack.getCount() - moved));
            return result;
        }
        ItemStack original = stack.copy();
        ItemStack rest = stack.copy();
        for (int pass = 0; pass < 2 && !rest.isEmpty(); pass++) {
            for (int i = 0; i < BulkItemHandler.SIZE && !rest.isEmpty(); i++) {
                if (handler.getStackInSlot(i).isEmpty() == (pass == 1)) rest = handler.insertItem(i, rest.copy(), false);
            }
        }
        if (rest.getCount() == original.getCount()) return ItemStack.EMPTY;
        slot.setByPlayer(rest);
        return original;
    }

    @Override
    public void clicked(int slotId, int button, ClickType click, Player player) {
        if (slotId >= 0 && slotId < BulkItemHandler.SIZE) {
            ItemStack stack = slots.get(slotId).getItem();
            if (stack.getCount() > stack.getMaxStackSize()) {
                if (click == ClickType.SWAP) return;
                if (click == ClickType.PICKUP && !getCarried().isEmpty() && !ItemStack.isSameItemSameComponents(getCarried(), stack)) return;
            }
        }
        super.clicked(slotId, button, click, player);
    }

    private static class BulkSlot extends SlotItemHandler {
        private final BulkItemHandler handler;

        BulkSlot(BulkItemHandler handler, int index, int x, int y) {
            super(handler, index, x, y);
            this.handler = handler;
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return handler.stackLimit(stack);
        }
    }
}
