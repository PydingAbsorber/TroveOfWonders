package com.pyding.trove.loot;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.pyding.trove.TroveOfWonders;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TieredItem;
import net.neoforged.neoforge.common.Tags;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

public final class GearLoot {
    public record Found(Item item, LootRarity rarity, float weight) {}

    private record Candidate(Item item, LootRarity rarity, Group group) {}

    private enum Group {
        WEAPONS("weapons", 400), ARMOR("armor", 350), ACCESSORIES("accessories", 250);

        final String key;
        final float weight;

        Group(String key, float weight) {
            this.key = key;
            this.weight = weight;
        }

        static Group of(GearKind kind) {
            return switch (kind) {
                case MELEE, RANGED, SHIELD -> WEAPONS;
                case ARMOR -> ARMOR;
                case ACCESSORY -> ACCESSORIES;
            };
        }
    }

    private static final int STURDY = 1500;

    static List<Found> collect(JsonObject settings, Set<Item> taken) {
        List<Pattern> excluded = new ArrayList<>();
        for (JsonElement pattern : GsonHelper.getAsJsonArray(settings, "exclude", new JsonArray())) excluded.add(pattern(pattern.getAsString()));
        Map<Pattern, LootRarity> forced = new LinkedHashMap<>();
        GsonHelper.getAsJsonObject(settings, "rarity", new JsonObject()).asMap()
                .forEach((id, rarity) -> forced.put(pattern(id), LootRarity.valueOf(rarity.getAsString().toUpperCase(Locale.ROOT))));
        List<Candidate> candidates = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            if (taken.contains(item) || excluded.stream().anyMatch(p -> p.matcher(id).matches())) continue;
            try {
                ItemStack stack = new ItemStack(item);
                if (stack.isEmpty() || stack.is(Tags.Items.HIDDEN_FROM_RECIPE_VIEWERS)) continue;
                GearKind kind = GearKind.of(stack);
                if (kind == null || !GsonHelper.getAsBoolean(settings, Group.of(kind).key, true)) continue;
                LootRarity rarity = forced.entrySet().stream().filter(e -> e.getKey().matcher(id).matches()).map(Map.Entry::getValue).findFirst().orElseGet(() -> rarity(stack, kind));
                candidates.add(new Candidate(item, rarity, Group.of(kind)));
            } catch (RuntimeException e) {
                TroveOfWonders.LOGGER.warn("Skipping {} in the weapon chest loot: {}", id, e.toString());
            }
        }
        int[][] counts = new int[LootRarity.values().length][Group.values().length];
        for (Candidate c : candidates) counts[c.rarity.ordinal()][c.group.ordinal()]++;
        return candidates.stream().map(c -> new Found(c.item, c.rarity, c.group.weight / counts[c.rarity.ordinal()][c.group.ordinal()])).toList();
    }

    private static Pattern pattern(String id) {
        return Pattern.compile(Pattern.quote(id).replace("*", "\\E.*\\Q"));
    }

    private static LootRarity rarity(ItemStack stack, GearKind kind) {
        int level = Math.max(named(stack.getRarity()), switch (kind) {
            case MELEE -> melee(stack);
            case ARMOR -> armor(stack);
            case ACCESSORY -> 1;
            default -> 0;
        });
        if (kind != GearKind.ACCESSORY && stack.getMaxDamage() >= STURDY) level = Math.max(level, 1);
        return LootRarity.values()[level];
    }

    private static int named(Rarity rarity) {
        return switch (rarity) {
            case COMMON -> 0;
            case UNCOMMON -> 1;
            case RARE -> 2;
            default -> 3;
        };
    }

    private static int melee(ItemStack stack) {
        double power = (1 + bonus(stack, Attributes.ATTACK_DAMAGE, EquipmentSlot.MAINHAND)) * Math.max(0.5, 4 + bonus(stack, Attributes.ATTACK_SPEED, EquipmentSlot.MAINHAND));
        int level = power >= 17 ? 3 : power >= 12.5 ? 2 : power >= 10.5 ? 1 : 0;
        if (stack.getItem() instanceof TieredItem tiered) {
            float tier = tiered.getTier().getAttackDamageBonus();
            level = Math.max(level, tier >= 6 ? 3 : tier >= 4 ? 2 : tier >= 3 ? 1 : 0);
        }
        return level;
    }

    private static int armor(ItemStack stack) {
        EquipmentSlot slot = GearKind.armorSlot(stack);
        double power = bonus(stack, Attributes.ARMOR, slot) + bonus(stack, Attributes.ARMOR_TOUGHNESS, slot);
        int diamond = switch (slot) {
            case CHEST -> 10;
            case LEGS -> 8;
            default -> 5;
        };
        return power >= diamond + 3 ? 3 : power >= diamond + 1 ? 2 : power >= diamond ? 1 : 0;
    }

    static double bonus(ItemStack stack, Holder<Attribute> attribute, EquipmentSlot slot) {
        return stack.getAttributeModifiers().modifiers().stream()
                .filter(e -> e.attribute().is(attribute) && e.slot().test(slot) && e.modifier().operation() == AttributeModifier.Operation.ADD_VALUE)
                .mapToDouble(e -> e.modifier().amount()).sum();
    }

    private GearLoot() {}
}
