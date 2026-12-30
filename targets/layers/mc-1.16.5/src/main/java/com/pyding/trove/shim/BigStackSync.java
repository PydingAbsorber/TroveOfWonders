package com.pyding.trove.shim;

import com.pyding.trove.Platform;
import com.pyding.trove.network.StackCountsPayload;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerListener;
import net.minecraft.world.item.ItemStack;

public record BigStackSync(ContainerListener vanilla, ServerPlayer player) implements ContainerListener {
    private static final int BYTE_LIMIT = 127;

    private static void send(ServerPlayer player, AbstractContainerMenu menu, int slot, ItemStack stack) {
        if (stack.getCount() > BYTE_LIMIT) Platform.send(player, new StackCountsPayload(menu.containerId, slot, stack.copy()));
    }

    public static void sendAll(ServerPlayer player, AbstractContainerMenu menu) {
        for (int i = 0; i < menu.slots.size(); i++) send(player, menu, i, menu.slots.get(i).getItem());
    }

    @Override
    public void refreshContainer(AbstractContainerMenu menu, NonNullList<ItemStack> stacks) {
        vanilla.refreshContainer(menu, stacks);
        sendAll(player, menu);
    }

    @Override
    public void slotChanged(AbstractContainerMenu menu, int slot, ItemStack stack) {
        vanilla.slotChanged(menu, slot, stack);
        send(player, menu, slot, stack);
    }

    @Override
    public void setContainerData(AbstractContainerMenu menu, int index, int value) {
        vanilla.setContainerData(menu, index, value);
    }
}
