package com.pyding.trove.shim;

import net.minecraft.core.Registry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;

public final class BuiltInRegistries {
    public static final Registry<Item> ITEM = Registry.ITEM;
    public static final Registry<EntityType<?>> ENTITY_TYPE = Registry.ENTITY_TYPE;
    public static final Registry<Attribute> ATTRIBUTE = Registry.ATTRIBUTE;
    public static final Registry<Enchantment> ENCHANTMENT = Registry.ENCHANTMENT;

    private BuiltInRegistries() {}
}
