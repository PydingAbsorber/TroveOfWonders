package com.pyding.trove.old;

import net.minecraft.item.ItemStack;

import java.lang.reflect.Method;
import java.util.Locale;

public final class Baubles {
    private static Class<?> type;
    private static Method slot;

    static {
        try {
            type = Class.forName("baubles.api.IBauble");
            slot = type.getMethod("getBaubleType", ItemStack.class);
        } catch (ReflectiveOperationException | LinkageError e) {
            type = null;
        }
    }

    public static String slot(ItemStack stack) {
        if (type == null || V.isEmpty(stack) || !type.isInstance(stack.getItem())) return null;
        try {
            Object value = slot.invoke(stack.getItem(), stack);
            return value == null ? null : value.toString().toLowerCase(Locale.ROOT);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private Baubles() {}
}
