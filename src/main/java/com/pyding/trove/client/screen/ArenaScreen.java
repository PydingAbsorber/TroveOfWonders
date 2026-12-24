package com.pyding.trove.client.screen;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.client.Draw;
import com.pyding.trove.client.render.ChestModels;
import com.pyding.trove.loot.LootRarity;
import com.pyding.trove.loot.Reward;
import com.pyding.trove.network.OpenGamePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;

import static com.pyding.trove.client.screen.ArenaFight.Kind;
import static com.pyding.trove.client.screen.ArenaFight.State;

public class ArenaScreen extends MinigameScreen {
    private static final ResourceLocation GLOW = Draw.gui("glow");
    private static final float START = 2.4F, SLOW = 0.25F, SLOW_TIME = 1.6F, BEFORE_DEATH = 0.2F, CELEBRATE = 1.9F, SHOW = 3.6F, TRAIL = 0.13F;
    private static final int BLOOD = 0x9A0C10, DUST = 0xD8C090;
    private static final ItemStack SWORD = new ItemStack(Items.IRON_SWORD);

    private record Swipe(Vector3f base, Vector3f tip, float time) {}

    private final ArenaFight fight;
    private final List<Gladiator> team;
    private final ArenaCrowd crowd;
    private final List<Deque<Swipe>> swipes = new ArrayList<>();
    private final float[] deaths;
    private final float slowAt, reveal;
    private final Matrix4f projection = new Matrix4f(), view = new Matrix4f();
    private final Vector3f focus = new Vector3f(0, 1, 0), eye = new Vector3f();
    private Gladiator.Renderer renderer;
    private boolean plain;
    private VertexBuffer scene;
    private float yaw, distance = 17, pitch = 0.7F, lastTime = -1, lastFight = -1;

    public ArenaScreen(OpenGamePayload game) {
        super(game, "weapon");
        team = Gladiator.team(Minecraft.getInstance().level, game.items().stream().map(Reward::stack).toList());
        crowd = new ArenaCrowd(Minecraft.getInstance().level);
        fight = ArenaFight.choose(game.seed(), team.stream().map(g -> g.style).toArray(ArenaFight.Style[]::new), game.value());
        deaths = new float[team.size()];
        Arrays.fill(deaths, Float.MAX_VALUE);
        for (ArenaFight.Event e : fight.events) if (e.kind() == Kind.DEATH) deaths[e.victim()] = e.time();
        for (int i = 0; i < team.size(); i++) swipes.add(new ArrayDeque<>());
        slowAt = START + fight.end - BEFORE_DEATH;
        reveal = slowAt + SLOW_TIME + CELEBRATE;
    }

    @Override
    protected float duration() {
        return reveal + SHOW;
    }

    @Override
    protected void dispose() {
        if (scene != null) scene.close();
        scene = null;
    }

    private float fightTime(float time) {
        if (time < slowAt) return Math.max(0, time - START);
        float slow = Math.min(SLOW_TIME, time - slowAt);
        return slowAt - START + slow * SLOW + Math.max(0, time - slowAt - SLOW_TIME);
    }

    @Override
    protected void step(float time) {
        if (at(0.1F)) sound(SoundEvents.RAID_HORN.value(), 0.35F, 1.25F);
        if (at(0.3F) || at(1.1F) || at(slowAt + SLOW_TIME) || at(reveal)) cheer(4);
        if (at(START - 0.05F)) sound(SoundEvents.BELL_BLOCK, 0.9F, 0.8F);
        if (at(slowAt)) sound(SoundEvents.WARDEN_HEARTBEAT, 1, 0.8F);
        if (at(slowAt + 0.75F)) sound(SoundEvents.WARDEN_HEARTBEAT, 1, 0.7F);
        if (at(reveal)) rewardSound(winner());
        float now = fightTime(time);
        if (time < START || now <= lastFight) return;
        for (ArenaFight.Event e : fight.events) if (e.time() > lastFight && e.time() <= now) play(e);
        lastFight = now;
    }

    private Reward winner() {
        return game.items().get(game.value());
    }

    private void cheer(int voices) {
        SoundEvent[] crowd = {SoundEvents.VILLAGER_CELEBRATE, SoundEvents.PILLAGER_CELEBRATE, SoundEvents.VINDICATOR_CELEBRATE, SoundEvents.VILLAGER_YES};
        for (int i = 0; i < voices; i++) sound(crowd[random.nextInt(crowd.length)], 0.22F, 0.75F + random.nextFloat() * 0.6F);
    }

    private void play(ArenaFight.Event e) {
        float pitch = 0.85F + random.nextFloat() * 0.3F;
        switch (e.kind()) {
            case SWING -> sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.35F, pitch);
            case HIT -> {
                sound(SoundEvents.PLAYER_ATTACK_STRONG, 0.7F, pitch);
                sound(SoundEvents.PLAYER_HURT, 0.35F, pitch * 0.9F);
            }
            case CRITICAL -> {
                sound(SoundEvents.PLAYER_ATTACK_CRIT, 0.9F, pitch * 0.85F);
                sound(SoundEvents.PLAYER_HURT, 0.5F, pitch * 0.8F);
                cheer(1);
            }
            case BLOCK -> sound(SoundEvents.SHIELD_BLOCK, 0.6F, pitch);
            case PARRY -> sound(SoundEvents.ANVIL_LAND, 0.35F, pitch * 1.7F);
            case SHOT -> sound(SoundEvents.ARROW_SHOOT, 0.6F, pitch);
            case MISSED_ARROW -> sound(SoundEvents.ARROW_HIT, 0.4F, pitch);
            case WALL -> sound(SoundEvents.TRIDENT_HIT, 0.8F, pitch * 0.8F);
            case FALL -> sound(SoundEvents.PLAYER_BIG_FALL, 0.6F, pitch);
            case DODGE -> sound(SoundEvents.SAND_STEP, 0.7F, pitch);
            case DEATH -> {
                sound(SoundEvents.PLAYER_DEATH, 0.7F, pitch * 0.8F);
                sound(SoundEvents.MACE_SMASH_GROUND, 0.35F, pitch);
                cheer(3);
            }
        }
    }

    @Override
    protected void draw(GuiGraphics g, float time, float mouseX, float mouseY) {
        g.flush();
        float now = fightTime(time);
        renderScene(g.bufferSource(), time, now);
        float won = phase(time, reveal, 0.5F);
        if (won <= 0) {
            labels(g, now);
            roster(g, now);
            kills(g, now);
        }
        banner(g, title, phase(time, 0.3F, 0.3F) * (1 - phase(time, START - 0.6F, 0.3F)), 1.4F);
        banner(g, Component.translatable("screen.trove_of_wonders.fight"), phase(time, START - 0.15F, 0.12F) * (1 - phase(time, START + 0.7F, 0.3F)), 2.2F);
        float duel = START + fight.duel;
        banner(g, Component.translatable("screen.trove_of_wonders.duel"), phase(time, duel + 0.2F, 0.2F) * (1 - phase(time, duel + 1.4F, 0.3F)), 1.6F);
        float victory = slowAt + SLOW_TIME;
        banner(g, Component.translatable("screen.trove_of_wonders.victory"), phase(time, victory, 0.2F) * (1 - phase(time, reveal - 0.2F, 0.2F)), 1.8F);
        if (won <= 0) return;
        g.fill(-W * 2, -H * 2, W * 3, H * 3, Draw.argb(0x140804, 0.6F * won));
        petals(g, time - reveal);
        present(g, winner(), W / 2F, 82, won, time);
    }

    private static ArenaFight.Frame[] pair(ArenaFight fight, int i, float now) {
        return new ArenaFight.Frame[]{fight.frame(i, now), fight.next(i, now)};
    }

    private Vector3f position(int i, float now) {
        ArenaFight.Frame[] f = pair(fight, i, now);
        float t = ArenaFight.blend(now);
        return new Vector3f(Mth.lerp(t, f[0].x(), f[1].x()), Mth.lerp(t, f[0].y(), f[1].y()), Mth.lerp(t, f[0].z(), f[1].z()));
    }

    private float facing(int i, float now) {
        ArenaFight.Frame[] f = pair(fight, i, now);
        return f[0].yaw() + ArenaFight.turn(f[0].yaw(), f[1].yaw()) * ArenaFight.blend(now);
    }

    private void moveCamera(float time, float now) {
        float dt = lastTime < 0 ? 1 : Mth.clamp(time - lastTime, 0, 0.25F);
        boolean first = lastTime < 0;
        lastTime = time;
        List<Vector3f> alive = new ArrayList<>();
        for (int i = 0; i < team.size(); i++) if (now < deaths[i] + 0.35F) alive.add(position(i, now));
        Vector3f center = new Vector3f();
        alive.forEach(center::add);
        center.div(alive.size());
        float spread = 0;
        for (Vector3f p : alive) spread = Math.max(spread, p.distance(center));
        float wantDistance, wantPitch, wantYaw;
        boolean over = time > slowAt + SLOW_TIME * 0.8F, duel = now > fight.duel && fight.duel > 0;
        if (over) {
            wantDistance = 5;
            wantPitch = 0.1F;
            wantYaw = facing(game.value(), now) + 0.35F;
            center.set(position(game.value(), now));
        } else if (duel && alive.size() == 2) {
            Vector3f line = new Vector3f(alive.get(1)).sub(alive.get(0));
            wantYaw = (float) Mth.atan2(line.x, line.z) + Mth.HALF_PI;
            if (Math.abs(ArenaFight.turn(yaw, wantYaw)) > Mth.HALF_PI) wantYaw += Mth.PI;
            wantDistance = 4.4F + spread * 1.9F;
            wantPitch = 0.26F;
        } else {
            wantDistance = Mth.clamp(5.2F + spread * 1.3F, 7.5F, 13);
            center.add(Mth.sin(yaw) * spread * 0.22F, 0, Mth.cos(yaw) * spread * 0.22F);
            wantPitch = 0.62F;
            wantYaw = yaw + 0.13F * dt * 4;
        }
        if (time < START) {
            float t = smooth(phase(time, 0, START));
            yaw = Mth.lerp(t, -2.3F, 0);
            distance = Mth.lerp(t, 11, 14);
            pitch = Mth.lerp(t, 0.42F, 0.62F);
            focus.set(center.x, Mth.lerp(t, 3, 1), center.z);
        } else {
            float ease = first ? 1 : 1 - (float) Math.exp(-dt * (over || duel ? 2.6F : 1.7F));
            yaw += ArenaFight.turn(yaw, wantYaw) * ease * (over || duel ? 0.8F : 1);
            distance += (wantDistance - distance) * ease;
            pitch += (wantPitch - pitch) * ease;
            focus.lerp(center.add(0, over ? 1.45F : 1, 0), Math.min(1, ease * 1.6F));
        }
        eye.set(focus.x + Mth.sin(yaw) * Mth.cos(pitch) * distance, focus.y + Mth.sin(pitch) * distance, focus.z + Mth.cos(yaw) * Mth.cos(pitch) * distance);
        float radius = Mth.sqrt(eye.x * eye.x + eye.z * eye.z);
        eye.y = Math.max(eye.y, radius > ArenaFight.RADIUS - 0.8F ? 0.4F + (radius - ArenaFight.RADIUS + 0.8F) * 1.6F : 0.4F);
        if (radius > 7 && radius < 14) eye.y = Math.max(eye.y, ArenaLayout.STANDS + 1.3F + (radius - 7.5F) * ArenaLayout.RISE / ArenaLayout.TIER);
        float shake = 0;
        for (ArenaFight.Event e : fight.events) {
            float age = now - e.time();
            if (age < 0 || age > 0.3F) continue;
            shake += switch (e.kind()) {
                case DEATH -> 0.09F;
                case CRITICAL, WALL -> 0.06F;
                case FALL -> 0.04F;
                default -> 0;
            } * (1 - age / 0.3F);
        }
        shake = Math.min(0.16F, shake);
        view.identity().translate(shake * Mth.sin(time * 90), shake * Mth.cos(time * 77), 0).lookAt(eye, focus, new Vector3f(0, 1, 0));
        projection.setPerspective(50 * Mth.DEG_TO_RAD, (float) minecraft.getWindow().getWidth() / Math.max(1, minecraft.getWindow().getHeight()), 0.15F, 120);
    }

    private void renderScene(MultiBufferSource.BufferSource buffers, float time, float now) {
        moveCamera(time, now);
        Matrix4f oldProjection = RenderSystem.getProjectionMatrix();
        VertexSorting oldSorting = RenderSystem.getVertexSorting();
        Matrix4fStack stack = RenderSystem.getModelViewStack();
        stack.pushMatrix();
        try {
            RenderSystem.setProjectionMatrix(projection, VertexSorting.DISTANCE_TO_ORIGIN);
            RenderSystem.clear(256, Minecraft.ON_OSX);
            beginMeshes(stack);
            RenderSystem.disableDepthTest();
            sky();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            drawStatic();
            solids(now);
            RenderSystem.depthMask(false);
            stains(now);
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();

            modelView(stack, new Matrix4f());
            RenderSystem.setShaderLights(new Vector3f(0.4F, 0.8F, 0.45F).normalize(), new Vector3f(-0.5F, 0.55F, 0.6F).normalize());
            fighters(buffers, time, now);
            crowd.render(buffers, view, eye, focus, time, excitement(time, now));
            chest(buffers, time);
            buffers.endBatch();

            beginMeshes(stack);
            RenderSystem.depthMask(false);
            RenderSystem.setShaderTexture(0, GLOW);
            dust(now);
            RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
            glows(time, now);
            RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
            trails(now);
        } finally {
            stack.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(oldProjection, oldSorting);
            RenderSystem.enableCull();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.clear(256, Minecraft.ON_OSX);
            Lighting.setupFor3DItems();
        }
    }

    private void beginMeshes(Matrix4fStack stack) {
        modelView(stack, view);
        RenderSystem.enableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        minecraft.getTextureManager().getTexture(InventoryMenu.BLOCK_ATLAS).setFilter(false, true);
        RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
    }

    private static void modelView(Matrix4fStack stack, Matrix4f matrix) {
        stack.set(matrix);
        RenderSystem.applyModelViewMatrix();
    }

    private void sky() {
        SceneMesh mesh = new SceneMesh();
        mesh.pose.translation(eye.x, 0, eye.z);
        mesh.band(60, -40, 0xFF8A5A34, 4, 0xFFFFC27A);
        mesh.band(60, 4, 0xFFFFC27A, 18, 0xFFE88A62);
        mesh.band(60, 18, 0xFFE88A62, 42, 0xFF6A5AA8);
        mesh.band(60, 42, 0xFF6A5AA8, 110, 0xFF2A2A62);
        mesh.draw();
    }

    private void drawStatic() {
        if (scene == null) {
            SceneMesh mesh = new SceneMesh();
            ArenaLayout.build(mesh);
            MeshData data = mesh.build();
            if (data == null) return;
            scene = new VertexBuffer(VertexBuffer.Usage.STATIC);
            scene.bind();
            scene.upload(data);
        } else {
            scene.bind();
        }
        scene.drawWithShader(view, projection, GameRenderer.getPositionTexColorShader());
        VertexBuffer.unbind();
    }

    private float excitement(float time, float now) {
        if (time > slowAt + SLOW_TIME) return 1;
        float level = time < START ? 0.5F * (1 - phase(time, START - 0.8F, 0.6F)) : 0.06F;
        for (ArenaFight.Event e : fight.events) {
            float age = now - e.time();
            if (age < 0 || age > 1.6F) continue;
            level += (1 - age / 1.6F) * switch (e.kind()) {
                case DEATH -> 1;
                case CRITICAL, PARRY, WALL -> 0.4F;
                case HIT -> 0.12F;
                default -> 0;
            };
        }
        return Math.min(1, level);
    }

    private void fighters(MultiBufferSource.BufferSource buffers, float time, float now) {
        if (renderer == null) renderer = Gladiator.Renderer.create();
        Matrix4f world = new Matrix4f(view).invert();
        for (int i = 0; i < team.size(); i++) {
            Gladiator gladiator = team.get(i);
            ArenaFight.Frame frame = fight.frame(i, now);
            Vector3f at = position(i, now);
            float yaw = facing(i, now);
            gladiator.update(frame, now, frame.phase(), Mth.clamp(time / START, 0, 1));
            gladiator.setYRot(yaw * Mth.RAD_TO_DEG);
            gladiator.yBodyRot = gladiator.yBodyRotO = gladiator.yHeadRot = gladiator.yHeadRotO = yaw * Mth.RAD_TO_DEG;
            PoseStack pose = new PoseStack();
            pose.mulPose(view);
            pose.translate(at.x, at.y, at.z);
            render(gladiator, yaw, pose, buffers);
            Deque<Swipe> swipe = swipes.get(i);
            while (!swipe.isEmpty() && (now - swipe.peekLast().time > TRAIL || swipe.peekLast().time > now)) swipe.removeLast();
            boolean blade = frame.state() == State.STRIKE && switch (frame.move()) {
                case KICK, BASH, SHOOT -> false;
                default -> true;
            };
            if (blade) swipe.addFirst(new Swipe(world.transformPosition(gladiator.bladeBase, new Vector3f()), world.transformPosition(gladiator.bladeTip, new Vector3f()), now));
        }
    }

    private void render(Gladiator gladiator, float yaw, PoseStack pose, MultiBufferSource.BufferSource buffers) {
        PoseStack spare = new PoseStack();
        spare.mulPose(pose.last().pose());
        if (!plain) {
            try {
                renderer.render(gladiator, yaw * Mth.RAD_TO_DEG, 0, pose, buffers, LightTexture.FULL_BRIGHT);
                return;
            } catch (RuntimeException e) {
                plain = true;
                TroveOfWonders.LOGGER.warn("Gladiators are drawn without equipment, another mod broke their renderer", e);
            }
        }
        renderer.plain(gladiator, yaw, spare, buffers);
    }

    private void chest(MultiBufferSource.BufferSource buffers, float time) {
        PoseStack pose = new PoseStack();
        pose.mulPose(view);
        float size = ArenaLayout.CHEST_SIZE;
        pose.translate(-size / 2, ArenaLayout.CHEST_Y, ArenaLayout.CHEST_Z - size / 2);
        pose.scale(size, size, size);
        ChestModels.render(game.chest(), "idle_open", time, Direction.SOUTH, pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
    }

    private static float noise(int a, int b) {
        int n = a * 374761393 + b * 668265263;
        n = (n ^ n >>> 13) * 1274126177;
        return ((n ^ n >>> 16) & 0xFFFF) / 65535F;
    }

    private void solids(float now) {
        SceneMesh mesh = new SceneMesh();
        for (int i = 0; i < fight.events.size(); i++) {
            ArenaFight.Event e = fight.events.get(i);
            float age = now - e.time();
            if (age < 0 || age > 3) continue;
            int drops = switch (e.kind()) {
                case HIT -> 12;
                case CRITICAL -> 26;
                case WALL -> 18;
                case DEATH -> 40;
                default -> 0;
            };
            for (int n = 0; n < drops; n++) {
                float t = Math.max(0, age - (e.kind() == Kind.DEATH ? n * 0.012F : 0)), force = 0.6F + 2.6F * noise(i, n * 4), up = 0.6F + 2.9F * noise(i, n * 4 + 1);
                float side = (noise(i, n * 4 + 2) - 0.5F) * 2.4F, size = (0.022F + 0.035F * noise(i, n * 4 + 3)) * (1 - phase(age, 2, 1));
                float land = (up + Mth.sqrt(up * up + 19.6F * e.y())) / 9.8F, flight = Math.min(t, land);
                if (t <= 0) continue;
                mesh.pose.translation(e.x() + (e.dx() * force + e.dz() * side) * flight, Math.max(0.012F, e.y() + up * flight - 4.9F * flight * flight), e.z() + (e.dz() * force - e.dx() * side) * flight)
                        .rotateY(n + flight * 9).rotateX(flight * 11);
                mesh.solid(-size, -size, -size, size, size, size, n % 3 == 0 ? 0xC81820 : BLOOD);
            }
        }
        arrows(mesh, now);
        mesh.draw();
        for (ArenaFight.Event e : fight.events) {
            if (e.kind() != Kind.DEATH || now < e.time() || team.get(e.victim()).wearsHelmet() || fight.frame(e.victim(), now).variant() != ArenaFight.BEHEADED) continue;
            head(e, now - e.time());
        }
        RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
    }

    private void arrows(SceneMesh mesh, float now) {
        for (ArenaFight.Arrow a : fight.arrows) {
            boolean stuck = a.y1() < 0.5F;
            if (now < a.start() || now > a.end() + (stuck ? 5 : 0)) continue;
            float t = Mth.clamp((now - a.start()) / (a.end() - a.start()), 0, 1), dx = a.x1() - a.x0(), dz = a.z1() - a.z0(), flat = Mth.sqrt(dx * dx + dz * dz);
            mesh.pose.translation(Mth.lerp(t, a.x0(), a.x1()), Mth.lerp(t, a.y0(), a.y1()), Mth.lerp(t, a.z0(), a.z1()))
                    .rotateY((float) Mth.atan2(dx, dz)).rotateX(stuck && t >= 1 ? 0.6F : (float) Mth.atan2(a.y0() - a.y1(), flat));
            mesh.solid(-0.018F, -0.018F, -0.75F, 0.018F, 0.018F, 0, 0x8A6236);
            mesh.solid(-0.03F, -0.03F, -0.05F, 0.03F, 0.03F, 0.05F, 0xD8DEE8);
            mesh.solid(-0.06F, -0.008F, -0.8F, 0.06F, 0.008F, -0.62F, 0xF4F0E8);
            mesh.solid(-0.008F, -0.06F, -0.8F, 0.008F, 0.06F, -0.62F, 0xF4F0E8);
        }
    }

    private void head(ArenaFight.Event e, float age) {
        float up = 3.4F, land = (up + Mth.sqrt(up * up + 19.6F * 1.35F)) / 9.8F, second = 0.32F;
        float flight = Math.min(age, land), hop = Mth.clamp((age - land) / second, 0, 1), way = 1.7F * flight + 0.45F * hop;
        float y = age < land ? 1.6F + up * age - 4.9F * age * age : 0.24F + 0.18F * Mth.sin(hop * Mth.PI);
        SceneMesh mesh = new SceneMesh();
        mesh.pose.translation(e.x() + e.dx() * way, Math.max(0.24F, y), e.z() + e.dz() * way).rotateY((float) Mth.atan2(-e.dx(), -e.dz()) + flight * 2)
                .rotateX(-(flight * 9 + hop * 1.5F)).scale(0.235F);
        float[][] uv = {uv(8, 0), uv(16, 0), uv(8, 8), uv(24, 8), uv(16, 8), uv(0, 8)};
        mesh.faces(-1, -1, -1, 1, 1, 1, 0xFFFFFF, uv);
        RenderSystem.setShaderTexture(0, team.get(e.victim()).skin);
        mesh.draw();
    }

    private static float[] uv(int u, int v) {
        return new float[]{u / 64F, v / 64F, (u + 8) / 64F, (v + 8) / 64F};
    }

    private void stains(float now) {
        SceneMesh mesh = new SceneMesh();
        float y = 0.01F;
        for (int i = 0; i < fight.events.size(); i++) {
            ArenaFight.Event e = fight.events.get(i);
            float age = now - e.time() - 0.25F;
            if (age < 0) continue;
            float size = switch (e.kind()) {
                case HIT -> 0.28F;
                case CRITICAL, WALL -> 0.5F;
                case DEATH -> 0.45F + 0.85F * phase(age, 0.5F, 4);
                default -> 0;
            };
            if (size == 0) continue;
            float reach = 0.35F + 0.5F * noise(i, 1);
            y += 0.0004F;
            mesh.disc(e.x() + e.dx() * reach, y, e.z() + e.dz() * reach, size, Draw.argb(0x7A0A0C, 0.85F * Math.min(1, age * 5)));
            mesh.disc(e.x() + e.dx() * reach * 1.7F + noise(i, 2) * 0.4F - 0.2F, y, e.z() + e.dz() * reach * 1.7F + noise(i, 3) * 0.4F - 0.2F, size * 0.5F, Draw.argb(0x7A0A0C, 0.8F * Math.min(1, age * 5)));
        }
        for (int i = 0; i < team.size(); i++) {
            Vector3f at = position(i, now);
            mesh.disc(at.x, 0.04F, at.z, 0.55F - 0.15F * at.y, 0x80301808);
        }
        mesh.draw();
    }

    private void dust(float now) {
        SceneMesh mesh = new SceneMesh().facing(view);
        for (int i = 0; i < fight.events.size(); i++) {
            ArenaFight.Event e = fight.events.get(i);
            float age = now - e.time() - (e.kind() == Kind.DEATH ? 0.5F : 0), life = e.kind() == Kind.DODGE ? 0.6F : 0.9F;
            if (age < 0 || age > life) continue;
            int puffs = switch (e.kind()) {
                case DODGE -> 6;
                case FALL, DEATH -> 14;
                case MISSED_ARROW -> 4;
                default -> 0;
            };
            for (int n = 0; n < puffs; n++) {
                float angle = n * 2.4F + i, r = (0.3F + 0.9F * noise(i, n)) * easeOut(age / life), t = age / life;
                mesh.billboard(e.x() + Mth.cos(angle) * r, 0.12F + 0.45F * t * noise(i, n + 50), e.z() + Mth.sin(angle) * r, 0.5F + 0.5F * t, Draw.argb(DUST, 0.5F * (1 - t)));
            }
        }
        mesh.draw();
    }

    private void glows(float time, float now) {
        SceneMesh mesh = new SceneMesh().facing(view);
        for (int i = 0; i < ArenaLayout.TORCHES.size(); i++) {
            float[] torch = ArenaLayout.TORCHES.get(i);
            float near = Mth.clamp(eye.distance(torch[0], torch[1], torch[2]) / 4 - 1, 0, 1);
            if (near <= 0) continue;
            float flicker = near + near * 0.12F * Mth.sin(time * 13 + i * 2) + near * 0.08F * Mth.sin(time * 23 + i);
            mesh.billboard(torch[0], torch[1] + 0.12F, torch[2], 0.6F * flicker, 0xFFFFE090);
            mesh.billboard(torch[0], torch[1] + 0.22F, torch[2], 1.1F * flicker, 0xC0FF9A30);
            mesh.billboard(torch[0], torch[1] + 0.2F, torch[2], 3 * flicker, 0x38FF7A20);
            for (int n = 0; n < 4; n++) {
                float life = Mth.positiveModulo(time * 0.6F + n * 0.25F + i * 0.37F, 1);
                mesh.billboard(torch[0] + 0.15F * Mth.sin(life * 7 + n), torch[1] + 0.2F + life * 1.3F, torch[2] + 0.15F * Mth.cos(life * 6 + n), 0.1F, Draw.argb(0xFFB040, near * (1 - life)));
            }
        }
        for (int i = 0; i < 60; i++) {
            float x = -9 + Mth.positiveModulo(i * 5.37F + time * (0.25F + i % 3 * 0.1F), 18), z = -9 + Mth.positiveModulo(i * 3.91F, 18);
            mesh.billboard(x, 0.5F + i % 9 * 0.45F + 0.2F * Mth.sin(time + i), z, 0.07F, Draw.argb(0xFFE0A0, 0.3F + 0.2F * Mth.sin(time * 2 + i)));
        }
        for (int i = 0; i < fight.events.size(); i++) {
            ArenaFight.Event e = fight.events.get(i);
            float age = now - e.time();
            if (age < 0 || age > 0.4F) continue;
            boolean steel = e.kind() == Kind.BLOCK || e.kind() == Kind.PARRY || e.kind() == Kind.WALL;
            float flash = 1 - age / 0.4F;
            if (steel) {
                int sparks = e.kind() == Kind.PARRY ? 26 : 12;
                mesh.billboard(e.x() + e.dx() * 0.4F, e.y(), e.z() + e.dz() * 0.4F, 1.2F * flash, Draw.argb(0xFFE8A0, flash));
                for (int n = 0; n < sparks; n++) {
                    float angle = n * 2.4F, speed = 1.5F + 3 * noise(i, n), up = 3 * noise(i, n + 40) - 0.5F;
                    mesh.billboard(e.x() + e.dx() * 0.4F + Mth.cos(angle) * speed * age, e.y() + up * age - 4 * age * age, e.z() + e.dz() * 0.4F + Mth.sin(angle) * speed * age, 0.11F * flash, Draw.argb(0xFFD060, flash));
                }
            } else if (e.kind() == Kind.CRITICAL || e.kind() == Kind.DEATH) {
                mesh.billboard(e.x(), e.y(), e.z(), 1.7F * easeOut(Math.min(1, age * 8)), Draw.argb(0xFF5030, 0.6F * flash));
            }
        }
        if (time > slowAt + SLOW_TIME) {
            Vector3f at = position(game.value(), now);
            float t = phase(time, slowAt + SLOW_TIME, 0.6F);
            mesh.billboard(at.x, 1.2F, at.z, 5 * t, Draw.argb(winner().rarity().color, 0.13F * t));
        }
        mesh.draw();
    }

    private void trails(float now) {
        SceneMesh mesh = new SceneMesh();
        for (Deque<Swipe> trail : swipes) {
            Swipe last = null;
            for (Swipe swipe : trail) {
                if (last != null && last.tip.distance(swipe.tip) < 2.5F) {
                    mesh.ribbon(last.base, last.tip, Draw.argb(0xFFF4E0, 0.7F * (1 - (now - last.time) / TRAIL)), swipe.base, swipe.tip, Draw.argb(0xFFF4E0, 0.7F * (1 - (now - swipe.time) / TRAIL)));
                }
                last = swipe;
            }
        }
        mesh.draw();
    }

    private void labels(GuiGraphics g, float now) {
        Matrix4f full = new Matrix4f(projection).mul(view);
        record Label(int id, float x, float y, float depth) {}
        List<Label> labels = new ArrayList<>();
        for (int i = 0; i < team.size(); i++) {
            float dead = now - deaths[i];
            if (dead > 0.9F) continue;
            Vector3f at = position(i, now).add(0, fight.frame(i, now).state() == State.KNOCKED ? 1.2F : 2.25F, 0);
            float depth = at.distance(eye);
            Vector3f p = full.transformProject(at);
            if (p.z > 1 || p.z < -1) continue;
            labels.add(new Label(i, canvasX((p.x + 1) / 2), canvasY((1 - p.y) / 2) - (dead > 0 ? dead * 12 : 0), depth));
        }
        labels.sort(Comparator.comparingDouble(l -> -l.depth));
        for (Label label : labels) {
            Reward reward = game.items().get(label.id);
            float dead = Math.max(0, now - deaths[label.id]), size = Mth.clamp(9.5F / label.depth, 0.55F, 1.15F) * (1 - phase(dead, 0.6F, 0.3F));
            if (size <= 0.02F) continue;
            g.pose().pushPose();
            g.pose().translate(label.x, label.y, 0);
            g.pose().scale(size, size, 1);
            Draw.glow(g, 0, -10, 26, reward.rarity().color, 0.55F);
            Draw.item(g, reward.stack(), 0, -10, 0.9F, 0, false);
            if (dead > 0) {
                Draw.centered(g, Component.literal("✖"), 0, -15, 1.4F, 0xFFFF3030);
            } else {
                bar(g, -10, 0, 20, 3, fight.frame(label.id, now).health() / ArenaFight.HEALTH);
            }
            g.pose().popPose();
        }
    }

    private static void bar(GuiGraphics g, int x, int y, int width, int height, float health) {
        health = Mth.clamp(health, 0, 1);
        g.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0xD0140806);
        int color = health > 0.5F ? Draw.mix(0xE8C030, 0x4AC04A, (health - 0.5F) * 2) : Draw.mix(0xD02020, 0xE8C030, health * 2);
        g.fill(x, y, x + Math.max(health > 0 ? 1 : 0, Math.round(width * health)), y + height, 0xFF000000 | color);
        g.flush();
    }

    private void roster(GuiGraphics g, float now) {
        for (int i = 0; i < team.size(); i++) {
            Reward reward = game.items().get(i);
            int x = 4, y = 18 + i * 17;
            boolean dead = now >= deaths[i];
            g.fill(x, y, x + 34, y + 15, dead ? 0x90100808 : 0xC0241410);
            g.fill(x, y, x + 2, y + 15, 0xFF000000 | (dead ? 0x4A4040 : reward.rarity().color));
            Draw.item(g, reward.stack(), x + 10, y + 7.5F, 0.75F, 0, false);
            if (dead) {
                g.pose().pushPose();
                g.pose().translate(0, 0, 200);
                g.fill(x + 2, y, x + 34, y + 15, 0xA0100808);
                Draw.centered(g, Component.literal("✖"), x + 25, y + 4, 1, 0xFFD03030);
                g.pose().popPose();
            } else {
                bar(g, x + 19, y + 6, 13, 3, fight.frame(i, now).health() / ArenaFight.HEALTH);
            }
        }
    }

    private void kills(GuiGraphics g, float now) {
        int row = 0;
        for (int i = fight.events.size() - 1; i >= 0 && row < 4; i--) {
            ArenaFight.Event e = fight.events.get(i);
            float age = now - e.time();
            if (e.kind() != Kind.DEATH || age < 0 || age > 4) continue;
            float in = easeOut(phase(age, 0, 0.25F)), x = W - 52 * in, y = 18 + row * 15;
            g.fill((int) x, (int) y, (int) x + 50, (int) y + 13, Draw.argb(0x241410, 0.75F * (1 - phase(age, 3.5F, 0.5F))));
            float size = 0.7F * (1 - phase(age, 3.6F, 0.4F));
            if (e.actor() != e.victim()) Draw.item(g, game.items().get(e.actor()).stack(), x + 9, y + 6.5F, size, 0, false);
            Draw.item(g, SWORD, x + 25, y + 6.5F, size * 0.7F, 0, false);
            Draw.item(g, game.items().get(e.victim()).stack(), x + 41, y + 6.5F, size, 0, false);
            row++;
        }
    }

    private void banner(GuiGraphics g, Component text, float t, float size) {
        if (t <= 0) return;
        size = Math.min(size, 250F / Math.max(1, font.width(text)));
        float half = font.width(text) * size / 2 + 14, y = 34, high = 6 * size + 5;
        g.pose().pushPose();
        g.pose().translate(0, 0, 220);
        int left = (int) (W / 2F - half * t), right = (int) (W / 2F + half * t);
        g.fill(left, (int) (y - high), right, (int) (y + high), Draw.argb(0x7A1018, 0.88F * t));
        g.fill(left, (int) (y - high), right, (int) (y - high) + 1, Draw.argb(0xFFD468, t));
        g.fill(left, (int) (y + high) - 1, right, (int) (y + high), Draw.argb(0xFFD468, t));
        Draw.centered(g, text, W / 2F, y - 4 * size, size, Draw.argb(0xFFF2C8, t));
        g.pose().popPose();
    }

    private void petals(GuiGraphics g, float time) {
        int count = 40 + winner().rarity().ordinal() * 25;
        int color = winner().rarity() == LootRarity.LEGENDARY ? 0xFFD040 : 0xD02838;
        for (int i = 0; i < count; i++) {
            float x = i * 61.7F % (W + 80) - 40 + 12 * Mth.sin(time * 2 + i), y = -20 - i * 23 % 140 + time * (42 + i % 5 * 9);
            if (y < -10 || y > H + 10) continue;
            int half = Math.max(1, Math.round(2 * Math.abs(Mth.cos(time * 4 + i))));
            g.fill((int) x - half, (int) y - 1, (int) x + half, (int) y + 1, 0xFF000000 | Draw.mix(color, i % 3 == 0 ? 0xFFFFFF : 0x600010, i % 3 * 0.15F));
        }
    }
}
