package com.pyding.trove.old;

import com.pyding.trove.shim.CustomPacketPayload;
import net.minecraft.entity.player.EntityPlayer;

public class Proxy {
    public void preInit() {}

    public void init() {}

    public void receive(CustomPacketPayload payload) {}

    public Object screen(EntityPlayer player, com.pyding.trove.block.TroveChestBlockEntity chest) {
        return null;
    }

    public void tooltip(java.util.List<String> lines, net.minecraft.item.ItemStack stack) {}

    public Object tooltipFont(net.minecraft.item.ItemStack stack) {
        return null;
    }
}
