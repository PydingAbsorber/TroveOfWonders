package com.pyding.trove.shim;

import net.minecraft.network.FriendlyByteBuf;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

public final class ByteBufCodecs {
    public static final StreamCodec<FriendlyByteBuf, Boolean> BOOL = StreamCodec.of(FriendlyByteBuf::writeBoolean, FriendlyByteBuf::readBoolean);
    public static final StreamCodec<FriendlyByteBuf, Integer> VAR_INT = StreamCodec.of(FriendlyByteBuf::writeVarInt, FriendlyByteBuf::readVarInt);
    public static final StreamCodec<FriendlyByteBuf, Float> FLOAT = StreamCodec.of(FriendlyByteBuf::writeFloat, FriendlyByteBuf::readFloat);

    public static <T> StreamCodec<FriendlyByteBuf, T> idMapper(IntFunction<T> byId, ToIntFunction<T> toId) {
        return StreamCodec.of((buf, value) -> buf.writeVarInt(toId.applyAsInt(value)), buf -> byId.apply(buf.readVarInt()));
    }

    public static <B extends FriendlyByteBuf, V, C extends Collection<V>> StreamCodec.Operation<B, V, C> collection(IntFunction<C> factory) {
        return codec -> StreamCodec.of((buf, values) -> {
            buf.writeVarInt(values.size());
            for (V value : values) codec.encode(buf, value);
        }, buf -> {
            int size = buf.readVarInt();
            C values = factory.apply(Math.min(size, 4096));
            for (int i = 0; i < size; i++) values.add(codec.decode(buf));
            return values;
        });
    }

    public static <B extends FriendlyByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(IntFunction<? extends M> factory, StreamCodec<?, K> keys, StreamCodec<?, V> values) {
        return StreamCodec.of((buf, map) -> {
            buf.writeVarInt(map.size());
            map.forEach((key, value) -> {
                keys.encode(buf, key);
                values.encode(buf, value);
            });
        }, buf -> {
            int size = buf.readVarInt();
            M map = factory.apply(Math.min(size, 4096));
            for (int i = 0; i < size; i++) {
                K key = keys.decode(buf);
                map.put(key, values.decode(buf));
            }
            return map;
        });
    }

    public static <B extends FriendlyByteBuf, V> StreamCodec<B, Optional<V>> optional(StreamCodec<?, V> codec) {
        return StreamCodec.of((buf, value) -> {
            buf.writeBoolean(value.isPresent());
            value.ifPresent(v -> codec.encode(buf, v));
        }, buf -> buf.readBoolean() ? Optional.of(codec.decode(buf)) : Optional.empty());
    }

    private ByteBufCodecs() {}
}
