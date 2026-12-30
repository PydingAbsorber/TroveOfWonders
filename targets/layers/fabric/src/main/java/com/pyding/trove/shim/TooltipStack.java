package com.pyding.trove.shim;

import com.pyding.trove.item.TroveChestItem;
import com.pyding.trove.item.TroveKeyItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class TooltipStack {
    private static ItemStack stack = ItemStack.EMPTY;
    private static Component title;

    public static void remember(ItemStack shown, List<Component> lines) {
        boolean ours = shown.getItem() instanceof TroveChestItem || shown.getItem() instanceof TroveKeyItem;
        stack = ours && !lines.isEmpty() ? shown : ItemStack.EMPTY;
        title = stack.isEmpty() ? null : lines.get(0);
    }

    public static ItemStack find(List<Component> lines) {
        return !stack.isEmpty() && !lines.isEmpty() && lines.get(0) == title ? stack : ItemStack.EMPTY;
    }

    private TooltipStack() {}
}
