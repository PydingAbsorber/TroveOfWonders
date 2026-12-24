package com.pyding.trove.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pyding.trove.block.ChestAnim;
import com.pyding.trove.block.TroveChestBlock;
import com.pyding.trove.block.TroveChestBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

public class TroveChestRenderer implements BlockEntityRenderer<TroveChestBlockEntity> {
    public TroveChestRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public void render(TroveChestBlockEntity be, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        ChestAnim anim = be.anim();
        ChestAnimations.Clip clip = ChestAnimations.get(be.chestType(), anim.key);
        float seconds = seconds(be, partialTick);
        if (!clip.loop() && seconds >= clip.length() && anim.next() != anim) {
            be.advanceAnim();
            anim = be.anim();
            seconds = seconds(be, partialTick);
        }
        ChestModels.render(be.chestType(), anim.key, seconds, be.getBlockState().getValue(TroveChestBlock.FACING), pose, buffers, light, overlay);
    }

    private static float seconds(TroveChestBlockEntity be, float partialTick) {
        long ticks = be.getLevel().getGameTime() - be.animStart();
        return ((be.anim().next() == be.anim() ? Math.floorMod(ticks, 3200L) : Math.max(0, ticks)) + partialTick) / 20F;
    }

    @Override
    public AABB getRenderBoundingBox(TroveChestBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1.5);
    }
}
