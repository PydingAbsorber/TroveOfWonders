package com.pyding.trove.client.screen;

import com.pyding.trove.mc.Mth;
import com.pyding.trove.mc.MultiBufferSource;
import com.pyding.trove.mc.OverlayTexture;
import com.pyding.trove.mc.PoseStack;
import com.pyding.trove.mc.RenderType;
import com.pyding.trove.mc.VertexConsumer;
import com.pyding.trove.old.VC;
import com.pyding.trove.shim.GuiGraphics;
import com.pyding.trove.shim.Maths;
import com.pyding.trove.shim.Poses;
import com.pyding.trove.shim.math.Matrix4f;
import com.pyding.trove.shim.math.Vector3f;
import com.pyding.trove.shim.model.CubeDeformation;
import com.pyding.trove.shim.model.CubeListBuilder;
import com.pyding.trove.shim.model.LayerDefinition;
import com.pyding.trove.shim.model.MeshDefinition;
import com.pyding.trove.shim.model.ModelPart;
import com.pyding.trove.shim.model.PartDefinition;
import com.pyding.trove.shim.model.PartPose;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

final class ArenaCrowd {
    private static final float SEAT = 0.6F, LEGS = 0.95F, GOLEM_SIZE = 0.85F, HEAD_TURN = 50, CLEARANCE = 3.2F;
    private static final ResourceLocation GOLEM = new ResourceLocation("textures/entity/iron_golem.png");

    private static final class Spectator {
        final ResourceLocation skin;
        final boolean golem;
        final float x, y, z, yaw, phase, size;
        float standing;

        Spectator(ResourceLocation skin, boolean golem, float angle, float radius, float y, float phase, float size) {
            this.skin = skin;
            this.golem = golem;
            this.x = Mth.sin(angle) * radius;
            this.y = y;
            this.z = Mth.cos(angle) * radius;
            this.yaw = Mth.wrapDegrees(-(angle + Maths.PI) * Maths.RAD_TO_DEG);
            this.phase = phase;
            this.size = size;
        }
    }

    private final List<Spectator> spectators = new ArrayList<>();
    private final ModelPart person = person(), golem = golem();
    private float last = -1;

    ArenaCrowd() {
        Random random = new Random(42);
        for (int tier = 0; tier < ArenaLayout.TIERS; tier++) {
            int seats = 17 + tier * 2;
            for (int i = 0; i < seats; i++) {
                float angle = Maths.PI + Maths.TWO_PI * (i + 0.5F + (random.nextFloat() - 0.5F) * 0.45F) / seats;
                if (random.nextInt(5) < 2 || !ArenaLayout.isSeat(tier, angle)) continue;
                spectators.add(new Spectator(VC.CROWD[random.nextInt(VC.CROWD.length)], false, angle, ArenaLayout.WALL + 0.35F + ArenaLayout.TIER * (tier + 0.72F),
                        ArenaLayout.STANDS + ArenaLayout.RISE * tier, random.nextFloat(), 1));
            }
        }
        for (float angle : ArenaLayout.RAVAGERS) spectators.add(new Spectator(GOLEM, true, angle, ArenaLayout.RAVAGER_RADIUS, ArenaLayout.RAVAGER_Y, random.nextFloat(), GOLEM_SIZE));
    }

    private static ModelPart person() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -10, -4, 8, 10, 8).texOffs(24, 0).addBox(-1, -3, -6, 2, 4, 2), PartPose.ZERO);
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 20).addBox(-4, 0, -3, 8, 12, 6).texOffs(0, 38).addBox(-4, 0, -3, 8, 18, 6, new CubeDeformation(0.5F)), PartPose.ZERO);
        root.addOrReplaceChild("crossed", CubeListBuilder.create().texOffs(44, 22).addBox(-8, -2, -2, 4, 8, 4).texOffs(44, 22).mirror().addBox(4, -2, -2, 4, 8, 4).mirror(false)
                .texOffs(40, 38).addBox(-4, 2, -2, 8, 4, 4), PartPose.offsetAndRotation(0, 3, -1, -0.75F, 0, 0));
        int v = VC.CROWD_ARMS ? 46 : 22, u = VC.CROWD_ARMS ? 40 : 44, length = VC.CROWD_ARMS ? 12 : 8;
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(u, v).addBox(-3, -2, -2, 4, length, 4), PartPose.offset(-5, 2, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(u, v).mirror().addBox(-1, -2, -2, 4, length, 4), PartPose.offset(5, 2, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, 22).addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(-2, 12, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(0, 22).mirror().addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(2, 12, 0));
        return LayerDefinition.create(mesh, 64, 64).bakeRoot();
    }

    private static ModelPart golem() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -12, -5.5F, 8, 10, 8).texOffs(24, 0).addBox(-1, -5, -7.5F, 2, 4, 2), PartPose.offset(0, -7, -2));
        root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 40).addBox(-9, -2, -6, 18, 12, 11).texOffs(0, 70).addBox(-4.5F, 10, -3, 9, 5, 6, new CubeDeformation(0.5F)), PartPose.offset(0, -7, 0));
        root.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(60, 21).addBox(-13, -2.5F, -3, 4, 30, 6), PartPose.offset(0, -7, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(60, 58).addBox(9, -2.5F, -3, 4, 30, 6), PartPose.offset(0, -7, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(37, 0).addBox(-3.5F, -3, -3, 6, 16, 5), PartPose.offset(-4, 11, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(60, 0).mirror().addBox(-3.5F, -3, -3, 6, 16, 5), PartPose.offset(5, 11, 0));
        return LayerDefinition.create(mesh, 128, 128).bakeRoot();
    }

    void render(MultiBufferSource buffers, Matrix4f view, Vector3f eye, Vector3f focus, float time, float excitement) {
        float dt = last < 0 ? 0 : Mth.clamp(time - last, 0, 0.25F);
        last = time;
        Vector3f point = new Vector3f();
        for (Spectator s : spectators) {
            boolean cheering = excitement > 0.3F + 0.6F * s.phase;
            if (!s.golem) s.standing = Mth.clamp(s.standing + (cheering && s.phase < 0.55F ? 5 : -4) * dt, 0, 1);
            if (view.transformPosition(s.x, s.y + 1, s.z, point).z > 1.5F || blocks(s, point, eye, eye.distance(focus))) continue;
            render(s, buffers, view, focus, time, cheering);
        }
    }

    private static boolean blocks(Spectator s, Vector3f inView, Vector3f eye, float reach) {
        float above = eye.y - Mth.clamp(eye.y, s.y, s.y + 2);
        if (Mth.sqrt(Mth.square(eye.x - s.x) + above * above + Mth.square(eye.z - s.z)) < CLEARANCE) return true;
        return -inView.z < reach - 1 && Math.abs(inView.x) < 1.8F && inView.y > -1.6F;
    }

    private void render(Spectator s, MultiBufferSource buffers, Matrix4f view, Vector3f focus, float time, boolean cheering) {
        float dx = focus.x - s.x, dz = focus.z - s.z, wave = time * 7 + s.phase * 9;
        float look = (float) (Mth.atan2(-dx, dz) * Maths.RAD_TO_DEG) + 6 * Mth.sin(time * 0.8F + s.phase * 20);
        float pitch = (float) Mth.atan2(s.y + 1 - focus.y, Mth.sqrt(dx * dx + dz * dz));
        ModelPart model = s.golem ? golem : person, head = model.getChild("head"), right = model.getChild("right_arm"), left = model.getChild("left_arm");
        head.yRot = Mth.clamp(Mth.wrapDegrees(look - s.yaw), -HEAD_TURN, HEAD_TURN) * Maths.DEG_TO_RAD;
        head.xRot = pitch;
        float hop = 0, sit = 0;
        if (s.golem) {
            right.xRot = cheering ? -2.2F + 0.4F * Mth.sin(wave) : 0;
            left.xRot = cheering ? -2.2F - 0.4F * Mth.sin(wave) : 0;
        } else {
            boolean seated = s.standing < 0.5F;
            hop = cheering ? 0.16F * Math.abs(Mth.sin(wave)) : 0;
            sit = SEAT * (1 - s.standing);
            ModelPart rightLeg = model.getChild("right_leg"), leftLeg = model.getChild("left_leg");
            rightLeg.xRot = leftLeg.xRot = seated ? -1.41F : 0;
            rightLeg.yRot = seated ? 0.31F : 0;
            leftLeg.yRot = -rightLeg.yRot;
            model.getChild("crossed").visible = !cheering;
            right.visible = left.visible = cheering;
            right.xRot = left.xRot = 0.25F * Mth.cos(wave);
            right.zRot = 2.67F;
            left.zRot = -2.67F;
        }
        PoseStack pose = new PoseStack();
        Poses.mul(pose, view);
        pose.translate(s.x, s.y - sit + hop, s.z);
        pose.scale(s.size, s.size, s.size);
        pose.mulPose(com.pyding.trove.mc.Vector3f.YP.rotationDegrees(180 - s.yaw));
        pose.scale(-0.9375F, -0.9375F, 0.9375F);
        pose.translate(0, -1.501F, 0);
        VertexConsumer out = buffers.getBuffer(RenderType.entityCutoutNoCull(s.skin));
        model.render(pose, out, GuiGraphics.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
    }
}
