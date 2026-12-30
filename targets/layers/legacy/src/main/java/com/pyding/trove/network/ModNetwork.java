package com.pyding.trove.network;

import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.mc.FriendlyByteBuf;
import com.pyding.trove.old.V;
import com.pyding.trove.shim.CustomPacketPayload;
import com.pyding.trove.shim.StreamCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

import java.util.List;

public final class ModNetwork {
    private static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("trove_of_wonders");
    private static final List<StreamCodec<?, ? extends CustomPacketPayload>> CODECS = List.of(OpenGamePayload.STREAM_CODEC, SyncLootPayload.STREAM_CODEC, StackCountsPayload.STREAM_CODEC, GameFinishedPayload.STREAM_CODEC);

    public static class Message implements IMessage {
        private CustomPacketPayload payload;

        public Message() {}

        Message(CustomPacketPayload payload) {
            this.payload = payload;
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeByte(payload instanceof OpenGamePayload ? 0 : payload instanceof SyncLootPayload ? 1 : payload instanceof StackCountsPayload ? 2 : 3);
            payload.write(new FriendlyByteBuf(buf));
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            payload = CODECS.get(Math.floorMod(buf.readByte(), CODECS.size())).decode(new FriendlyByteBuf(buf));
        }
    }

    public static class Handler implements IMessageHandler<Message, IMessage> {
        @Override
        public IMessage onMessage(Message message, MessageContext context) {
            if (context.side == Side.CLIENT) {
                TroveOfWonders.proxy.receive(message.payload);
                return null;
            }
            EntityPlayerMP player = context.getServerHandler().player;
            V.onServer(player, () -> {
                if (message.payload instanceof GameFinishedPayload done && V.loaded(V.world(player), done.pos())
                        && V.tile(V.world(player), done.pos()) instanceof TroveChestBlockEntity chest) chest.onScreenClosed(player, done.again());
            });
            return null;
        }
    }

    public static void register() {
        CHANNEL.registerMessage(Handler.class, Message.class, 0, Side.CLIENT);
        CHANNEL.registerMessage(Handler.class, Message.class, 1, Side.SERVER);
    }

    public static void send(EntityPlayerMP player, CustomPacketPayload payload) {
        CHANNEL.sendTo(new Message(payload), player);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        CHANNEL.sendToServer(new Message(payload));
    }

    private ModNetwork() {}
}
