package com.pyding.trove.shim;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.storage.loot.LootDataManager;
import net.minecraft.world.level.storage.loot.LootDataType;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.IdentityHashMap;
import java.util.Map;

public final class LootIds {
    private static Map<LootTable, ResourceLocation> ids = Map.of();

    public static void rebuild(MinecraftServer server) {
        LootDataManager tables = server.getLootData();
        Map<LootTable, ResourceLocation> found = new IdentityHashMap<>();
        for (ResourceLocation id : tables.getKeys(LootDataType.TABLE)) found.put(tables.getLootTable(id), id);
        ids = found;
    }

    public static ResourceLocation of(LootTable table) {
        return ids.get(table);
    }

    private LootIds() {}
}
