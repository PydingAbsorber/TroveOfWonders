package com.pyding.trove.network;

import com.pyding.trove.ChestType;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.game.BoardData;
import com.pyding.trove.loot.Reward;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record OpenGamePayload(BlockPos pos, ChestType chest, long seed, List<Reward> items, int value,
                              Optional<BoardData> board, Optional<BoardData> newBoard, int roll) implements CustomPacketPayload {
    public static final Type<OpenGamePayload> TYPE = new Type<>(TroveOfWonders.id("open_game"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenGamePayload> STREAM_CODEC = StreamCodec.of(OpenGamePayload::write, OpenGamePayload::read);

    private static final StreamCodec<RegistryFriendlyByteBuf, List<Reward>> ITEMS = Reward.STREAM_CODEC.apply(ByteBufCodecs.collection(ArrayList::new));
    private static final StreamCodec<RegistryFriendlyByteBuf, Optional<BoardData>> BOARD = ByteBufCodecs.optional(BoardData.STREAM_CODEC);

    private static void write(RegistryFriendlyByteBuf buf, OpenGamePayload p) {
        buf.writeBlockPos(p.pos);
        ChestType.STREAM_CODEC.encode(buf, p.chest);
        buf.writeLong(p.seed);
        ITEMS.encode(buf, p.items);
        buf.writeVarInt(p.value);
        BOARD.encode(buf, p.board);
        BOARD.encode(buf, p.newBoard);
        buf.writeVarInt(p.roll);
    }

    private static OpenGamePayload read(RegistryFriendlyByteBuf buf) {
        return new OpenGamePayload(buf.readBlockPos(), ChestType.STREAM_CODEC.decode(buf), buf.readLong(), ITEMS.decode(buf), buf.readVarInt(),
                BOARD.decode(buf), BOARD.decode(buf), buf.readVarInt());
    }

    @Override
    public Type<OpenGamePayload> type() {
        return TYPE;
    }
}
