package com.pyding.trove.item;

import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.block.TroveChestBlock;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class TroveChestItem extends BlockItem {
    public final ChestType type;

    public TroveChestItem(Block block, ChestType type, Properties properties) {
        super(block, properties);
        this.type = type;
    }

    public static boolean isSealed(ItemStack stack) {
        return Boolean.TRUE.equals(stack.get(ModRegistry.SEALED.get()));
    }

    @Nullable
    @Override
    protected BlockState getPlacementState(BlockPlaceContext context) {
        BlockState state = super.getPlacementState(context);
        return state == null ? null : state.setValue(TroveChestBlock.SEALED, isSealed(context.getItemInHand()));
    }

    @Override
    public Component getName(ItemStack stack) {
        return isSealed(stack) ? Component.translatable("item.trove_of_wonders.sealed", super.getName(stack)) : super.getName(stack);
    }
}
