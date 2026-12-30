package com.pyding.trove.item;

import com.pyding.trove.ChestType;
import com.pyding.trove.block.TroveChestBlock;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.old.V;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemBlock;

public class TroveChestItem extends ItemBlock {
    public final ChestType type;

    public TroveChestItem(TroveChestBlock block) {
        super(block);
        this.type = block.type;
        setRegistryName(block.getRegistryName());
    }

    public static boolean isSealed(ItemStack stack) {
        return stack.hasTag() && stack.getTag().getBoolean("Sealed");
    }

    @Override
    @SuppressWarnings("deprecation")
    public EnumRarity getRarity(net.minecraft.item.ItemStack stack) {
        return EnumRarity.EPIC;
    }

    @Override
    public String getItemStackDisplayName(net.minecraft.item.ItemStack stack) {
        String name = super.getItemStackDisplayName(stack);
        return isSealed(ItemStack.of(stack)) ? V.translate("item.trove_of_wonders.sealed").replace("%s", name) : name;
    }

    @Override
    public boolean onEntityItemUpdate(EntityItem entity) {
        if (!entity.getIsInvulnerable()) entity.setEntityInvulnerable(true);
        return false;
    }
}
