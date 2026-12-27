package com.pyding.trove.loot;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.pyding.trove.TroveOfWonders;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public record GearEnchanting(Map<LootRarity, Integer> levels, Set<LootRarity> aboveMax, HolderLookup.RegistryLookup<Enchantment> registry) {
    private static final List<ResourceKey<Enchantment>> FAVOURITES = List.of(Enchantments.SHARPNESS, Enchantments.PROTECTION, Enchantments.POWER, Enchantments.DENSITY,
            Enchantments.IMPALING, Enchantments.PIERCING, Enchantments.QUICK_CHARGE);

    static GearEnchanting parse(JsonObject json, HolderLookup.Provider registries) {
        Map<LootRarity, Integer> levels = new EnumMap<>(LootRarity.class);
        for (LootRarity rarity : LootRarity.values()) levels.put(rarity, GsonHelper.getAsInt(json, rarity.key, 0));
        Set<LootRarity> aboveMax = EnumSet.noneOf(LootRarity.class);
        for (JsonElement key : GsonHelper.getAsJsonArray(json, "above_max", new JsonArray())) {
            for (LootRarity rarity : LootRarity.values()) if (rarity.key.equals(key.getAsString())) aboveMax.add(rarity);
        }
        return new GearEnchanting(levels, aboveMax, registries.lookupOrThrow(Registries.ENCHANTMENT));
    }

    ItemStack apply(ItemStack stack, LootRarity rarity, RandomSource random) {
        int level = levels.getOrDefault(rarity, 0);
        if (level <= 0) return stack;
        try {
            GearKind kind = GearKind.of(stack);
            if (kind == null || kind == GearKind.ACCESSORY || stack.isEnchanted()) return stack;
            List<Holder<Enchantment>> table = registry.get(EnchantmentTags.IN_ENCHANTING_TABLE).stream().flatMap(set -> set.stream()).toList();
            if (stack.getEnchantmentValue() > 0) stack = EnchantmentHelper.enchantItem(random, stack, level, table.stream());
            if (aboveMax.contains(rarity)) exceed(stack, table, random);
        } catch (RuntimeException e) {
            TroveOfWonders.LOGGER.warn("Could not enchant {}", stack, e);
        }
        return stack;
    }

    private void exceed(ItemStack stack, List<Holder<Enchantment>> table, RandomSource random) {
        ItemEnchantments present = stack.getOrDefault(net.minecraft.core.component.DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        Holder<Enchantment> chosen = null;
        for (ResourceKey<Enchantment> key : FAVOURITES) {
            Holder<Enchantment> candidate = registry.get(key).orElse(null);
            if (candidate == null || !stack.supportsEnchantment(candidate)) continue;
            if (present.getLevel(candidate) > 0 || EnchantmentHelper.isEnchantmentCompatible(present.keySet(), candidate)) {
                chosen = candidate;
                break;
            }
        }
        if (chosen == null) {
            List<Holder<Enchantment>> options = new ArrayList<>(present.keySet().stream().filter(e -> e.value().getMaxLevel() > 1).toList());
            if (options.isEmpty()) {
                options.addAll(table.stream().filter(e -> e.value().getMaxLevel() > 1 && stack.supportsEnchantment(e) && EnchantmentHelper.isEnchantmentCompatible(present.keySet(), e)).toList());
            }
            if (options.isEmpty()) return;
            chosen = options.get(random.nextInt(options.size()));
        }
        Holder<Enchantment> best = chosen;
        EnchantmentHelper.updateEnchantments(stack, enchantments -> enchantments.set(best, best.value().getMaxLevel() + 1));
    }
}
