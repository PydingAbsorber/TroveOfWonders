package com.pyding.trove.network;

import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.client.render.ClientSetup;
import com.pyding.trove.shim.CustomPacketPayload;
import com.pyding.trove.shim.StreamCodec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.BiConsumer;

public final class ModNetwork {
    private static final String VERSION = "2";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(TroveOfWonders.id("main"), () -> VERSION, VERSION::equals, VERSION::equals);
    private static int next;

    public static void register() {
        toClient(OpenGamePayload.class, OpenGamePayload.STREAM_CODEC);
        toClient(SyncLootPayload.class, SyncLootPayload.STREAM_CODEC);
        toClient(StackCountsPayload.class, StackCountsPayload.STREAM_CODEC);
        add(GameFinishedPayload.class, GameFinishedPayload.STREAM_CODEC, NetworkDirection.PLAY_TO_SERVER, (payload, player) -> {
            if (player.level().isLoaded(payload.pos()) && player.level().getBlockEntity(payload.pos()) instanceof TroveChestBlockEntity be) be.onScreenClosed(player, payload.again());
        });
    }

    private static <T extends CustomPacketPayload> void toClient(Class<T> type, StreamCodec<? extends FriendlyByteBuf, T> codec) {
        add(type, codec, NetworkDirection.PLAY_TO_CLIENT, (payload, player) -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientSetup.receive(payload)));
    }

    private static <T extends CustomPacketPayload> void add(Class<T> type, StreamCodec<? extends FriendlyByteBuf, T> codec, NetworkDirection direction, BiConsumer<T, ServerPlayer> handler) {
        CHANNEL.registerMessage(next++, type, (payload, buf) -> codec.encode(buf, payload), codec::decode, (payload, context) -> {
            context.get().enqueueWork(() -> handler.accept(payload, context.get().getSender()));
            context.get().setPacketHandled(true);
        }, Optional.of(direction));
    }

    public static void send(ServerPlayer player, CustomPacketPayload payload) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        CHANNEL.sendToServer(payload);
    }

    private ModNetwork() {}
}
