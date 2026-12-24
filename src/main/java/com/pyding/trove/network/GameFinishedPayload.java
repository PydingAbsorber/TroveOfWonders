package com.pyding.trove.network;

import com.pyding.trove.TroveOfWonders;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import io.netty.buffer.ByteBuf;

public record GameFinishedPayload(BlockPos pos, boolean again) implements CustomPacketPayload {
    public static final Type<GameFinishedPayload> TYPE = new Type<>(TroveOfWonders.id("game_finished"));
    public static final StreamCodec<ByteBuf, GameFinishedPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, GameFinishedPayload::pos, ByteBufCodecs.BOOL, GameFinishedPayload::again, GameFinishedPayload::new);

    @Override
    public Type<GameFinishedPayload> type() {
        return TYPE;
    }
}
