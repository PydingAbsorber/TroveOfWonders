package com.pyding.trove.loot;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.pyding.trove.TroveOfWonders;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record GearEnchanting(Map<LootRarity, Integer> levels, Set<LootRarity> aboveMax) {
    private static final List<Enchantment> FAVOURITES = List.of(Enchantments.SHARPNESS, Enchantments.ALL_DAMAGE_PROTECTION, Enchantments.POWER_ARROWS,
            Enchantments.IMPALING, Enchantments.PIERCING, Enchantments.QUICK_CHARGE);

    static GearEnchanting parse(JsonObject json, Object registries) {
        Map<LootRarity, Integer> levels = new EnumMap<>(LootRarity.class);
        for (LootRarity rarity : LootRarity.values()) levels.put(rarity, GsonHelper.getAsInt(json, rarity.key, 0));
        Set<LootRarity> aboveMax = EnumSet.noneOf(LootRarity.class);
        for (JsonElement key : GsonHelper.getAsJsonArray(json, "above_max", new JsonArray())) {
            for (LootRarity rarity : LootRarity.values()) if (rarity.key.equals(key.getAsString())) aboveMax.add(rarity);
        }
        return new GearEnchanting(levels, aboveMax);
    }

    ItemStack apply(ItemStack stack, LootRarity rarity, RandomSource random) {
        int level = levels.getOrDefault(rarity, 0);
        if (level <= 0) return stack;
        try {
            GearKind kind = GearKind.of(stack);
            if (kind == null || kind == GearKind.ACCESSORY || stack.isEnchanted()) return stack;
            if (stack.getItem().getEnchantmentValue() > 0) stack = EnchantmentHelper.enchantItem(random, stack, level, false);
            if (aboveMax.contains(rarity)) exceed(stack, random);
        } catch (RuntimeException e) {
            TroveOfWonders.LOGGER.warn("Could not enchant {}", stack, e);
        }
        return stack;
    }

    private void exceed(ItemStack stack, RandomSource random) {
        Map<Enchantment, Integer> present = EnchantmentHelper.getEnchantments(stack);
        Enchantment chosen = null;
        for (Enchantment candidate : FAVOURITES) {
            if (!candidate.canEnchant(stack)) continue;
            if (present.containsKey(candidate) || EnchantmentHelper.isEnchantmentCompatible(present.keySet(), candidate)) {
                chosen = candidate;
                break;
            }
        }
        if (chosen == null) {
            List<Enchantment> options = new ArrayList<>(present.keySet().stream().filter(e -> e.getMaxLevel() > 1).toList());
            if (options.isEmpty()) {
                for (Enchantment e : BuiltInRegistries.ENCHANTMENT) {
                    if (e.isDiscoverable() && !e.isTreasureOnly() && !e.isCurse() && e.getMaxLevel() > 1 && e.canEnchant(stack) && EnchantmentHelper.isEnchantmentCompatible(present.keySet(), e)) options.add(e);
                }
            }
            if (options.isEmpty()) return;
            chosen = options.get(random.nextInt(options.size()));
        }
        present.put(chosen, chosen.getMaxLevel() + 1);
        EnchantmentHelper.setEnchantments(present, stack);
    }
}
