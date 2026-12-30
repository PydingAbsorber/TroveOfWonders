package com.pyding.trove.item;

import com.pyding.trove.ChestType;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.block.TroveChestBlock;
import com.pyding.trove.old.V;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import java.util.List;

public class TroveKeyItem extends Item {
    public final ChestType type;

    public TroveKeyItem(ChestType type) {
        this.type = type;
        setUnlocalizedName(TroveOfWonders.MODID + "." + type.getSerializedName() + "_key");
        setTextureName(TroveOfWonders.MODID + ":" + type.getSerializedName() + "_key");
        setMaxStackSize(16);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.rare;
    }

    @Override
    public boolean doesSneakBypassUse(World world, int x, int y, int z, EntityPlayer player) {
        return world.getBlock(x, y, z) instanceof TroveChestBlock;
    }

    @Override
    public boolean onEntityItemUpdate(EntityItem entity) {
        V.protect(entity);
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings("unchecked")
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        TroveOfWonders.proxy.tooltip(lines, stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public FontRenderer getFontRenderer(ItemStack stack) {
        return (FontRenderer) TroveOfWonders.proxy.tooltipFont(stack);
    }
}
