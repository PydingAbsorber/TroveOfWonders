package com.pyding.trove.worldgen;

import com.mojang.serialization.Codec;
import com.pyding.trove.ChestType;
import net.minecraft.util.StringRepresentable;

public enum DungeonKind implements StringRepresentable {
    DESERT_TOMB("desert_tomb", ChestType.DESERT, 16, -4, 15, 9, "chests/desert_pyramid"),
    SUNKEN_TEMPLE("sunken_temple", ChestType.WATER, 13, -3, 13, 9, "chests/shipwreck_treasure"),
    INFERNAL_CASINO("infernal_casino", ChestType.CASINO, 17, -6, 10, 9, "chests/bastion_other"),
    MAGIC_TOWER("magic_tower", ChestType.MAGIC, 12, -3, 36, 9, "chests/stronghold_library"),
    TYCOON_VILLA("tycoon_villa", ChestType.TYCOON, 13, -3, 16, 9, "chests/village/village_weaponsmith"),
    TYCOON_VAULT("tycoon_vault", ChestType.TYCOON, 13, -2, 9, 9, "chests/abandoned_mineshaft"),
    TYCOON_BANK("tycoon_bank", ChestType.TYCOON, 14, -3, 22, 9, "chests/village/village_toolsmith"),
    GLADIATOR_ARENA("gladiator_arena", ChestType.WEAPON, 16, -3, 9, 9, "chests/pillager_outpost");

    public static final Codec<DungeonKind> CODEC = StringRepresentable.fromEnum(DungeonKind::values);

    private final String name;
    public final ChestType chest;
    public final int halfSize;
    public final int minY;
    public final int maxY;
    public final int roomRadius;
    public final String lootTable;

    DungeonKind(String name, ChestType chest, int halfSize, int minY, int maxY, int roomRadius, String lootTable) {
        this.name = name;
        this.chest = chest;
        this.halfSize = halfSize;
        this.minY = minY;
        this.maxY = maxY;
        this.roomRadius = roomRadius;
        this.lootTable = lootTable;
    }

    public boolean onSurface() {
        return this == DESERT_TOMB || this == MAGIC_TOWER || this == TYCOON_VILLA || this == TYCOON_BANK || this == GLADIATOR_ARENA;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
