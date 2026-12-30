package com.pyding.trove.dev;

import com.pyding.trove.item.TroveKeyItem;
import com.pyding.trove.worldgen.DungeonKind;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSet;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

final class SmokeData {
    static BlockPos locate(ServerLevel level, DungeonKind kind) {
        BlockPos at = level.getChunkSource().getGenerator().findNearestMapFeature(level, com.pyding.trove.ModRegistry.STRUCTURES.get(kind), BlockPos.ZERO, 40, false);
        return at;
    }

    static int keys(ServerLevel level, ServerPlayer player, String table, int times) {
        LootTable loot = level.getServer().getLootTables().get(new ResourceLocation(table));
        LootContext params = new LootContext.Builder(level).withRandom(level.random).withParameter(LootContextParams.THIS_ENTITY, player).withParameter(LootContextParams.ORIGIN, player.position())
                .withParameter(LootContextParams.DAMAGE_SOURCE, net.minecraft.world.damagesource.DamageSource.playerAttack(player)).withParameter(LootContextParams.LAST_DAMAGE_PLAYER, player)
                .create(new LootContextParamSet.Builder().optional(LootContextParams.THIS_ENTITY).optional(LootContextParams.ORIGIN)
                        .optional(LootContextParams.DAMAGE_SOURCE).optional(LootContextParams.LAST_DAMAGE_PLAYER).build());
        int[] found = {0};
        for (int i = 0; i < times; i++) loot.getRandomItems(params).forEach(stack -> {
            if (stack.getItem() instanceof TroveKeyItem) found[0]++;
        });
        return found[0];
    }

    private SmokeData() {}
}
