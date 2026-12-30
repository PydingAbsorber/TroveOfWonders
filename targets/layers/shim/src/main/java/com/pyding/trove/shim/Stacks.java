package com.pyding.trove.shim;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

public final class Stacks {
    public static ItemAttributeModifiers attributes(ItemStack stack) {
        ItemAttributeModifiers own = stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        return own.modifiers().isEmpty() ? stack.getItem().getDefaultAttributeModifiers() : own;
    }

    private Stacks() {}
}
