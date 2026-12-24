package com.pyding.trove.guard;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.pyding.trove.ChestType;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.loot.LootManager;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class GuardianList {
    private record Entry(EntityType<?> type, int weight, int max) {}

    private static Map<ChestType, List<Entry>> lists = new EnumMap<>(ChestType.class);

    public static void load() {
        Map<ChestType, List<Entry>> loaded = new EnumMap<>(ChestType.class);
        for (ChestType type : ChestType.values()) {
            List<Entry> entries = new ArrayList<>();
            JsonObject json = LootManager.readConfig("guardians/" + type.getSerializedName() + ".json");
            if (!GsonHelper.isArrayNode(json, "mobs")) TroveOfWonders.LOGGER.error("Guardian config of the {} chest has no \"mobs\" list", type.getSerializedName());
            for (JsonElement element : GsonHelper.isArrayNode(json, "mobs") ? json.getAsJsonArray("mobs") : new JsonArray()) {
                try {
                    JsonObject o = element.getAsJsonObject();
                    ResourceLocation id = ResourceLocation.parse(GsonHelper.getAsString(o, "entity"));
                    if (!BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
                        if (ModList.get().isLoaded(id.getNamespace())) TroveOfWonders.LOGGER.warn("Unknown guardian {}", id);
                        continue;
                    }
                    int weight = GsonHelper.getAsInt(o, "weight", 10);
                    if (weight > 0) entries.add(new Entry(BuiltInRegistries.ENTITY_TYPE.get(id), weight, GsonHelper.getAsInt(o, "max", 64)));
                } catch (RuntimeException e) {
                    TroveOfWonders.LOGGER.warn("Bad guardian entry for the {} chest: {} ({})", type.getSerializedName(), element, e.getMessage());
                }
            }
            loaded.put(type, entries);
        }
        lists = loaded;
    }

    public static List<EntityType<?>> roll(ChestType type, int count, RandomSource random) {
        List<Entry> pool = new ArrayList<>(lists.getOrDefault(type, List.of()));
        Map<Entry, Integer> used = new HashMap<>();
        List<EntityType<?>> out = new ArrayList<>();
        while (out.size() < count && !pool.isEmpty()) {
            int total = pool.stream().mapToInt(Entry::weight).sum();
            int pick = random.nextInt(total);
            for (Entry entry : pool) {
                pick -= entry.weight;
                if (pick >= 0) continue;
                out.add(entry.type);
                if (used.merge(entry, 1, Integer::sum) >= entry.max) pool.remove(entry);
                break;
            }
        }
        return out;
    }

    private GuardianList() {}
}
