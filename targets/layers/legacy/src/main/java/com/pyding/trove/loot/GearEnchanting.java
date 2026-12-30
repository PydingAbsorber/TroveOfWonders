package com.pyding.trove.loot;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.mc.GsonHelper;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.old.V;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public record GearEnchanting(Map<LootRarity, Integer> levels, Set<LootRarity> aboveMax) {
    static GearEnchanting parse(JsonObject json, Object registries) {
        Map<LootRarity, Integer> levels = new EnumMap<>(LootRarity.class);
        for (LootRarity rarity : LootRarity.values()) levels.put(rarity, GsonHelper.getAsInt(json, rarity.key, 0));
        Set<LootRarity> aboveMax = EnumSet.noneOf(LootRarity.class);
        for (JsonElement key : GsonHelper.getAsJsonArray(json, "above_max", new JsonArray())) {
            for (LootRarity rarity : LootRarity.values()) if (rarity.key.equals(key.getAsString())) aboveMax.add(rarity);
        }
        return new GearEnchanting(levels, aboveMax);
    }

    ItemStack apply(ItemStack stack, LootRarity rarity, Random random) {
        int level = levels.getOrDefault(rarity, 0);
        if (level <= 0) return stack;
        try {
            GearKind kind = GearKind.of(stack);
            if (kind == null || kind == GearKind.ACCESSORY || stack.isEnchanted()) return stack;
            if (V.enchantability(stack) > 0) stack = V.enchantRandomly(random, stack, level);
            if (aboveMax.contains(rarity)) V.exceed(stack, random);
        } catch (RuntimeException e) {
            TroveOfWonders.LOGGER.warn("Could not enchant {}", stack, e);
        }
        return stack;
    }
}
