package com.pyding.trove.shim;

import com.pyding.trove.Platform;
import com.pyding.trove.network.StackCountsPayload;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerSynchronizer;
import net.minecraft.world.item.ItemStack;

public record BigStackSync(ContainerSynchronizer vanilla, ServerPlayer player) implements ContainerSynchronizer {
    private static final int BYTE_LIMIT = 127;

    private void send(AbstractContainerMenu menu, int slot, ItemStack stack) {
        if (stack.getCount() > BYTE_LIMIT) Platform.send(player, new StackCountsPayload(menu.containerId, slot, stack.copy()));
    }

    @Override
    public void sendInitialData(AbstractContainerMenu menu, NonNullList<ItemStack> stacks, ItemStack carried, int[] data) {
        vanilla.sendInitialData(menu, stacks, carried, data);
        for (int i = 0; i < stacks.size(); i++) send(menu, i, stacks.get(i));
    }

    @Override
    public void sendSlotChange(AbstractContainerMenu menu, int slot, ItemStack stack) {
        vanilla.sendSlotChange(menu, slot, stack);
        send(menu, slot, stack);
    }

    @Override
    public void sendCarriedChange(AbstractContainerMenu menu, ItemStack stack) {
        vanilla.sendCarriedChange(menu, stack);
    }

    @Override
    public void sendDataChange(AbstractContainerMenu menu, int index, int value) {
        vanilla.sendDataChange(menu, index, value);
    }
}
