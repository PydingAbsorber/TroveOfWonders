package com.pyding.trove.dev;

import com.mojang.datafixers.util.Pair;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.item.TroveKeyItem;
import com.pyding.trove.worldgen.DungeonKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

final class SmokeData {
    static BlockPos locate(ServerLevel level, DungeonKind kind) {
        Holder<Structure> structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolderOrThrow(ResourceKey.create(Registries.STRUCTURE, TroveOfWonders.id(kind.getSerializedName())));
        BlockPos found = place(level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.direct(structure), BlockPos.ZERO, 40, false));
        return found;
    }

    private static BlockPos place(Pair<BlockPos, Holder<Structure>> found) {
        if (found == null) return null;
        BlockPos[] at = {null};
        found.mapFirst(pos -> at[0] = pos);
        return at[0];
    }

    static int keys(ServerLevel level, ServerPlayer player, String table, int times) {
        LootTable loot = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.withDefaultNamespace(table)));
        LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.THIS_ENTITY, player).withParameter(LootContextParams.ORIGIN, player.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, level.damageSources().playerAttack(player)).withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player)
                .create(new LootContextParamSet.Builder().optional(LootContextParams.THIS_ENTITY).optional(LootContextParams.ORIGIN)
                        .optional(LootContextParams.DAMAGE_SOURCE).optional(LootContextParams.LAST_DAMAGE_PLAYER).build());
        int[] found = {0};
        for (int i = 0; i < times; i++) loot.getRandomItems(params, stack -> {
            if (stack.getItem() instanceof TroveKeyItem) found[0]++;
        });
        return found[0];
    }

    private SmokeData() {}
}
