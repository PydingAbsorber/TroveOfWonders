package com.pyding.trove.network;

import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.shim.ByteBufCodecs;
import com.pyding.trove.shim.CustomPacketPayload;
import com.pyding.trove.shim.StreamCodec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

public record StackCountsPayload(int menu, int slot, ItemStack stack) implements CustomPacketPayload {
    public static final Type<StackCountsPayload> TYPE = new Type<>(TroveOfWonders.id("stack_count"));
    public static final StreamCodec<FriendlyByteBuf, StackCountsPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, StackCountsPayload::menu, ByteBufCodecs.VAR_INT, StackCountsPayload::slot, StreamCodec.ITEM, StackCountsPayload::stack, StackCountsPayload::new);

    public void apply(AbstractContainerMenu open) {
        if (open.containerId == menu && slot >= 0 && slot < open.slots.size()) open.slots.get(slot).set(stack);
    }

    @Override
    public Type<StackCountsPayload> type() {
        return TYPE;
    }
}
