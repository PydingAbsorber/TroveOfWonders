package com.pyding.trove.shim;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

public interface StreamCodec<B extends FriendlyByteBuf, V> {
    StreamCodec<FriendlyByteBuf, BlockPos> POS = of(FriendlyByteBuf::writeBlockPos, FriendlyByteBuf::readBlockPos);
    StreamCodec<FriendlyByteBuf, ItemStack> ITEM = of((buf, stack) -> {
        buf.writeVarInt(stack.getCount());
        CompoundTag tag = null;
        if (!stack.isEmpty()) {
            ItemStack one = stack.copy();
            one.setCount(1);
            tag = one.save(new CompoundTag());
        }
        buf.writeNbt(tag);
    }, buf -> {
        int count = buf.readVarInt();
        CompoundTag tag = buf.readNbt();
        if (count <= 0 || tag == null) return ItemStack.EMPTY;
        ItemStack stack = ItemStack.of(tag);
        stack.setCount(count);
        return stack;
    });

    void encode(FriendlyByteBuf buf, V value);

    V decode(FriendlyByteBuf buf);

    interface Operation<B extends FriendlyByteBuf, S, T> {
        StreamCodec<B, T> apply(StreamCodec<B, S> codec);
    }

    interface F3<A, B, C, R> {
        R apply(A a, B b, C c);
    }

    interface F5<A, B, C, D, E, R> {
        R apply(A a, B b, C c, D d, E e);
    }

    default <O> StreamCodec<B, O> apply(Operation<B, V, O> operation) {
        return operation.apply(this);
    }

    default <O> StreamCodec<B, O> map(Function<V, O> to, Function<O, V> from) {
        return of((buf, value) -> encode(buf, from.apply(value)), buf -> to.apply(decode(buf)));
    }

    static <B extends FriendlyByteBuf, V> StreamCodec<B, V> of(BiConsumer<FriendlyByteBuf, V> writer, Function<FriendlyByteBuf, V> reader) {
        return new StreamCodec<>() {
            @Override
            public void encode(FriendlyByteBuf buf, V value) {
                writer.accept(buf, value);
            }

            @Override
            public V decode(FriendlyByteBuf buf) {
                return reader.apply(buf);
            }
        };
    }

    static <X extends FriendlyByteBuf, R, A, B> StreamCodec<X, R> composite(StreamCodec<?, A> a, Function<R, A> ga, StreamCodec<?, B> b, Function<R, B> gb, BiFunction<A, B, R> build) {
        return of((buf, value) -> {
            a.encode(buf, ga.apply(value));
            b.encode(buf, gb.apply(value));
        }, buf -> build.apply(a.decode(buf), b.decode(buf)));
    }

    static <X extends FriendlyByteBuf, R, A, B, C> StreamCodec<X, R> composite(StreamCodec<?, A> a, Function<R, A> ga, StreamCodec<?, B> b, Function<R, B> gb,
                                                                                StreamCodec<?, C> c, Function<R, C> gc, F3<A, B, C, R> build) {
        return of((buf, value) -> {
            a.encode(buf, ga.apply(value));
            b.encode(buf, gb.apply(value));
            c.encode(buf, gc.apply(value));
        }, buf -> build.apply(a.decode(buf), b.decode(buf), c.decode(buf)));
    }

    static <X extends FriendlyByteBuf, R, A, B, C, D, E> StreamCodec<X, R> composite(StreamCodec<?, A> a, Function<R, A> ga, StreamCodec<?, B> b, Function<R, B> gb,
                                                                                      StreamCodec<?, C> c, Function<R, C> gc, StreamCodec<?, D> d, Function<R, D> gd,
                                                                                      StreamCodec<?, E> e, Function<R, E> ge, F5<A, B, C, D, E, R> build) {
        return of((buf, value) -> {
            a.encode(buf, ga.apply(value));
            b.encode(buf, gb.apply(value));
            c.encode(buf, gc.apply(value));
            d.encode(buf, gd.apply(value));
            e.encode(buf, ge.apply(value));
        }, buf -> build.apply(a.decode(buf), b.decode(buf), c.decode(buf), d.decode(buf), e.decode(buf)));
    }
}
