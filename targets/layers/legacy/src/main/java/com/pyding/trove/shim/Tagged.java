package com.pyding.trove.shim;

import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.old.OldTags;
import com.pyding.trove.old.V;
import net.minecraft.item.Item;

import java.util.List;
import java.util.Optional;

public final class Tagged {
    public static boolean is(ItemStack stack, TagKey<Item> key) {
        return OldTags.of(key.location()).contains(stack);
    }

    public static boolean is(ItemStack stack, Item item) {
        return stack.getItem() == item;
    }

    public static List<ItemStack> items(TagKey<Item> key) {
        return OldTags.of(key.location()).items();
    }

    public static Optional<ItemStack> first(TagKey<Item> key) {
        return items(key).stream().findFirst();
    }

    public static boolean same(ItemStack a, ItemStack b) {
        return V.same(a.raw(), b.raw());
    }

    private Tagged() {}
}
