package com.pyding.trove.network;

import com.pyding.trove.block.TroveChestBlockEntity;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class ModNetwork {
    public static void register() {
        ServerPlayNetworking.registerGlobalReceiver(GameFinishedPayload.TYPE.id(), (server, player, handler, buf, sender) -> {
            GameFinishedPayload payload = GameFinishedPayload.STREAM_CODEC.decode(buf);
            server.execute(() -> {
                if (player.level().isLoaded(payload.pos()) && player.level().getBlockEntity(payload.pos()) instanceof TroveChestBlockEntity be) be.onScreenClosed(player, payload.again());
            });
        });
    }

    private ModNetwork() {}
}
