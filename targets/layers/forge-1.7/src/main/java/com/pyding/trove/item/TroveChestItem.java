package com.pyding.trove.item;

import com.pyding.trove.ChestType;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.block.TroveChestBlock;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.old.V;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.IIcon;

import java.util.List;

public class TroveChestItem extends ItemBlock {
    public final ChestType type;

    public TroveChestItem(Block block) {
        super(block);
        this.type = ((TroveChestBlock) block).type;
    }

    public static boolean isSealed(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean("Sealed");
    }

    @Override
    public EnumRarity getRarity(net.minecraft.item.ItemStack stack) {
        return EnumRarity.epic;
    }

    @Override
    public String getItemStackDisplayName(net.minecraft.item.ItemStack stack) {
        String name = super.getItemStackDisplayName(stack);
        return isSealed(ItemStack.of(stack)) ? V.translate("item.trove_of_wonders.sealed").replace("%s", name) : name;
    }

    @Override
    public boolean onEntityItemUpdate(EntityItem entity) {
        V.protect(entity);
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getSpriteNumber() {
        return 1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister icons) {
        itemIcon = icons.registerIcon(TroveOfWonders.MODID + ":" + type.getSerializedName() + "_chest");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return itemIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings("unchecked")
    public void addInformation(net.minecraft.item.ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        TroveOfWonders.proxy.tooltip(lines, stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public FontRenderer getFontRenderer(net.minecraft.item.ItemStack stack) {
        return (FontRenderer) TroveOfWonders.proxy.tooltipFont(stack);
    }
}
