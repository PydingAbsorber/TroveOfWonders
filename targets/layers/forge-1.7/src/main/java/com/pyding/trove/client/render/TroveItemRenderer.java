package com.pyding.trove.client.render;

import com.pyding.trove.item.TroveChestItem;
import com.pyding.trove.mc.Direction;
import com.pyding.trove.mc.MultiBufferSource;
import com.pyding.trove.mc.OverlayTexture;
import com.pyding.trove.mc.PoseStack;
import com.pyding.trove.shim.RenderSystem;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;

public class TroveItemRenderer implements IItemRenderer {
    private final MultiBufferSource.BufferSource buffers = new MultiBufferSource.BufferSource();

    @Override
    public boolean handleRenderType(ItemStack stack, ItemRenderType type) {
        return type == ItemRenderType.ENTITY || type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack stack, ItemRendererHelper helper) {
        return true;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        if (!(stack.getItem() instanceof TroveChestItem item)) return;
        RenderSystem.levelLights();
        PoseStack pose = new PoseStack();
        if (type == ItemRenderType.ENTITY) pose.translate(-0.5, -0.5, -0.5);
        ChestModels.render(item.type, "idle_closed", 0, type == ItemRenderType.EQUIPPED_FIRST_PERSON ? Direction.WEST : Direction.SOUTH, pose, buffers, 0xF000F0, OverlayTexture.NO_OVERLAY);
        buffers.endBatch();
        RenderHelper.enableStandardItemLighting();
    }
}
