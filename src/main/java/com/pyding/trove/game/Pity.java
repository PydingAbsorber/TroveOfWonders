package com.pyding.trove.game;

import com.mojang.serialization.Codec;
import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.TroveConfig;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;

public record Pity(Map<ChestType, Integer> misses) {
    public static final Codec<Pity> CODEC = Codec.unboundedMap(ChestType.CODEC, Codec.INT).xmap(Pity::new, Pity::misses);
    public static final Pity NONE = new Pity(Map.of());

    static boolean isDue(ServerPlayer player, ChestType type) {
        int limit = TroveConfig.PITY_OPENINGS.get();
        return limit > 0 && player.getData(ModRegistry.PITY).misses.getOrDefault(type, 0) + 1 >= limit;
    }

    static void record(ServerPlayer player, ChestType type, boolean legendary) {
        Map<ChestType, Integer> updated = new HashMap<>(player.getData(ModRegistry.PITY).misses);
        if (legendary) updated.remove(type);
        else updated.merge(type, 1, Integer::sum);
        player.setData(ModRegistry.PITY, new Pity(updated));
    }
}
