package com.pyding.trove.loot;

import com.pyding.trove.mc.Attributes;
import com.pyding.trove.mc.EquipmentSlot;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.old.Baubles;
import com.pyding.trove.old.V;
import net.minecraft.item.Item;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;

public enum GearKind {
    MELEE, RANGED, SHIELD, ARMOR, ACCESSORY;

    private static final double WEAPON_DAMAGE = 3;

    public static GearKind of(ItemStack stack) {
        Item item = stack.getItem();
        if (item == null || item instanceof ItemBlock) return null;
        if (V.isShield(item)) return SHIELD;
        if (armorSlot(stack) != null) return ARMOR;
        if (item instanceof ItemSword || item instanceof ItemAxe) return MELEE;
        if (item instanceof ItemBow) return RANGED;
        if (accessorySlot(stack) != null || V.id(item).equals("minecraft:totem_of_undying")) return ACCESSORY;
        return !(item instanceof ItemTool) && !(item instanceof ItemHoe) && GearLoot.bonus(stack, Attributes.ATTACK_DAMAGE, EquipmentSlot.MAINHAND) >= WEAPON_DAMAGE ? MELEE : null;
    }

    public static EquipmentSlot armorSlot(ItemStack stack) {
        return stack.isEmpty() ? null : V.armorSlot(stack.raw());
    }

    public static String accessorySlot(ItemStack stack) {
        return Baubles.slot(stack.raw());
    }
}
