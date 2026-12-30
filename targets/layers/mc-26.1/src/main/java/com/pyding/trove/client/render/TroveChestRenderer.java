package com.pyding.trove.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pyding.trove.ChestType;
import com.pyding.trove.block.ChestAnim;
import com.pyding.trove.block.TroveChestBlock;
import com.pyding.trove.block.TroveChestBlockEntity;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class TroveChestRenderer implements BlockEntityRenderer<TroveChestBlockEntity, TroveChestRenderer.State> {
    public static final class State extends BlockEntityRenderState {
        private ChestType type;
        private String animation;
        private float seconds;
        private Direction facing;
    }

    public TroveChestRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(TroveChestBlockEntity be, State state, float partialTick, Vec3 camera, @Nullable ModelFeatureRenderer.CrumblingOverlay breaking) {
        BlockEntityRenderState.extractBase(be, state, breaking);
        ChestAnim anim = be.anim();
        ChestAnimations.Clip clip = ChestAnimations.get(be.chestType(), anim.key);
        float seconds = seconds(be, partialTick);
        if (!clip.loop() && seconds >= clip.length() && anim.next() != anim) {
            be.advanceAnim();
            anim = be.anim();
            seconds = seconds(be, partialTick);
        }
        state.type = be.chestType();
        state.animation = anim.key;
        state.seconds = seconds;
        state.facing = be.getBlockState().getValue(TroveChestBlock.FACING);
    }

    @Override
    public void submit(State state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        ChestModels.submit(state.type, state.animation, state.seconds, state.facing, pose, collector, state.lightCoords, OverlayTexture.NO_OVERLAY);
    }

    private static float seconds(TroveChestBlockEntity be, float partialTick) {
        long ticks = be.getLevel().getGameTime() - be.animStart();
        return ((be.anim().next() == be.anim() ? Math.floorMod(ticks, 3200L) : Math.max(0, ticks)) + partialTick) / 20F;
    }

    public AABB getRenderBoundingBox(TroveChestBlockEntity be) {
        return new AABB(be.getBlockPos()).inflate(1.5);
    }
}
