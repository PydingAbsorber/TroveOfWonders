package com.pyding.trove.loot;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.StringReader;
import com.pyding.trove.ChestType;
import com.pyding.trove.Platform;
import com.pyding.trove.TroveConfig;
import com.pyding.trove.TroveOfWonders;
import net.minecraft.commands.arguments.item.ItemParser;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public final class LootManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final String DEFAULTS = "/trove_defaults/";
    private static final List<String> OLD_DEFAULTS = List.of("old/", "old/1.0.1/", "old/1.0.1-2/", "old/1.0.1-3/");
    private static final int OLD_LEGENDARY_WEIGHT = 3;
    private static Map<ChestType, ChestLoot> server = new EnumMap<>(ChestType.class);
    private static Map<ChestType, ChestLoot> client = new EnumMap<>(ChestType.class);

    public static ChestLoot get(ChestType type) {
        return server.getOrDefault(type, ChestLoot.EMPTY);
    }

    public static ChestLoot getClient(ChestType type) {
        return client.getOrDefault(type, ChestLoot.EMPTY);
    }

    public static Map<ChestType, ChestLoot> all() {
        return server;
    }

    public static void setClient(Map<ChestType, ChestLoot> loot) {
        client = loot;
    }

    public static void load(HolderLookup.Provider registries) {
        Map<ChestType, ChestLoot> loaded = new EnumMap<>(ChestType.class);
        ItemParser parser = new ItemParser(registries);
        boolean renewed = false;
        for (ChestType type : ChestType.values()) {
            String name = "loot/" + type.getSerializedName() + ".json";
            JsonObject json = upgrade(type, readConfig(name));
            if (isOldDefault(name, json)) {
                json = renew(name, json);
                renewed = true;
            }
            ChestLoot loot;
            try {
                loot = parse(type, json, parser, registries);
            } catch (RuntimeException e) {
                TroveOfWonders.LOGGER.error("Loot config of the {} chest is broken, using the built-in default", type.getSerializedName(), e);
                loot = parse(type, readDefault(name), parser, registries);
            }
            if (loot.entries().isEmpty()) TroveOfWonders.LOGGER.error("Loot config of the {} chest has no usable entries", type.getSerializedName());
            TroveOfWonders.LOGGER.info("Loaded {} loot entries for the {} chest", loot.entries().size(), type.getSerializedName());
            loaded.put(type, loot);
        }
        server = loaded;
        if (renewed && TroveConfig.PITY_OPENINGS.get() == TroveConfig.OLD_PITY) {
            TroveConfig.PITY_OPENINGS.set(TroveConfig.DEFAULT_PITY);
            TroveConfig.SPEC.save();
        }
    }

    private static boolean isOldDefault(String name, JsonObject json) {
        JsonObject current = json.deepCopy();
        current.remove("_comment");
        JsonObject bundled = readDefault(name);
        bundled.remove("_comment");
        if (bundled.equals(current)) return false;
        return OLD_DEFAULTS.stream().anyMatch(version -> {
            JsonObject old = readDefault(version + name);
            old.remove("_comment");
            return old.equals(current);
        });
    }

    private static JsonObject renew(String name, JsonObject old) {
        JsonObject bundled = readDefault(name);
        try {
            Files.writeString(Platform.configDir().resolve(TroveOfWonders.MODID).resolve(name), GSON.toJson(bundled));
            TroveOfWonders.LOGGER.info("{} was never edited, replaced it with the new default", name);
            return bundled;
        } catch (IOException e) {
            TroveOfWonders.LOGGER.error("Could not update {}", name, e);
            return old;
        }
    }

    public static JsonObject readConfig(String name) {
        Path file = Platform.configDir().resolve(TroveOfWonders.MODID).resolve(name);
        try {
            if (Files.notExists(file)) {
                Files.createDirectories(file.getParent());
                try (InputStream in = LootManager.class.getResourceAsStream(DEFAULTS + name)) {
                    Files.copy(in, file);
                }
            }
            try (Reader reader = Files.newBufferedReader(file)) {
                return GsonHelper.parse(reader, true);
            }
        } catch (IOException | RuntimeException e) {
            TroveOfWonders.LOGGER.error("Cannot read {}, using the built-in default", file, e);
            return readDefault(name);
        }
    }

    private static JsonObject readDefault(String name) {
        try (InputStream in = LootManager.class.getResourceAsStream(DEFAULTS + name)) {
            return GSON.fromJson(new String(in.readAllBytes(), StandardCharsets.UTF_8), JsonObject.class);
        } catch (IOException e) {
            throw new IllegalStateException("Missing bundled default " + name, e);
        }
    }

    private static JsonObject upgrade(ChestType type, JsonObject json) {
        if (!(json.get("rarity_chances") instanceof JsonObject old) || !old.has(LootRarity.COMMON.key)) return json;
        String name = "loot/" + type.getSerializedName() + ".json";
        try {
            JsonObject bundled = readDefault(name);
            JsonObject chances = bundled.getAsJsonObject("rarity_chances");
            boolean untouched = GsonHelper.getAsInt(old, LootRarity.LEGENDARY.key, 0) == OLD_LEGENDARY_WEIGHT;
            if (!untouched) {
                float total = 0;
                for (LootRarity rarity : LootRarity.values()) total += Math.max(0, GsonHelper.getAsFloat(old, rarity.key, 0));
                if (total <= 0) return json;
                chances = new JsonObject();
                for (LootRarity rarity : LootRarity.values()) {
                    if (rarity != LootRarity.COMMON) chances.addProperty(rarity.key, Math.max(0, GsonHelper.getAsFloat(old, rarity.key, 0)) * 100 / total);
                }
            }
            json.add("rarity_chances", chances);
            json.add("_comment", bundled.get("_comment"));
            Files.writeString(Platform.configDir().resolve(TroveOfWonders.MODID).resolve(name), GSON.toJson(json));
            TroveOfWonders.LOGGER.info("Converted {} to category percents", name);
        } catch (IOException | RuntimeException e) {
            TroveOfWonders.LOGGER.error("Could not convert {}", name, e);
        }
        return json;
    }

    private record Raw(ItemStack stack, int min, int max, float weight) {}

    private static ChestLoot parse(ChestType type, JsonObject json, ItemParser parser, HolderLookup.Provider registries) {
        LootRarity[] rarities = LootRarity.values();
        List<List<Raw>> raw = new ArrayList<>(rarities.length);
        for (LootRarity rarity : rarities) {
            List<Raw> list = new ArrayList<>();
            for (JsonElement element : GsonHelper.getAsJsonArray(json, rarity.key, new JsonArray())) {
                try {
                    parseEntry(element.getAsJsonObject(), parser).ifPresent(list::add);
                } catch (Exception e) {
                    TroveOfWonders.LOGGER.warn("Bad {} entry in the loot config of the {} chest: {} ({})", rarity.key, type.getSerializedName(), element, e.getMessage());
                }
            }
            raw.add(list);
        }
        if (GsonHelper.getAsBoolean(json, "check_power", false)) {
            List<Raw> demoted = new ArrayList<>();
            for (LootRarity rarity : rarities) {
                raw.get(rarity.ordinal()).removeIf(r -> {
                    if (GearLoot.isWorthy(r.stack, rarity)) return false;
                    if (rarity.ordinal() > LootRarity.RARE.ordinal() && GearLoot.isWorthy(r.stack, LootRarity.RARE)) demoted.add(r);
                    return true;
                });
            }
            raw.get(LootRarity.RARE.ordinal()).addAll(demoted);
        }
        if (json.get("auto") instanceof JsonObject auto) {
            float[] listed = new float[rarities.length];
            for (LootRarity rarity : rarities) for (Raw r : raw.get(rarity.ordinal())) listed[rarity.ordinal()] += r.weight;
            for (GearLoot.Found found : GearLoot.collect(auto, listedMods(json), listed)) {
                raw.get(found.rarity().ordinal()).add(new Raw(new ItemStack(found.item()), 1, 1, found.weight()));
            }
        }
        float[] chances = categoryChances(GsonHelper.getAsJsonObject(json, "rarity_chances", new JsonObject()), raw);
        List<ChestLoot.Entry> entries = new ArrayList<>();
        for (LootRarity rarity : rarities) {
            List<Raw> list = raw.get(rarity.ordinal());
            float weights = 0;
            for (Raw r : list) weights += r.weight;
            for (Raw r : list) entries.add(new ChestLoot.Entry(r.stack, r.min, r.max, rarity, chances[rarity.ordinal()] * r.weight / weights));
        }
        entries.sort(Comparator.comparing(ChestLoot.Entry::rarity).thenComparing(e -> -e.chance()));
        return new ChestLoot(entries, json.get("enchanting") instanceof JsonObject enchanting ? GearEnchanting.parse(enchanting, registries) : null);
    }

    private static boolean exists(String id) {
        ResourceLocation item = ResourceLocation.tryParse(id.split("[\\[{]", 2)[0]);
        return item != null && BuiltInRegistries.ITEM.containsKey(item);
    }

    private static Set<String> listedMods(JsonObject json) {
        Map<String, int[]> counts = new HashMap<>();
        for (LootRarity rarity : LootRarity.values()) {
            for (JsonElement element : GsonHelper.getAsJsonArray(json, rarity.key, new JsonArray())) {
                if (!(element instanceof JsonObject entry) || !entry.has("item")) continue;
                String id = entry.get("item").getAsString();
                int[] count = counts.computeIfAbsent(id.split("[:\\[]")[0], mod -> new int[2]);
                count[0]++;
                if (!id.startsWith("#") && exists(id)) count[1]++;
            }
        }
        Set<String> mods = new HashSet<>();
        counts.forEach((mod, count) -> {
            if (count[1] * 2 >= count[0]) mods.add(mod);
        });
        mods.add("minecraft");
        return mods;
    }

    private static float[] categoryChances(JsonObject json, List<List<Raw>> raw) {
        LootRarity[] rarities = LootRarity.values();
        float[] chances = new float[rarities.length];
        float special = 0;
        for (int i = 1; i < rarities.length; i++) {
            if (raw.get(i).isEmpty()) continue;
            chances[i] = Mth.clamp(GsonHelper.getAsFloat(json, rarities[i].key, 0), 0, 100) / 100;
            special += chances[i];
        }
        if (special > 1) for (int i = 1; i < chances.length; i++) chances[i] /= special;
        float rest = Math.max(0, 1 - special);
        for (int i = 0; i < chances.length; i++) {
            if (raw.get(i).isEmpty()) continue;
            chances[i] += rest;
            break;
        }
        return chances;
    }

    private static Optional<Raw> parseEntry(JsonObject json, ItemParser parser) throws Exception {
        String id = GsonHelper.getAsString(json, "item");
        ItemStack stack;
        if (id.startsWith("#")) {
            TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.parse(id.substring(1)));
            Optional<Item> first = BuiltInRegistries.ITEM.getTag(tag).stream().flatMap(set -> set.stream())
                    .min(Comparator.comparing(h -> h.unwrapKey().orElseThrow().location())).map(h -> h.value());
            if (first.isEmpty()) return Optional.empty();
            stack = new ItemStack(first.get());
        } else {
            if (!exists(id)) return Optional.empty();
            ItemParser.ItemResult result = parser.parse(new StringReader(id));
            stack = new ItemStack(result.item(), 1, result.components());
        }
        if (stack.isEmpty()) return Optional.empty();
        int min = Mth.clamp(GsonHelper.getAsInt(json, "min", 1), 1, 99);
        int max = Mth.clamp(GsonHelper.getAsInt(json, "max", min), min, 99);
        float weight = GsonHelper.getAsFloat(json, "weight", 10);
        return weight <= 0 ? Optional.empty() : Optional.of(new Raw(stack, min, max, weight));
    }

    private LootManager() {}
}
