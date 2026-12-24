package com.pyding.trove.client.screen;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pyding.trove.TroveOfWonders;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.registries.Registries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Evoker;
import net.minecraft.world.entity.monster.Pillager;
import net.minecraft.world.entity.monster.Ravager;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

final class ArenaCrowd {
    private static final float SEAT = 0.6F, LEGS = 0.95F, RAVAGER_SIZE = 0.85F, HEAD_TURN = 50, CLEARANCE = 3.2F;

    private static final class Mood {
        boolean seated = true, cheering;
        Entity seat;
    }

    private static final class Spectator {
        final Mob mob;
        final Mood mood;
        final float x, y, z, yaw, phase, size;
        float standing;

        Spectator(Mob mob, Mood mood, float angle, float radius, float y, float phase, float size) {
            this.mob = mob;
            this.mood = mood;
            this.x = Mth.sin(angle) * radius;
            this.y = y;
            this.z = Mth.cos(angle) * radius;
            this.yaw = Mth.wrapDegrees(-(angle + Mth.PI) * Mth.RAD_TO_DEG);
            this.phase = phase;
            this.size = size;
        }
    }

    private static final class ArenaPillager extends Pillager {
        private final Mood mood;

        ArenaPillager(ClientLevel level, Mood mood) {
            super(EntityType.PILLAGER, level);
            this.mood = mood;
            setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.CROSSBOW));
        }

        @Override
        public IllagerArmPose getArmPose() {
            return mood.cheering ? IllagerArmPose.CELEBRATING : IllagerArmPose.NEUTRAL;
        }

        @Override
        public boolean isPassenger() {
            return mood != null && mood.seated;
        }

        @Override
        public Entity getVehicle() {
            return isPassenger() ? mood.seat : null;
        }
    }

    private static final class ArenaVindicator extends Vindicator {
        private final Mood mood;

        ArenaVindicator(ClientLevel level, Mood mood) {
            super(EntityType.VINDICATOR, level);
            this.mood = mood;
            setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
            setAggressive(true);
        }

        @Override
        public IllagerArmPose getArmPose() {
            return mood.cheering ? IllagerArmPose.CELEBRATING : IllagerArmPose.NEUTRAL;
        }

        @Override
        public boolean isPassenger() {
            return mood != null && mood.seated;
        }

        @Override
        public Entity getVehicle() {
            return isPassenger() ? mood.seat : null;
        }
    }

    private static final class ArenaEvoker extends Evoker {
        private final Mood mood;

        ArenaEvoker(ClientLevel level, Mood mood) {
            super(EntityType.EVOKER, level);
            this.mood = mood;
        }

        @Override
        public IllagerArmPose getArmPose() {
            return mood.cheering ? IllagerArmPose.CELEBRATING : IllagerArmPose.CROSSED;
        }

        @Override
        public boolean isPassenger() {
            return mood != null && mood.seated;
        }

        @Override
        public Entity getVehicle() {
            return isPassenger() ? mood.seat : null;
        }
    }

    private final List<Spectator> spectators = new ArrayList<>();
    private float last = -1;
    private boolean broken;

    ArenaCrowd(ClientLevel level) {
        RandomSource random = RandomSource.create(42);
        Entity seat = new Marker(EntityType.MARKER, level);
        ItemStack banner = Raid.getLeaderBannerInstance(level.registryAccess().lookupOrThrow(Registries.BANNER_PATTERN));
        for (int tier = 0; tier < ArenaLayout.TIERS; tier++) {
            int seats = 17 + tier * 2;
            for (int i = 0; i < seats; i++) {
                float angle = Mth.PI + Mth.TWO_PI * (i + 0.5F + (random.nextFloat() - 0.5F) * 0.45F) / seats;
                if (random.nextInt(5) < 2 || !ArenaLayout.isSeat(tier, angle)) continue;
                Mood mood = new Mood();
                mood.seat = seat;
                int kind = random.nextInt(10);
                Mob mob = kind < 5 ? new ArenaPillager(level, mood) : kind < 9 ? new ArenaVindicator(level, mood) : new ArenaEvoker(level, mood);
                if (kind < 9 && random.nextInt(5) == 0) mob.setItemSlot(EquipmentSlot.HEAD, banner.copy());
                spectators.add(new Spectator(mob, mood, angle, ArenaLayout.WALL + 0.35F + ArenaLayout.TIER * (tier + 0.72F), ArenaLayout.STANDS + ArenaLayout.RISE * tier, random.nextFloat(), 1));
            }
        }
        for (float angle : ArenaLayout.RAVAGERS) {
            spectators.add(new Spectator(new Ravager(EntityType.RAVAGER, level), null, angle, ArenaLayout.RAVAGER_RADIUS, ArenaLayout.RAVAGER_Y - LEGS * RAVAGER_SIZE, random.nextFloat(), RAVAGER_SIZE));
        }
    }

    void render(MultiBufferSource buffers, Matrix4f view, Vector3f eye, Vector3f focus, float time, float excitement) {
        if (broken) return;
        float dt = last < 0 ? 0 : Mth.clamp(time - last, 0, 0.25F);
        last = time;
        Vector3f point = new Vector3f();
        try {
            for (Spectator s : spectators) {
                boolean cheering = excitement > 0.3F + 0.6F * s.phase;
                if (s.mood != null) {
                    s.standing = Mth.clamp(s.standing + (cheering && s.phase < 0.55F ? 5 : -4) * dt, 0, 1);
                    s.mood.cheering = cheering;
                    s.mood.seated = s.standing < 0.5F;
                }
                if (view.transformPosition(s.x, s.y + 1, s.z, point).z > 1.5F || blocks(s, point, eye, eye.distance(focus))) continue;
                render(s, buffers, view, focus, time, cheering);
            }
        } catch (RuntimeException e) {
            broken = true;
            TroveOfWonders.LOGGER.warn("The arena crowd is hidden, another mod broke its renderer", e);
        }
    }

    private static boolean blocks(Spectator s, Vector3f inView, Vector3f eye, float reach) {
        boolean banner = !s.mob.getItemBySlot(EquipmentSlot.HEAD).isEmpty();
        float above = eye.y - Mth.clamp(eye.y, s.y, s.y + (banner ? 3.5F : 2));
        if (Mth.sqrt(Mth.square(eye.x - s.x) + above * above + Mth.square(eye.z - s.z)) < CLEARANCE) return true;
        return -inView.z < reach - 1 && Math.abs(inView.x) < 1.8F && inView.y > (banner ? -3.4F : -1.6F);
    }

    private static void render(Spectator s, MultiBufferSource buffers, Matrix4f view, Vector3f focus, float time, boolean cheering) {
        Mob mob = s.mob;
        float ticks = time * 20 + s.phase * 200, dx = focus.x - s.x, dz = focus.z - s.z;
        float look = (float) (Mth.atan2(-dx, dz) * Mth.RAD_TO_DEG) + 6 * Mth.sin(time * 0.8F + s.phase * 20);
        float pitch = (float) (Mth.atan2(s.y + 1 - focus.y, Mth.sqrt(dx * dx + dz * dz)) * Mth.RAD_TO_DEG);
        mob.tickCount = (int) ticks;
        mob.yBodyRot = mob.yBodyRotO = s.yaw;
        mob.yHeadRot = mob.yHeadRotO = s.yaw + Mth.clamp(Mth.wrapDegrees(look - s.yaw), -HEAD_TURN, HEAD_TURN);
        mob.setXRot(cheering && s.mood == null ? pitch - 18 * Math.abs(Mth.sin(time * 5)) : pitch);
        mob.xRotO = mob.getXRot();
        float hop = cheering && s.mood != null ? 0.16F * Math.abs(Mth.sin(time * 7 + s.phase * 9)) : 0, sit = s.mood == null ? 0 : SEAT * (1 - s.standing);
        PoseStack pose = new PoseStack();
        pose.mulPose(view);
        pose.translate(s.x, s.y - sit + hop, s.z);
        pose.scale(s.size, s.size, s.size);
        EntityRenderer<? super Mob> renderer = Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(mob);
        renderer.render(mob, s.yaw, Mth.frac(ticks), pose, buffers, LightTexture.FULL_BRIGHT);
    }
}
