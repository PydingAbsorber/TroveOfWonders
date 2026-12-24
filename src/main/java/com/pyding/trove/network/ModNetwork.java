package com.pyding.trove.network;

import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.block.BulkItemHandler;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.client.screen.MinigameScreens;
import com.pyding.trove.loot.LootManager;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = TroveOfWonders.MODID, bus = EventBusSubscriber.Bus.MOD)
public final class ModNetwork {
    @SubscribeEvent
    static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("2");
        registrar.playToClient(OpenGamePayload.TYPE, OpenGamePayload.STREAM_CODEC, (payload, context) -> MinigameScreens.open(payload));
        registrar.playToClient(SyncLootPayload.TYPE, SyncLootPayload.STREAM_CODEC, (payload, context) -> {
            LootManager.setClient(payload.loot());
            BulkItemHandler.syncedMultiplier = payload.bulkMultiplier();
        });
        registrar.playToServer(GameFinishedPayload.TYPE, GameFinishedPayload.STREAM_CODEC, (payload, context) -> {
            ServerPlayer player = (ServerPlayer) context.player();
            if (player.level().isLoaded(payload.pos()) && player.level().getBlockEntity(payload.pos()) instanceof TroveChestBlockEntity be) be.onScreenClosed(player, payload.again());
        });
    }

    private ModNetwork() {}
}
