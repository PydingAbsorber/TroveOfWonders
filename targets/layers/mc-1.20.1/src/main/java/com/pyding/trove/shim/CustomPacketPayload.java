package com.pyding.trove.shim;

import com.pyding.trove.network.GameFinishedPayload;
import com.pyding.trove.network.OpenGamePayload;
import com.pyding.trove.network.StackCountsPayload;
import com.pyding.trove.network.SyncLootPayload;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public interface CustomPacketPayload {
    record Type<T>(ResourceLocation id) {}

    Type<? extends CustomPacketPayload> type();

    default void write(FriendlyByteBuf buf) {
        if (this instanceof OpenGamePayload p) OpenGamePayload.STREAM_CODEC.encode(buf, p);
        else if (this instanceof SyncLootPayload p) SyncLootPayload.STREAM_CODEC.encode(buf, p);
        else if (this instanceof GameFinishedPayload p) GameFinishedPayload.STREAM_CODEC.encode(buf, p);
        else if (this instanceof StackCountsPayload p) StackCountsPayload.STREAM_CODEC.encode(buf, p);
        else throw new IllegalArgumentException(type().toString());
    }
}
