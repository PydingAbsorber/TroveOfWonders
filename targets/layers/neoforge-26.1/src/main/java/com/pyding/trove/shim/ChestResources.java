package com.pyding.trove.shim;

import com.pyding.trove.block.BulkItemHandler;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.List;

public final class ChestResources extends SnapshotJournal<List<ItemStack>> implements ResourceHandler<ItemResource> {
    private final BulkItemHandler chest;

    public ChestResources(BulkItemHandler chest) {
        this.chest = chest;
    }

    @Override
    protected List<ItemStack> createSnapshot() {
        return List.copyOf(chest.raw());
    }

    @Override
    protected void revertToSnapshot(List<ItemStack> snapshot) {
        for (int i = 0; i < snapshot.size(); i++) chest.raw().set(i, snapshot.get(i));
    }

    @Override
    protected void onRootCommit(List<ItemStack> before) {
        for (int i = 0; i < before.size(); i++) if (before.get(i) != chest.raw().get(i)) chest.changed(i);
    }

    @Override
    public int size() {
        return chest.getSlots();
    }

    @Override
    public ItemResource getResource(int index) {
        return ItemResource.of(chest.getStackInSlot(index));
    }

    @Override
    public long getAmountAsLong(int index) {
        return chest.getStackInSlot(index).getCount();
    }

    @Override
    public long getCapacityAsLong(int index, ItemResource resource) {
        return resource.isEmpty() ? chest.getSlotLimit(index) : chest.stackLimit(resource.toStack());
    }

    @Override
    public boolean isValid(int index, ItemResource resource) {
        return chest.isItemValid(index, resource.toStack());
    }

    @Override
    public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
        ItemStack there = chest.getStackInSlot(index);
        if (resource.isEmpty() || amount <= 0 || !isValid(index, resource) || !there.isEmpty() && !resource.matches(there)) return 0;
        int moved = Math.min(amount, chest.stackLimit(resource.toStack()) - there.getCount());
        if (moved <= 0) return 0;
        updateSnapshots(transaction);
        chest.raw().set(index, resource.toStack(there.getCount() + moved));
        return moved;
    }

    @Override
    public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
        ItemStack there = chest.getStackInSlot(index);
        int moved = Math.min(amount, there.getCount());
        if (moved <= 0 || resource.isEmpty() || !resource.matches(there)) return 0;
        updateSnapshots(transaction);
        chest.raw().set(index, there.getCount() == moved ? ItemStack.EMPTY : resource.toStack(there.getCount() - moved));
        return moved;
    }
}
