package com.pyding.trove.shim;

import com.mojang.brigadier.StringReader;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ItemParser {
    private static final Pattern LEVEL = Pattern.compile("\"([a-z0-9_.:/-]+)\"\\s*:\\s*(\\d+)");
    private static final Pattern POTION = Pattern.compile("potion_contents=\\{.*?potion:\\s*\"([a-z0-9_.:/-]+)\"");

    public record ItemResult(ItemStack stack) {}

    public ItemParser(Object registries) {}

    public ItemResult parse(StringReader reader) throws Exception {
        String text = reader.getString();
        int components = text.indexOf('['), tag = text.indexOf('{');
        int end = components < 0 ? tag : tag < 0 ? components : Math.min(components, tag);
        ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(end < 0 ? text : text.substring(0, end))));
        if (end < 0) return new ItemResult(stack);
        String extra = text.substring(end);
        if (end == tag) {
            stack.setTag(net.minecraft.nbt.TagParser.parseTag(extra));
            return new ItemResult(stack);
        }
        Matcher potion = POTION.matcher(extra);
        if (potion.find()) {
            stack.getOrCreateTag().putString("Potion", potion.group(1));
        } else if (extra.contains("enchantments=")) {
            Matcher level = LEVEL.matcher(extra);
            boolean any = false;
            while (level.find()) {
                Enchantment enchantment = BuiltInRegistries.ENCHANTMENT.get(new ResourceLocation(renamed(level.group(1))));
                if (enchantment == null) continue;
                any = true;
                int value = Integer.parseInt(level.group(2));
                if (extra.contains("stored_enchantments=")) EnchantedBookItem.addEnchantment(stack, new EnchantmentInstance(enchantment, value));
                else stack.enchant(enchantment, value);
            }
            if (!any) throw new IllegalArgumentException("none of the enchantments exist in this version");
        } else {
            throw new IllegalArgumentException("components are not supported in this version, use {nbt} instead");
        }
        return new ItemResult(stack);
    }

    private static String renamed(String enchantment) {
        return enchantment.equals("minecraft:sweeping_edge") ? "minecraft:sweeping" : enchantment;
    }
}
