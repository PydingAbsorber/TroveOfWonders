package com.pyding.trove.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pyding.trove.item.TroveChestItem;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

public class TroveItemRenderer extends BlockEntityWithoutLevelRenderer {
    @Override
    public void renderByItem(ItemStack stack, ItemTransforms.TransformType context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (stack.getItem() instanceof TroveChestItem item) ChestModels.render(item.type, "idle_closed", 0, Direction.SOUTH, pose, buffers, light, overlay);
    }
}
