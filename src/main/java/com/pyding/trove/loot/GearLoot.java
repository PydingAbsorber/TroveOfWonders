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
import org.jetbrains.annotations.Nullable;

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
    private static final int FRAGILE = 250;
    private static final float SINGLE_WEIGHT = 10;
    private static final float AUTO_SHARE = 0.5F;

    static List<Found> collect(JsonObject settings, Set<String> listedMods, float[] listedWeights) {
        List<Pattern> excluded = new ArrayList<>();
        for (JsonElement pattern : GsonHelper.getAsJsonArray(settings, "exclude", new JsonArray())) excluded.add(pattern(pattern.getAsString()));
        Map<Pattern, LootRarity> forced = new LinkedHashMap<>();
        GsonHelper.getAsJsonObject(settings, "rarity", new JsonObject()).asMap()
                .forEach((id, rarity) -> forced.put(pattern(id), LootRarity.valueOf(rarity.getAsString().toUpperCase(Locale.ROOT))));
        List<Candidate> candidates = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            if (listedMods.contains(BuiltInRegistries.ITEM.getKey(item).getNamespace()) || excluded.stream().anyMatch(p -> p.matcher(id).matches())) continue;
            try {
                ItemStack stack = new ItemStack(item);
                if (stack.isEmpty() || stack.is(Tags.Items.HIDDEN_FROM_RECIPE_VIEWERS)) continue;
                GearKind kind = GearKind.of(stack);
                if (kind == null || !GsonHelper.getAsBoolean(settings, Group.of(kind).key, true)) continue;
                LootRarity rarity = forced.entrySet().stream().filter(e -> e.getKey().matcher(id).matches()).map(Map.Entry::getValue).findFirst().orElseGet(() -> rarity(stack, kind));
                if (rarity == null || !isWorthy(stack, rarity)) continue;
                candidates.add(new Candidate(item, rarity, Group.of(kind)));
            } catch (RuntimeException e) {
                TroveOfWonders.LOGGER.warn("Skipping {} in the weapon chest loot: {}", id, e.toString());
            }
        }
        int[][] counts = new int[LootRarity.values().length][Group.values().length];
        for (Candidate c : candidates) counts[c.rarity.ordinal()][c.group.ordinal()]++;
        return candidates.stream().map(c -> {
            float share = c.group.weight / 1000 / counts[c.rarity.ordinal()][c.group.ordinal()];
            return new Found(c.item, c.rarity, Math.min(SINGLE_WEIGHT, share * Math.max(SINGLE_WEIGHT, listedWeights[c.rarity.ordinal()] * AUTO_SHARE)));
        }).toList();
    }

    private static Pattern pattern(String id) {
        return Pattern.compile(Pattern.quote(id).replace("*", "\\E.*\\Q"));
    }

    @Nullable
    private static LootRarity rarity(ItemStack stack, GearKind kind) {
        int name = named(stack.getRarity());
        int power = switch (kind) {
            case MELEE -> melee(stack);
            case ARMOR -> armor(stack);
            default -> 1;
        };
        if (kind != GearKind.ACCESSORY && stack.getMaxDamage() >= STURDY) power = Math.max(power, 1);
        if (power == 0 && name == 0) return null;
        return LootRarity.values()[Math.max(name, Math.max(0, power - 1))];
    }

    public static boolean isWorthy(ItemStack stack, LootRarity rarity) {
        GearKind kind = GearKind.of(stack);
        if (kind != GearKind.MELEE && kind != GearKind.ARMOR || BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals("minecraft")) return true;
        if (kind == GearKind.MELEE && stack.getMaxDamage() > 0 && stack.getMaxDamage() < FRAGILE) return false;
        if (named(stack.getRarity()) >= 2 || hasBonus(stack)) return true;
        boolean high = rarity.ordinal() >= LootRarity.EPIC.ordinal();
        if (kind == GearKind.ARMOR) return armor(stack) >= (high ? 2 : 1);
        double hit = 1 + stack.getAttributeModifiers().modifiers().stream().filter(e -> isDamage(e.attribute()) && e.modifier().operation() == AttributeModifier.Operation.ADD_VALUE)
                .mapToDouble(e -> e.modifier().amount()).sum();
        double power = hit * Math.max(0.5, 4 + bonus(stack, Attributes.ATTACK_SPEED, EquipmentSlot.MAINHAND));
        return high ? hit >= 10 || power >= 12 : hit >= 9 || power >= 10.5;
    }

    private static boolean hasBonus(ItemStack stack) {
        return stack.getAttributeModifiers().modifiers().stream().anyMatch(e -> e.modifier().amount() > 0 && !isDamage(e.attribute()) && !e.attribute().is(Attributes.ATTACK_SPEED)
                && !e.attribute().is(Attributes.ARMOR) && !e.attribute().is(Attributes.ARMOR_TOUGHNESS) && !e.attribute().is(Attributes.KNOCKBACK_RESISTANCE));
    }

    private static boolean isDamage(Holder<Attribute> attribute) {
        return attribute.unwrapKey().map(key -> key.location().getPath()).filter(path -> path.endsWith("attack_damage") || path.endsWith("magic_damage")).isPresent();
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
