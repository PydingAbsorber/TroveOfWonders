package com.pyding.trove.old;

import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.mc.BlockPos;
import com.pyding.trove.menu.TroveChestMenu;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public final class GuiHandler implements IGuiHandler {
    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (!(V.tile(world, new BlockPos(x, y, z)) instanceof TroveChestBlockEntity chest)) return null;
        chest.addViewer();
        return new TroveChestMenu(player.inventory, chest, true);
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return V.tile(world, new BlockPos(x, y, z)) instanceof TroveChestBlockEntity chest ? TroveOfWonders.proxy.screen(player, chest) : null;
    }
}
