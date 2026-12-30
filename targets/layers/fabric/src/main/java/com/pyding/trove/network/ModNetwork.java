package com.pyding.trove.network;

import com.pyding.trove.block.TroveChestBlockEntity;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerPlayer;

public final class ModNetwork {
    public static void register() {
        PayloadTypeRegistry.playS2C().register(OpenGamePayload.TYPE, OpenGamePayload.STREAM_CODEC);
        PayloadTypeRegistry.playS2C().register(SyncLootPayload.TYPE, SyncLootPayload.STREAM_CODEC);
        PayloadTypeRegistry.playC2S().register(GameFinishedPayload.TYPE, GameFinishedPayload.STREAM_CODEC);
        ServerPlayNetworking.registerGlobalReceiver(GameFinishedPayload.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            if (player.level().isLoaded(payload.pos()) && player.level().getBlockEntity(payload.pos()) instanceof TroveChestBlockEntity be) be.onScreenClosed(player, payload.again());
        });
    }

    private ModNetwork() {}
}
