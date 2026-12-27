package com.pyding.trove;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class TroveConfig {
    public static final ModConfigSpec SPEC;

    public static final ModConfigSpec.BooleanValue KEYS_OBTAINABLE;
    public static final ModConfigSpec.BooleanValue NATURAL_CHESTS;

    public static final ModConfigSpec.DoubleValue DESERT_TOMB;
    public static final ModConfigSpec.DoubleValue SUNKEN_TEMPLE;
    public static final ModConfigSpec.DoubleValue INFERNAL_CASINO;
    public static final ModConfigSpec.DoubleValue MAGIC_TOWER_MAGICAL;
    public static final ModConfigSpec.DoubleValue MAGIC_TOWER_ANYWHERE;
    public static final ModConfigSpec.DoubleValue TYCOON_VILLA;
    public static final ModConfigSpec.DoubleValue TYCOON_VAULT;
    public static final ModConfigSpec.DoubleValue TYCOON_BANK;
    public static final ModConfigSpec.DoubleValue GLADIATOR_ARENA;
    public static final ModConfigSpec.IntValue VILLAGE_RADIUS;

    public static final ModConfigSpec.IntValue MOBS_MIN;
    public static final ModConfigSpec.IntValue MOBS_MAX;
    public static final ModConfigSpec.BooleanValue PROTECT_CHEST;

    public static final ModConfigSpec.DoubleValue KEY_CHEST_CHANCE;
    public static final ModConfigSpec.DoubleValue KEY_BARTER_CHANCE;
    public static final ModConfigSpec.DoubleValue KEY_MOB_MULTIPLIER;
    public static final ModConfigSpec.BooleanValue KEY_TRADES;

    public static final int DEFAULT_PITY = 12;
    public static final int OLD_PITY = 64;
    public static final ModConfigSpec.IntValue PITY_OPENINGS;
    public static final ModConfigSpec.DoubleValue FIRST_EPIC;
    public static final ModConfigSpec.DoubleValue FIRST_LEGENDARY;
    public static final ModConfigSpec.DoubleValue JACKPOT_CHANCE;
    public static final ModConfigSpec.IntValue JACKPOT_MULTIPLIER;
    public static final ModConfigSpec.IntValue WATER_MIN;
    public static final ModConfigSpec.IntValue WATER_MAX;
    public static final ModConfigSpec.IntValue BULK_MULTIPLIER;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();

        KEYS_OBTAINABLE = b.comment("false: keys cannot be obtained from any source: dungeon guardians, structure chests, mobs, bartering and trades.",
                "Only creative mode, commands, recipes and other mods can give them then").define("keysObtainable", true);
        NATURAL_CHESTS = b.comment("false: chests never appear in the world on their own, dungeons stop generating in new chunks").define("chestsSpawnNaturally", true);

        b.comment("Chance (0..1) that a dungeon appears at each of its candidate spots.",
                "Spot spacing lives in data/trove_of_wonders/worldgen/structure_set and can be changed with a datapack.").push("dungeons");
        DESERT_TOMB = chance(b, "desertTomb", 0.7);
        SUNKEN_TEMPLE = chance(b, "sunkenTemple", 0.6);
        INFERNAL_CASINO = chance(b, "infernalCasino", 0.6);
        MAGIC_TOWER_MAGICAL = chance(b.comment("Magical biomes and the outer End"), "magicTowerMagicalBiome", 0.8);
        MAGIC_TOWER_ANYWHERE = chance(b.comment("Any other biome"), "magicTowerAnyBiome", 0.12);
        TYCOON_VILLA = chance(b.comment("Above ground, any overworld biome"), "tycoonVilla", 0.2);
        TYCOON_VAULT = chance(b.comment("Below ground, any overworld biome"), "tycoonVault", 0.2);
        TYCOON_BANK = chance(b.comment("Next to a village; there are several candidate spots per village"), "tycoonVillageBank", 0.35);
        GLADIATOR_ARENA = chance(b.comment("Plains, savannas, meadows and badlands"), "gladiatorArena", 0.5);
        VILLAGE_RADIUS = b.comment("How far from the village centre the bank may stand, in chunks").defineInRange("villageRadiusChunks", 7, 4, 16);
        b.pop();

        b.push("guardians");
        MOBS_MIN = b.defineInRange("minCount", 5, 1, 64);
        MOBS_MAX = b.defineInRange("maxCount", 9, 1, 64);
        PROTECT_CHEST = b.comment("A dungeon chest cannot be broken or opened until its guardians are defeated").define("protectChestUntilCleared", true);
        b.pop();

        b.push("keys");
        KEY_CHEST_CHANCE = chance(b.comment("Chance to find a matching key in structure chests"), "structureChestChance", 0.08);
        KEY_BARTER_CHANCE = chance(b.comment("Casino Key from piglin bartering"), "piglinBarterChance", 0.02);
        KEY_MOB_MULTIPLIER = b.comment("Multiplier for key drops from thematic mobs, 0 disables").defineInRange("mobDropMultiplier", 1.0, 0, 100);
        KEY_TRADES = b.comment("Sell keys through the wandering trader and master villagers. Offers that already exist stay").define("trades", true);
        b.pop();

        b.push("minigames");
        PITY_OPENINGS = b.comment("A legendary prize is guaranteed on this opening when the previous ones gave none.",
                "Counted per player and per chest type, never shown in game. 0 disables").defineInRange("legendaryGuarantee", DEFAULT_PITY, 0, 10000);
        FIRST_EPIC = chance(b.comment("The first opening of a dungeon chest gives at least a rare prize. Chances of an epic and a legendary one, the rest is rare"), "firstOpeningEpicChance", 0.5);
        FIRST_LEGENDARY = chance(b, "firstOpeningLegendaryChance", 0.1);
        JACKPOT_CHANCE = chance(b.comment("Extra chance that all three casino reels match"), "casinoJackpotChance", 0.05);
        JACKPOT_MULTIPLIER = b.defineInRange("casinoJackpotMultiplier", 5, 1, 64);
        WATER_MIN = b.defineInRange("waterMinBubbles", 8, 2, 20);
        WATER_MAX = b.defineInRange("waterMaxBubbles", 20, 2, 20);
        b.pop();

        b.push("storage");
        BULK_MULTIPLIER = b.comment("Stack size multiplier for favourite items of a chest.",
                "Item lists are the tags trove_of_wonders:bulk/<chest>. Synced to clients on login.").defineInRange("bulkMultiplier", 8, 1, 64);
        b.pop();
        SPEC = b.build();
    }

    private static ModConfigSpec.DoubleValue chance(ModConfigSpec.Builder b, String name, double value) {
        return b.defineInRange(name, value, 0.0, 1.0);
    }

    private TroveConfig() {}
}
