package com.pyding.trove.network;

import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.mc.FriendlyByteBuf;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.shim.ByteBufCodecs;
import com.pyding.trove.shim.CustomPacketPayload;
import com.pyding.trove.shim.StreamCodec;
import net.minecraft.inventory.Container;

public record StackCountsPayload(int menu, int slot, ItemStack stack) implements CustomPacketPayload {
    public static final Type<StackCountsPayload> TYPE = new Type<>(TroveOfWonders.id("stack_count"));
    public static final StreamCodec<FriendlyByteBuf, StackCountsPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, StackCountsPayload::menu, ByteBufCodecs.VAR_INT, StackCountsPayload::slot, StreamCodec.ITEM, StackCountsPayload::stack, StackCountsPayload::new);

    public void apply(Container open) {
        if (open.windowId == menu && slot >= 0 && slot < open.inventorySlots.size()) open.inventorySlots.get(slot).putStack(stack.raw());
    }

    @Override
    public Type<StackCountsPayload> type() {
        return TYPE;
    }
}
