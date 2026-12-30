package com.pyding.trove.client.render;

import com.pyding.trove.item.TroveChestItem;
import com.pyding.trove.mc.Direction;
import com.pyding.trove.mc.MultiBufferSource;
import com.pyding.trove.mc.OverlayTexture;
import com.pyding.trove.mc.PoseStack;
import com.pyding.trove.shim.RenderSystem;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.item.ItemStack;

public class TroveItemRenderer extends TileEntityItemStackRenderer {
    @Override
    public void renderByItem(ItemStack stack, float partialTick) {
        if (!(stack.getItem() instanceof TroveChestItem item)) return;
        RenderSystem.levelLights();
        MultiBufferSource.BufferSource buffers = new MultiBufferSource.BufferSource();
        ChestModels.render(item.type, "idle_closed", 0, Direction.SOUTH, new PoseStack(), buffers, 0xF000F0, OverlayTexture.NO_OVERLAY);
        buffers.endBatch();
        RenderHelper.enableStandardItemLighting();
    }
}
