package com.pyding.trove.network;

import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.client.render.Hud;
import com.pyding.trove.mc.FriendlyByteBuf;
import com.pyding.trove.shim.CustomPacketPayload;
import com.pyding.trove.shim.StreamCodec;

public record HudPayload(String json, float progress) implements CustomPacketPayload {
    public static final float ACTION_BAR = 2;
    public static final Type<HudPayload> TYPE = new Type<>(TroveOfWonders.id("hud"));
    public static final StreamCodec<FriendlyByteBuf, HudPayload> STREAM_CODEC = StreamCodec.of((buf, value) -> {
        buf.writeUtf(value.json);
        buf.writeFloat(value.progress);
    }, buf -> new HudPayload(buf.readUtf(), buf.readFloat()));

    public void show() {
        Hud.show(this);
    }

    @Override
    public Type<HudPayload> type() {
        return TYPE;
    }
}
