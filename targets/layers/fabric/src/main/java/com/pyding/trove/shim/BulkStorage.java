package com.pyding.trove.shim;

import com.pyding.trove.block.BulkItemHandler;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.base.CombinedStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.base.SingleSlotStorage;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.fabricmc.fabric.api.transfer.v1.transaction.base.SnapshotParticipant;
import net.minecraft.world.item.ItemStack;

import java.util.stream.IntStream;

public final class BulkStorage extends CombinedStorage<ItemVariant, BulkStorage.SlotStorage> {
    public BulkStorage(BulkItemHandler items) {
        super(IntStream.range(0, items.getSlots()).mapToObj(slot -> new SlotStorage(items, slot)).toList());
    }

    static final class SlotStorage extends SnapshotParticipant<ItemStack> implements SingleSlotStorage<ItemVariant> {
        private final BulkItemHandler items;
        private final int slot;

        SlotStorage(BulkItemHandler items, int slot) {
            this.items = items;
            this.slot = slot;
        }

        private ItemStack stack() {
            return items.getStackInSlot(slot);
        }

        @Override
        public long insert(ItemVariant variant, long amount, TransactionContext transaction) {
            ItemStack present = stack();
            if (variant.isBlank() || amount <= 0 || !present.isEmpty() && !variant.matches(present)) return 0;
            int moved = (int) Math.min(amount, items.stackLimit(variant.toStack()) - present.getCount());
            if (moved <= 0) return 0;
            updateSnapshots(transaction);
            items.setSilently(slot, variant.toStack(present.getCount() + moved));
            return moved;
        }

        @Override
        public long extract(ItemVariant variant, long amount, TransactionContext transaction) {
            ItemStack present = stack();
            if (amount <= 0 || present.isEmpty() || !variant.matches(present)) return 0;
            int moved = (int) Math.min(amount, present.getCount());
            updateSnapshots(transaction);
            items.setSilently(slot, moved == present.getCount() ? ItemStack.EMPTY : variant.toStack(present.getCount() - moved));
            return moved;
        }

        @Override
        public boolean isResourceBlank() {
            return stack().isEmpty();
        }

        @Override
        public ItemVariant getResource() {
            return ItemVariant.of(stack());
        }

        @Override
        public long getAmount() {
            return stack().getCount();
        }

        @Override
        public long getCapacity() {
            return stack().isEmpty() ? 64 : items.stackLimit(stack());
        }

        @Override
        protected ItemStack createSnapshot() {
            return stack().copy();
        }

        @Override
        protected void readSnapshot(ItemStack snapshot) {
            items.setSilently(slot, snapshot);
        }

        @Override
        protected void onFinalCommit() {
            items.setStackInSlot(slot, stack());
        }
    }
}
