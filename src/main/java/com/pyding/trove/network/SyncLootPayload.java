package com.pyding.trove.network;

import com.pyding.trove.ChestType;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.loot.ChestLoot;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.HashMap;
import java.util.Map;

public record SyncLootPayload(Map<ChestType, ChestLoot> loot, int bulkMultiplier) implements CustomPacketPayload {
    public static final Type<SyncLootPayload> TYPE = new Type<>(TroveOfWonders.id("sync_loot"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SyncLootPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, ChestType.STREAM_CODEC, ChestLoot.STREAM_CODEC), SyncLootPayload::loot,
            ByteBufCodecs.VAR_INT, SyncLootPayload::bulkMultiplier, SyncLootPayload::new);

    @Override
    public Type<SyncLootPayload> type() {
        return TYPE;
    }
}
