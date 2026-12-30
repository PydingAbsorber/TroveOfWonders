package com.pyding.trove.shim;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public record Equipable(EquipmentSlot getEquipmentSlot) {
    @Nullable
    public static Equipable get(ItemStack stack) {
        EquipmentSlot slot = LivingEntity.getEquipmentSlotForItem(stack);
        return slot.getType() == EquipmentSlot.Type.ARMOR ? new Equipable(slot) : null;
    }
}
