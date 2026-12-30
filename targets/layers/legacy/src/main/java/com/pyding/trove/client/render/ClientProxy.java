package com.pyding.trove.client.render;

import com.pyding.trove.block.BulkItemHandler;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.client.screen.MinigameScreens;
import com.pyding.trove.client.screen.TroveChestScreen;
import com.pyding.trove.loot.LootManager;
import com.pyding.trove.menu.TroveChestMenu;
import com.pyding.trove.network.OpenGamePayload;
import com.pyding.trove.network.StackCountsPayload;
import com.pyding.trove.network.SyncLootPayload;
import com.pyding.trove.old.VC;
import com.pyding.trove.shim.CustomPacketPayload;
import net.minecraft.entity.player.EntityPlayer;

public class ClientProxy extends ClientSetup {
    @Override
    public void receive(CustomPacketPayload message) {
        VC.onClient(() -> {
            if (message instanceof OpenGamePayload payload) {
                MinigameScreens.open(payload);
            } else if (message instanceof SyncLootPayload payload) {
                LootManager.setClient(payload.loot());
                BulkItemHandler.syncedMultiplier = payload.bulkMultiplier();
            } else if (message instanceof StackCountsPayload payload) {
                payload.apply(VC.player().openContainer);
            }
        });
    }

    @Override
    public Object screen(EntityPlayer player, TroveChestBlockEntity chest) {
        return new TroveChestScreen(new TroveChestMenu(player.inventory, chest, false));
    }
}
