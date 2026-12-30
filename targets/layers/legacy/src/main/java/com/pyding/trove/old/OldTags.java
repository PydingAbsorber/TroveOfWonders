package com.pyding.trove.old;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.mc.ItemStack;
import net.minecraft.util.ResourceLocation;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class OldTags {
    private static final Map<String, OldTags> LOADED = new HashMap<>();
    private static final Map<String, String> SINGLE = Map.of("ender_pearls", "enderpearl", "leather", "leather", "string", "string", "feathers", "feather", "gunpowder", "gunpowder",
            "sand", "sand", "sandstone", "sandstone", "rods/wooden", "stickWood", "foods/raw_fish", "listAllfishraw");
    private static final Map<String, String> PREFIXES = Map.of("ingots", "ingot", "nuggets", "nugget", "storage_blocks", "block", "gems", "gem", "dusts", "dust", "plates", "plate",
            "gears", "gear", "wires", "wire", "rods", "stick", "ores", "ore");
    private final Set<String> ores = new HashSet<>(), prefixes = new HashSet<>();
    private final Set<Long> exact = new HashSet<>();
    private final List<ItemStack> listed = new ArrayList<>();
    private final Map<Long, Boolean> known = new HashMap<>();
    private List<ItemStack> items;

    public static synchronized OldTags of(ResourceLocation id) {
        return LOADED.computeIfAbsent(id.toString(), OldTags::new);
    }

    private OldTags(String id) {
        String[] parts = id.split(":", 2);
        if (!parts[0].equals(TroveOfWonders.MODID)) {
            ore(parts[1]);
            return;
        }
        try (InputStream in = OldTags.class.getResourceAsStream("/data/" + parts[0] + "/tags/items/" + parts[1] + ".json")) {
            if (in == null) return;
            for (JsonElement entry : new JsonParser().parse(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonArray("values")) {
                String value = entry.isJsonObject() ? entry.getAsJsonObject().get("id").getAsString() : entry.getAsString();
                if (value.startsWith("#forge:") || value.startsWith("#c:")) ore(value.substring(value.indexOf(':') + 1));
                else if (!value.startsWith("#")) add(Flat.stack(value));
            }
        } catch (Exception e) {
            TroveOfWonders.LOGGER.error("Cannot read the tag {}", id, e);
        }
    }

    private void add(ItemStack stack) {
        if (!stack.isEmpty() && exact.add(key(stack))) listed.add(stack);
    }

    private void ore(String path) {
        if (SINGLE.containsKey(path)) ores.add(SINGLE.get(path));
        int slash = path.indexOf('/');
        String prefix = PREFIXES.get(slash < 0 ? path : path.substring(0, slash));
        if (prefix == null) return;
        if (slash < 0) {
            prefixes.add(prefix);
            return;
        }
        StringBuilder name = new StringBuilder(prefix);
        for (String word : path.substring(slash + 1).split("_")) if (!word.isEmpty()) name.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        ores.add(name.toString());
        if (name.toString().endsWith("Aluminum")) ores.add(name.toString().replace("Aluminum", "Aluminium"));
    }

    private static long key(ItemStack stack) {
        int id = net.minecraft.item.Item.getIdFromItem(stack.getItem());
        return (long) id << 32 | (stack.getMaxDamage() > 0 || stack.getItem().getHasSubtypes() == false ? 0 : stack.getMeta());
    }

    private boolean matches(String ore) {
        if (ores.contains(ore)) return true;
        for (String prefix : prefixes) if (ore.length() > prefix.length() && ore.startsWith(prefix) && Character.isUpperCase(ore.charAt(prefix.length()))) return true;
        return false;
    }

    public boolean contains(ItemStack stack) {
        if (stack.isEmpty()) return false;
        long key = key(stack);
        if (exact.contains(key)) return true;
        return known.computeIfAbsent(key, k -> V.ores(stack.raw()).stream().anyMatch(this::matches));
    }

    public List<ItemStack> items() {
        if (items != null) return items;
        List<ItemStack> out = new ArrayList<>(listed);
        Set<Long> seen = new HashSet<>(exact);
        for (String ore : V.oreNames()) if (matches(ore)) for (ItemStack stack : V.oreStacks(ore)) if (seen.add(key(stack))) out.add(stack);
        return items = out;
    }
}
