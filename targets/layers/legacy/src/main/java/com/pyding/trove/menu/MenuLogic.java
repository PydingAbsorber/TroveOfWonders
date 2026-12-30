package com.pyding.trove.menu;

import com.pyding.trove.block.BulkItemHandler;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.shim.Lists;
import com.pyding.trove.shim.Tagged;

public final class MenuLogic {
    public static ItemStack pickup(BulkItemHandler handler, int slot, int button, ItemStack carried) {
        ItemStack stack = handler.getStackInSlot(slot);
        int max = stack.getMaxStackSize();
        if (carried.isEmpty()) return handler.extractItem(slot, Math.min(max, button == 0 ? stack.getCount() : (stack.getCount() + 1) / 2), false);
        if (stack.isEmpty() || Tagged.same(stack, carried)) {
            int offered = button == 0 ? carried.getCount() : 1;
            ItemStack rest = handler.insertItem(slot, Lists.copy(carried, offered), false);
            int left = carried.getCount() - offered + rest.getCount();
            return left <= 0 ? ItemStack.EMPTY : Lists.copy(carried, left);
        }
        if (stack.getCount() <= max && carried.getCount() <= handler.stackLimit(carried)) {
            ItemStack before = stack.copy();
            handler.setStackInSlot(slot, carried.copy());
            return before;
        }
        return carried;
    }

    public static ItemStack store(BulkItemHandler handler, ItemStack stack) {
        ItemStack rest = stack.copy();
        for (int pass = 0; pass < 2 && !rest.isEmpty(); pass++) {
            for (int i = 0; i < BulkItemHandler.SIZE && !rest.isEmpty(); i++) {
                if (handler.getStackInSlot(i).isEmpty() == (pass == 1)) rest = handler.insertItem(i, rest.copy(), false);
            }
        }
        return rest;
    }

    private MenuLogic() {}
}
