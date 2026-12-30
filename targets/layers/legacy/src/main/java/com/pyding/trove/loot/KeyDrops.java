package com.pyding.trove.loot;

import com.pyding.trove.ChestType;
import com.pyding.trove.TroveConfig;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

public final class KeyDrops {
    private record MobDrop(ChestType type, float chance) {}

    private static final Map<ChestType, List<String>> CHESTS = Map.of(
            ChestType.WEAPON, List.of("blacksmith", "weaponsmith", "armorer"),
            ChestType.DESERT, List.of("desert", "pyramid", "tomb"),
            ChestType.WATER, List.of("shipwreck", "sunken", "ocean", "gameplay/fishing/treasure"),
            ChestType.CASINO, List.of("bastion", "nether_bridge"),
            ChestType.MAGIC, List.of("stronghold_library", "end_city", "woodland_mansion", "wizard", "library", "astralsorcery:", "thaumcraft:"),
            ChestType.TYCOON, List.of("abandoned_mineshaft", "simple_dungeon", "igloo_chest"));
    private static final Map<String, MobDrop> MOBS = Map.ofEntries(
            Map.entry("minecraft:husk", new MobDrop(ChestType.DESERT, 0.005F)),
            Map.entry("minecraft:guardian", new MobDrop(ChestType.WATER, 0.015F)),
            Map.entry("minecraft:elder_guardian", new MobDrop(ChestType.WATER, 0.5F)),
            Map.entry("minecraft:squid", new MobDrop(ChestType.WATER, 0.005F)),
            Map.entry("minecraft:zombified_piglin", new MobDrop(ChestType.CASINO, 0.005F)),
            Map.entry("minecraft:blaze", new MobDrop(ChestType.CASINO, 0.01F)),
            Map.entry("minecraft:witch", new MobDrop(ChestType.MAGIC, 0.02F)),
            Map.entry("minecraft:evoker", new MobDrop(ChestType.MAGIC, 0.12F)),
            Map.entry("minecraft:zombie_villager", new MobDrop(ChestType.TYCOON, 0.01F)),
            Map.entry("minecraft:vindicator", new MobDrop(ChestType.WEAPON, 0.02F)),
            Map.entry("minecraft:wither_skeleton", new MobDrop(ChestType.WEAPON, 0.01F)));

    public static Optional<ChestType> fromMob(String id, Random random) {
        MobDrop drop = MOBS.get(id);
        return drop != null && TroveConfig.KEYS_OBTAINABLE.get() && random.nextFloat() < drop.chance * TroveConfig.KEY_MOB_MULTIPLIER.get() ? Optional.of(drop.type) : Optional.empty();
    }

    public static Optional<ChestType> chestType(String table) {
        for (ChestType type : new ChestType[]{ChestType.WEAPON, ChestType.DESERT, ChestType.WATER, ChestType.CASINO, ChestType.MAGIC, ChestType.TYCOON}) {
            for (String part : CHESTS.get(type)) if (table.contains(part)) return Optional.of(type);
        }
        return Optional.empty();
    }

    private KeyDrops() {}
}
