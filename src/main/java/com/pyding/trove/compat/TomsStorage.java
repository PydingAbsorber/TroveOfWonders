package com.pyding.trove.compat;

import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.block.BulkItemHandler;
import com.tom.storagemod.inventory.IInventoryAccess;
import com.tom.storagemod.inventory.PlatformFilteredInventoryAccess;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.ArrayList;
import java.util.List;

public final class TomsStorage {
    private static boolean broken;

    public static ItemStack storeBulk(List<?> connected, ItemStack stack) {
        if (broken || stack.isEmpty()) return stack;
        List<IItemHandler> chests;
        try {
            chests = bulkChests(connected, stack);
        } catch (LinkageError e) {
            broken = true;
            TroveOfWonders.LOGGER.error("This version of Tom's Simple Storage is not supported, bulk items get no priority", e);
            return stack;
        }
        for (IItemHandler chest : chests) stack = insert(chest, stack, false);
        for (IItemHandler chest : chests) stack = insert(chest, stack, true);
        return stack;
    }

    private static List<IItemHandler> bulkChests(List<?> connected, ItemStack stack) {
        List<IItemHandler> chests = new ArrayList<>();
        for (Object element : connected) {
            IInventoryAccess inventory = (IInventoryAccess) element;
            while (inventory instanceof PlatformFilteredInventoryAccess filtered) inventory = filtered.getActualInventory();
            if (inventory.getPlatformHandler() instanceof BulkItemHandler bulk && bulk.isBulk(stack)
                    && ((IInventoryAccess) element).getPlatformHandler() instanceof IItemHandler handler) chests.add(handler);
        }
        return chests;
    }

    private static ItemStack insert(IItemHandler chest, ItemStack stack, boolean intoEmpty) {
        for (int slot = 0; slot < chest.getSlots() && !stack.isEmpty(); slot++) {
            ItemStack stored = chest.getStackInSlot(slot);
            if (intoEmpty ? stored.isEmpty() : ItemStack.isSameItemSameComponents(stored, stack)) stack = chest.insertItem(slot, stack, false);
        }
        return stack;
    }

    private TomsStorage() {}
}
