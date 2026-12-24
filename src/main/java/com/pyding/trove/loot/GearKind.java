package com.pyding.trove.loot;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

public enum GearKind {
    MELEE, RANGED, SHIELD, ARMOR, ACCESSORY;

    private static final Set<String> ACCESSORY_TAGS = Set.of("curios", "accessories");
    private static final double WEAPON_DAMAGE = 3;

    @Nullable
    public static GearKind of(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof ShieldItem || stack.is(Tags.Items.TOOLS_SHIELD)) return SHIELD;
        if (item instanceof BlockItem) return null;
        if (Equipable.get(stack) != null) return armorSlot(stack) == null ? null : ARMOR;
        if (item instanceof SwordItem || item instanceof TridentItem || item instanceof MaceItem || stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES)) return MELEE;
        if (item instanceof ProjectileWeaponItem || stack.is(Tags.Items.TOOLS_BOW) || stack.is(Tags.Items.TOOLS_CROSSBOW)) return RANGED;
        if (stack.is(Tags.Items.MELEE_WEAPON_TOOLS)) return MELEE;
        if (accessorySlot(stack) != null || item == Items.TOTEM_OF_UNDYING) return ACCESSORY;
        return !(item instanceof DiggerItem) && GearLoot.bonus(stack, Attributes.ATTACK_DAMAGE, EquipmentSlot.MAINHAND) >= WEAPON_DAMAGE ? MELEE : null;
    }

    @Nullable
    public static EquipmentSlot armorSlot(ItemStack stack) {
        Equipable equipable = Equipable.get(stack);
        return equipable != null && equipable.getEquipmentSlot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR ? equipable.getEquipmentSlot() : null;
    }

    @Nullable
    public static String accessorySlot(ItemStack stack) {
        return stack.getTags().map(tag -> tag.location()).filter(id -> ACCESSORY_TAGS.contains(id.getNamespace())).map(id -> id.getPath())
                .min((a, b) -> Boolean.compare(a.equals("curio"), b.equals("curio"))).orElse(null);
    }
}
