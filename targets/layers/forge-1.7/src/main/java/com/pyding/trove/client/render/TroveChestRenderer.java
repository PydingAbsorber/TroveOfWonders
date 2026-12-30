package com.pyding.trove.client.render;

import com.pyding.trove.block.ChestAnim;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.mc.MultiBufferSource;
import com.pyding.trove.mc.OverlayTexture;
import com.pyding.trove.mc.PoseStack;
import com.pyding.trove.shim.RenderSystem;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

public class TroveChestRenderer extends TileEntitySpecialRenderer {
    private final MultiBufferSource.BufferSource buffers = new MultiBufferSource.BufferSource();

    @Override
    public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float partialTick) {
        TroveChestBlockEntity chest = (TroveChestBlockEntity) tile;
        ChestAnim anim = chest.anim();
        ChestAnimations.Clip clip = ChestAnimations.get(chest.chestType(), anim.key);
        float seconds = seconds(chest, partialTick);
        if (!clip.loop() && seconds >= clip.length() && anim.next() != anim) {
            chest.advanceAnim();
            anim = chest.anim();
            seconds = seconds(chest, partialTick);
        }
        PoseStack pose = new PoseStack();
        pose.translate(x, y, z);
        RenderSystem.levelLights();
        ChestModels.render(chest.chestType(), anim.key, seconds, chest.facing(), pose, buffers, 0xF000F0, OverlayTexture.NO_OVERLAY);
        buffers.endBatch();
        RenderHelper.enableStandardItemLighting();
    }

    private static float seconds(TroveChestBlockEntity chest, float partialTick) {
        long ticks = chest.level().getTotalWorldTime() - chest.animStart();
        return ((chest.anim().next() == chest.anim() ? Math.floorMod(ticks, 3200L) : Math.max(0, ticks)) + partialTick) / 20F;
    }
}
