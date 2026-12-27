package com.pyding.trove.loot;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class ChestLoot {
    public record Entry(ItemStack stack, int min, int max, LootRarity rarity, float chance) {
        static final StreamCodec<RegistryFriendlyByteBuf, Entry> STREAM_CODEC = StreamCodec.composite(
                ItemStack.STREAM_CODEC, Entry::stack, ByteBufCodecs.VAR_INT, Entry::min, ByteBufCodecs.VAR_INT, Entry::max,
                LootRarity.STREAM_CODEC, Entry::rarity, ByteBufCodecs.FLOAT, Entry::chance, Entry::new);
    }

    private record Category(List<Entry> entries, float chance) {}

    public static final ChestLoot EMPTY = new ChestLoot(List.of());
    public static final StreamCodec<RegistryFriendlyByteBuf, ChestLoot> STREAM_CODEC =
            Entry.STREAM_CODEC.apply(ByteBufCodecs.<RegistryFriendlyByteBuf, Entry, List<Entry>>collection(ArrayList::new)).map(ChestLoot::new, ChestLoot::entries);

    private final List<Entry> entries;
    private final Map<LootRarity, Category> categories = new EnumMap<>(LootRarity.class);

    @Nullable
    private final GearEnchanting enchanting;

    public ChestLoot(List<Entry> entries) {
        this(entries, null);
    }

    ChestLoot(List<Entry> entries, @Nullable GearEnchanting enchanting) {
        this.enchanting = enchanting;
        this.entries = List.copyOf(entries);
        for (LootRarity rarity : LootRarity.values()) {
            List<Entry> matching = this.entries.stream().filter(e -> e.rarity == rarity).toList();
            if (matching.isEmpty()) continue;
            float chance = 0;
            for (Entry entry : matching) chance += entry.chance;
            categories.put(rarity, new Category(matching, chance));
        }
    }

    public List<Entry> entries() {
        return entries;
    }

    public boolean has(LootRarity rarity) {
        return categories.containsKey(rarity);
    }

    public float chanceOf(LootRarity rarity) {
        Category category = categories.get(rarity);
        return category == null ? 0 : category.chance;
    }

    public LootRarity rollRarity(RandomSource random) {
        float pick = random.nextFloat();
        for (int i = LootRarity.values().length - 1; i > 0; i--) {
            LootRarity rarity = LootRarity.values()[i];
            pick -= chanceOf(rarity);
            if (pick < 0) return rarity;
        }
        return LootRarity.COMMON;
    }

    public Reward roll(RandomSource random) {
        return rollItem(random, rollRarity(random));
    }

    public Reward rollItem(RandomSource random, LootRarity rarity) {
        Category category = nearest(rarity);
        if (category == null) return new Reward(new ItemStack(Items.DIAMOND), LootRarity.COMMON);
        float total = 0;
        for (Entry entry : category.entries) total += entry.chance;
        Entry chosen = category.entries.getLast();
        if (total > 0) {
            float pick = random.nextFloat() * total;
            for (Entry entry : category.entries) {
                pick -= entry.chance;
                if (pick < 0) {
                    chosen = entry;
                    break;
                }
            }
        } else {
            chosen = category.entries.get(random.nextInt(category.entries.size()));
        }
        int count = chosen.min + random.nextInt(Math.max(1, chosen.max - chosen.min + 1));
        ItemStack stack = chosen.stack.copyWithCount(count);
        return new Reward(enchanting == null ? stack : enchanting.apply(stack, chosen.rarity, random), chosen.rarity);
    }

    private Category nearest(LootRarity rarity) {
        LootRarity[] all = LootRarity.values();
        for (int i = rarity.ordinal(); i >= 0; i--) if (categories.containsKey(all[i])) return categories.get(all[i]);
        for (int i = rarity.ordinal() + 1; i < all.length; i++) if (categories.containsKey(all[i])) return categories.get(all[i]);
        return null;
    }
}
