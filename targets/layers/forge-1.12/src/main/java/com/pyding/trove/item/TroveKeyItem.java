package com.pyding.trove.item;

import com.pyding.trove.ChestType;
import com.pyding.trove.TroveOfWonders;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

public class TroveKeyItem extends Item {
    public final ChestType type;

    public TroveKeyItem(ChestType type) {
        this.type = type;
        String name = type.getSerializedName() + "_key";
        setRegistryName(TroveOfWonders.id(name));
        setTranslationKey(TroveOfWonders.MODID + "." + name);
        setMaxStackSize(16);
    }

    @Override
    @SuppressWarnings("deprecation")
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.RARE;
    }

    @Override
    public boolean doesSneakBypassUse(ItemStack stack, IBlockAccess world, BlockPos pos, EntityPlayer player) {
        return world.getBlockState(pos).getBlock() instanceof com.pyding.trove.block.TroveChestBlock;
    }

    @Override
    public boolean onEntityItemUpdate(EntityItem entity) {
        if (!entity.getIsInvulnerable()) entity.setEntityInvulnerable(true);
        return false;
    }
}
