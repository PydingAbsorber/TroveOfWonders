package com.pyding.trove.client.screen;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.math.Axis;
import com.pyding.trove.client.Draw;
import com.pyding.trove.client.render.ChestModels;
import com.pyding.trove.game.BoardData;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemDisplayContext;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

public class TycoonScreen extends MinigameScreen {
    private static final ResourceLocation GLOW = Draw.gui("glow"), DICE = Draw.gui("dice"), BADGE = Draw.gui("dice_badge");
    private static final float ROLL = 0.9F, ROLLED = ROLL + 1.6F, LAND = ROLLED - 0.25F, WALK = ROLLED + 1, STEP = 0.45F, BRIDGE_STEP = 0.24F, REVEAL = 0.6F;
    private static final float PITCH = 54, FOV = 40;
    private static final float[] INTENSITY = {0.12F, 0.3F, 0.45F, 0.7F};

    private static final int[] CONFETTI = {0xFF5A5A, 0xFFD23C, 0x5AE07A, 0x5AB4FF, 0xD27AFF, 0xFFFFFF};

    private record Hop(Vector3f from, Vector3f to, float start, float length) {
        float end() {
            return start + length;
        }
    }

    private final int[] path;
    private final BoardData before, after;
    private final List<Hop> hops = new ArrayList<>();
    private final float[] arrivals;
    private final float arrive, lapTime;
    private final List<Vector3f> bridge = TycoonLayout.bridgeSteps();
    private final Matrix4f projection = new Matrix4f(), view = new Matrix4f();
    private VertexBuffer scene;
    private boolean mouseMoved;

    public TycoonScreen(OpenGamePayload game) {
        super(game, "tycoon");
        before = game.board().orElseThrow();
        after = game.newBoard().orElse(before);
        path = new int[game.roll() + 1];
        arrivals = new float[path.length];
        path[0] = before.position();
        float time = WALK, lap = Float.MAX_VALUE;
        for (int i = 1; i < path.length; i++) {
            int from = path[i - 1], to = path[i] = BoardData.next(from, i == 1);
            Vector3f last = TycoonLayout.tile(from);
            if (TycoonLayout.isBridge(from, to)) {
                for (int step = 1; step <= TycoonLayout.BRIDGE_STEPS; step++) {
                    Vector3f next = TycoonLayout.bridgeStep(from, to, step);
                    hops.add(new Hop(last, next, time, BRIDGE_STEP));
                    last = next;
                    time += BRIDGE_STEP;
                }
            }
            hops.add(new Hop(last, TycoonLayout.tile(to), time, STEP));
            time += STEP;
            arrivals[i] = time;
            if (to == 0) lap = time;
        }
        arrive = time;
        lapTime = lap;
    }

    @Override
    protected float duration() {
        return arrive + 4.2F;
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        mouseMoved = true;
    }

    @Override
    protected void dispose() {
        if (scene != null) scene.close();
        scene = null;
    }

    @Override
    protected void step(float time) {
        if (at(ROLL)) sound(SoundEvents.BONE_BLOCK_PLACE, 1, 1.2F);
        if (time > ROLL && time < LAND && (int) (time * 20) % 5 == 0) sound(SoundEvents.BONE_BLOCK_HIT, 0.8F, 0.9F + random.nextFloat() * 0.5F);
        if (at(LAND)) sound(SoundEvents.WOOL_FALL, 1, 0.8F);
        if (at(ROLLED)) sound(SoundEvents.NOTE_BLOCK_PLING.value(), 0.8F, 0.8F + game.roll() * 0.12F);
        for (int i = 0; i < hops.size(); i++) {
            Hop hop = hops.get(i);
            if (at(hop.end() - 0.05F)) sound(hop.length == BRIDGE_STEP ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.WOOD_PLACE, 1, Math.min(2, 1 + i * 0.06F));
        }
        if (at(lapTime)) sound(SoundEvents.UI_TOAST_IN, 1, 1);
        if (at(arrive)) sound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.6F, 1);
        for (int i = 0; i < bursts(); i++) if (at(arrive + 0.25F + i * 0.3F)) sound(SoundEvents.FIREWORK_ROCKET_BLAST, 0.5F, 0.9F + i * 0.08F);
        if (at(arrive + REVEAL)) rewardSound(game.items().getFirst());
    }

    @Override
    protected void draw(GuiGraphics g, float time, float mouseX, float mouseY) {
        BoardData board = time >= lapTime ? after : before;
        g.flush();
        renderScene(g.bufferSource(), board, time);
        if (!isOffering()) hud(g, time);
        if (time >= lapTime) banner(g, "new_lap", phase(time, lapTime, 0.3F) * (1 - phase(time, lapTime + 1.6F, 0.4F)));
        if (BoardData.isBranch(path[1]) && !BoardData.isBranch(path[0])) banner(g, "shortcut", phase(time, ROLLED, 0.3F) * (1 - phase(time, ROLLED + 1.4F, 0.4F)));
        float won = phase(time, arrive + REVEAL, 0.5F);
        if (won > 0) {
            g.fill(-W * 2, -H * 2, W * 3, H * 3, Draw.argb(0x140804, 0.62F * won));
            if (landedRarity().ordinal() >= LootRarity.EPIC.ordinal()) confetti(g, time - arrive - REVEAL);
            present(g, game.items().getFirst(), W / 2F, 82, won, time);
        } else if (mouseMoved) {
            hoverName(g, board, mouseX, mouseY);
        }
    }

    private Vector3f position(float time) {
        if (time <= WALK) return new Vector3f(hops.getFirst().from);
        for (Hop hop : hops) {
            if (time < hop.end()) return new Vector3f(hop.from).lerp(hop.to, smooth(Mth.clamp((time - hop.start) / hop.length * 1.2F, 0, 1)));
        }
        return new Vector3f(hops.getLast().to);
    }

    private LootRarity landedRarity() {
        return game.items().getFirst().rarity();
    }

    private int bursts() {
        return 2 + landedRarity().ordinal() * 2;
    }

    private void moveCamera(float time) {
        Vector3f target = new Vector3f();
        for (int i = -4; i <= 4; i++) target.add(position(time + i * 0.13F));
        target.div(9);
        target = new Vector3f(5, 1.6F, 3.9F).lerp(target, smooth(phase(time, ROLLED + 0.1F, 1)));
        float intro = easeOut(phase(time, 0, 1.3F));
        float distance = Mth.lerp(intro, 30, 13) - 2 * smooth(phase(time, arrive - 0.2F, 1));
        float yaw = (Mth.lerp(intro, 32, 0) + 3 * Mth.sin(time * 0.5F)) * Mth.DEG_TO_RAD;
        float shake = 0.09F * shock(time, LAND) + 0.07F * shock(time, arrive);
        view.identity().translate(shake * Mth.sin(time * 90), 0.2F + shake * Mth.cos(time * 77), -distance).rotateX(PITCH * Mth.DEG_TO_RAD).rotateY(yaw)
                .translate(-target.x, -target.y, -target.z);
        projection.setPerspective(FOV * Mth.DEG_TO_RAD, (float) minecraft.getWindow().getWidth() / Math.max(1, minecraft.getWindow().getHeight()), 1, 90);
    }

    private static float shock(float time, float moment) {
        return time < moment ? 0 : Math.max(0, 1 - (time - moment) / 0.35F);
    }

    private void renderScene(MultiBufferSource.BufferSource buffers, BoardData board, float time) {
        moveCamera(time);
        Matrix4f oldProjection = RenderSystem.getProjectionMatrix();
        VertexSorting oldSorting = RenderSystem.getVertexSorting();
        Matrix4fStack stack = RenderSystem.getModelViewStack();
        stack.pushMatrix();
        try {
            RenderSystem.setProjectionMatrix(projection, VertexSorting.DISTANCE_TO_ORIGIN);
            modelView(stack, view);
            RenderSystem.clear(256, Minecraft.ON_OSX);
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
            minecraft.getTextureManager().getTexture(InventoryMenu.BLOCK_ATLAS).setFilter(false, true);
            RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
            drawStatic();
            drawCoins(time);
            drawPawn(time);
            drawDie(time);
            drawLights(board, time);
            RenderSystem.enableCull();

            modelView(stack, new Matrix4f());
            RenderSystem.setShaderLights(new Vector3f(0.3F, 0.7F, 0.65F).normalize(), new Vector3f(-0.4F, 0.5F, 0.75F).normalize());
            PoseStack pose = new PoseStack();
            pose.mulPose(view);
            drawChest(pose, buffers, time);
            drawItems(pose, buffers, board, time);
            buffers.endBatch();
        } finally {
            stack.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(oldProjection, oldSorting);
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.clear(256, Minecraft.ON_OSX);
            Lighting.setupFor3DItems();
        }
    }

    private static void modelView(Matrix4fStack stack, Matrix4f matrix) {
        stack.set(matrix);
        RenderSystem.applyModelViewMatrix();
    }

    private void drawStatic() {
        if (scene == null) {
            SceneMesh mesh = new SceneMesh();
            TycoonLayout.build(mesh);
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

    private void drawPawn(float time) {
        Vector3f at = position(time);
        float hop = time < WALK ? Math.abs(Mth.sin(time * 4)) * 0.08F : 0, yaw = 0, squash = 1;
        for (Hop h : hops) {
            if (time < h.start) break;
            if (h.to.x != h.from.x || h.to.z != h.from.z) yaw = (float) Mth.atan2(h.to.x - h.from.x, h.to.z - h.from.z);
            float t = Mth.clamp((time - h.start) / h.length * 1.2F, 0, 1);
            hop = Mth.sin(t * Mth.PI) * 0.7F;
            squash = 1 - 0.25F * Mth.sin(phase(time, h.start + h.length / 1.2F, 0.16F) * Mth.PI);
        }
        if (time > arrive + 0.2F) yaw = Mth.lerp(smooth(phase(time, arrive + 0.2F, 0.4F)), yaw, 0);
        SceneMesh mesh = new SceneMesh();
        mesh.pose.translation(at.x, at.y + hop + 0.02F, at.z + 0.12F).rotateY(yaw).scale(1.25F, 1.25F * squash, 1.25F);
        mesh.solid(-0.13F, 0, -0.07F, -0.02F, 0.16F, 0.07F, 0x2A2734);
        mesh.solid(0.02F, 0, -0.07F, 0.13F, 0.16F, 0.07F, 0x2A2734);
        mesh.solid(-0.16F, 0.16F, -0.1F, 0.16F, 0.42F, 0.1F, 0x1F9A58);
        mesh.solid(-0.05F, 0.18F, 0.1F, 0.05F, 0.42F, 0.115F, 0xFFFFFF);
        mesh.solid(-0.03F, 0.34F, 0.11F, 0.03F, 0.39F, 0.13F, 0xD42C3A);
        mesh.solid(-0.24F, 0.2F, -0.06F, -0.16F, 0.41F, 0.06F, 0x177A44);
        mesh.solid(0.16F, 0.2F, -0.06F, 0.24F, 0.41F, 0.06F, 0x177A44);
        mesh.solid(-0.17F, 0.42F, -0.16F, 0.17F, 0.72F, 0.16F, 0xFFD8A8);
        mesh.solid(-0.12F, 0.57F, 0.16F, -0.05F, 0.64F, 0.17F, 0x1C1712);
        mesh.solid(0.05F, 0.57F, 0.16F, 0.12F, 0.64F, 0.17F, 0x1C1712);
        mesh.solid(-0.13F, 0.48F, 0.16F, 0.13F, 0.53F, 0.19F, 0xF4F4F4);
        mesh.solid(-0.27F, 0.72F, -0.27F, 0.27F, 0.76F, 0.27F, 0x1C1A26);
        mesh.solid(-0.17F, 0.76F, -0.17F, 0.17F, 0.83F, 0.17F, 0xD42C3A);
        mesh.solid(-0.17F, 0.83F, -0.17F, 0.17F, 1.02F, 0.17F, 0x2E2A3C);
        mesh.draw();
    }

    private void drawDie(float time) {
        if (time < ROLL) return;
        float t = phase(time, ROLL, LAND - ROLL), left = (1 - t) * (1 - t), size = 0.52F * Mth.lerp(phase(t, 0, 0.3F), 0.4F, 1);
        float height = t < 0.5F ? Mth.lerp(t * 2, 1.4F, 0) + 2.4F * Mth.sin(t * 2 * Mth.PI) : t < 0.8F ? 0.9F * Mth.sin((t - 0.5F) / 0.3F * Mth.PI) : 0.25F * Mth.sin((t - 0.8F) / 0.2F * Mth.PI);
        SceneMesh mesh = new SceneMesh();
        mesh.pose.translation(Mth.lerp(easeOut(t), TycoonLayout.CHEST_X, TycoonLayout.TRAY_X), TycoonLayout.TRAY_Y + size + height + 0.25F * size * Mth.sin(Math.min(1, left * 4) * Mth.PI),
                TycoonLayout.TRAY_Z + 0.4F * Mth.sin(t * Mth.PI)).rotateY(0.3F + left * 5).rotateX(left * 17).rotateZ(left * 11).scale(size);
        int top = game.roll(), front = top == 2 || top == 5 ? 1 : 2, side = 1;
        while (side == top || side == 7 - top || side == front || side == 7 - front) side++;
        float[][] uv = {pips(top), pips(7 - top), pips(front), pips(7 - front), pips(side), pips(7 - side)};
        mesh.faces(-1, -1, -1, 1, 1, 1, 0xFFFFFF, uv);
        RenderSystem.setShaderTexture(0, DICE);
        mesh.draw();
        RenderSystem.setShaderTexture(0, InventoryMenu.BLOCK_ATLAS);
    }

    private void drawCoins(float time) {
        SceneMesh mesh = new SceneMesh();
        for (int branch = 0; branch < BoardData.FORKS.length; branch++) {
            Vector3f fork = TycoonLayout.tile(BoardData.FORKS[branch]);
            mesh.pose.translation(fork.x, fork.y + 1.5F + 0.1F * Mth.sin(time * 3 + branch), fork.z).rotateY(time * 3).rotateX(Mth.HALF_PI).translate(0, -0.05F, 0);
            mesh.coin(0.24F, 0.1F, 0xFFFFFF);
        }
        float t = time - arrive;
        for (int i = 0; i < 28 && t > 0; i++) {
            float life = t - i * 0.05F;
            if (life <= 0 || life > 1.5F) continue;
            float angle = i * 2.4F, speed = 0.7F + i % 4 * 0.3F, y = TycoonLayout.CHEST_Y + 1.2F + 5 * life - 5 * life * life;
            if (y < 0.1F) continue;
            mesh.pose.translation(TycoonLayout.CHEST_X + Mth.cos(angle) * speed * life, y, TycoonLayout.CHEST_Z + Mth.sin(angle) * speed * life).rotateX(life * 9 + i).rotateZ(life * 5);
            mesh.coin(0.17F, 0.07F, 0xFFFFFF);
        }
        mesh.draw();
    }

    private static float[] pips(int face) {
        return new float[]{(face - 1) / 6F, 0, face / 6F, 1};
    }

    private static int tileColor(LootRarity rarity, float time, int node) {
        return switch (rarity) {
            case COMMON -> 0xD8D0C4;
            case LEGENDARY -> Draw.mix(rarity.color, Mth.hsvToRgb(Mth.positiveModulo(time * 0.25F + node * 0.07F, 1), 0.75F, 1) & 0xFFFFFF, 0.45F);
            default -> rarity.color & 0xFFFFFF;
        };
    }

    private void drawLights(BoardData board, float time) {
        RenderSystem.depthMask(false);
        Vector3f pawn = position(time);
        SceneMesh borders = new SceneMesh();
        for (int node = 0; node < BoardData.NODES; node++) {
            int color = Draw.argb(Draw.mix(tileColor(board.cell(node).rarity(), time, node), 0xFFFFFF, 0.2F), 1);
            borders.frame(TycoonLayout.x(node), TycoonLayout.z(node), TycoonLayout.y(node) + 0.015F, 0.37F, 0.42F, color, color);
        }
        borders.disc(pawn.x, pawn.y + 0.03F, pawn.z + 0.12F, 0.34F, 0x90000000);
        for (Vector3f step : bridge) {
            borders.frame(step.x, step.z, step.y + 0.01F, 0.41F, 0.46F, 0xFFFFF8D0, 0xFFFFE070);
            borders.disc(step.x, -0.32F, step.z, 0.6F, 0x50000020);
        }
        borders.draw();

        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        SceneMesh neon = new SceneMesh();
        for (int node = 0; node < BoardData.NODES; node++) neonTile(neon, board, node, time);
        for (int i = 0; i < bridge.size(); i++) {
            Vector3f step = bridge.get(i);
            float pulse = Mth.square(Math.max(0, Mth.sin(time * 4 - i % TycoonLayout.BRIDGE_STEPS * 0.7F)));
            float near = Math.max(0, 1 - pawn.distance(step) / 1.2F);
            neon.frame(step.x, step.z, step.y + 0.02F, 0, 0.45F, Draw.argb(0xFFF0A0, 0.35F * pulse + 0.7F * near), Draw.argb(0xFFC040, 0.25F * pulse + 0.5F * near));
            neon.frame(step.x, step.z, step.y - 0.44F, 0.44F, 0.75F, 0x90FFB030, 0x00FF9010);
        }
        shockwaves(neon, time);
        neon.draw();

        RenderSystem.setShaderTexture(0, GLOW);
        SceneMesh glows = new SceneMesh();
        ambience(glows, board, time);
        trail(glows, time);
        fireworks(glows, time);
        glows.draw();
        RenderSystem.defaultBlendFunc();
        RenderSystem.depthMask(true);
    }

    private void neonTile(SceneMesh neon, BoardData board, int node, float time) {
        LootRarity rarity = board.cell(node).rarity();
        float x = TycoonLayout.x(node), y = TycoonLayout.y(node), z = TycoonLayout.z(node), power = INTENSITY[rarity.ordinal()] * (0.85F + 0.15F * Mth.sin(time * 3 + node));
        int color = tileColor(rarity, time, node), bright = Draw.argb(color, power);
        neon.frame(x, z, y + 0.02F, 0.4F, 0.6F, bright, color);
        neon.frame(x, z, y + 0.02F, 0.1F, 0.4F, color, bright);
        if (rarity == LootRarity.LEGENDARY) neon.column(x, z, y, 0.42F, 1 + 0.25F * Mth.sin(time * 4 + node), Draw.argb(color, 0.4F));
        if (time >= lapTime) {
            float wave = phase(time, lapTime + node * 0.02F, 0.5F);
            if (wave > 0 && wave < 1) neon.column(x, z, y, 0.45F, 2.2F * Mth.sin(wave * Mth.PI), Draw.argb(0xFFF0B0, 0.7F * (1 - wave)));
        }
        if (node == path[path.length - 1] && time >= arrive) neon.column(x, z, y, 0.45F, 4 * easeOut(phase(time, arrive, 0.5F)), Draw.argb(Draw.mix(color, 0xFFFFFF, 0.3F), 0.75F));
    }

    private void shockwaves(SceneMesh neon, float time) {
        float die = phase(time, LAND, 0.6F);
        if (die > 0 && die < 1) {
            neon.ring(TycoonLayout.TRAY_X, TycoonLayout.TRAY_Y + 0.03F, TycoonLayout.TRAY_Z, 1.3F * easeOut(die), 0.4F, Draw.argb(0xFFE080, 1 - die));
        }
        for (int i = 0; i < hops.size(); i++) {
            Hop hop = hops.get(i);
            float t = phase(time, hop.start + hop.length / 1.2F, 0.45F);
            if (t <= 0 || t >= 1) continue;
            float reach = i == hops.size() - 1 ? 2.4F : 0.9F;
            neon.ring(hop.to.x, hop.to.y + 0.04F, hop.to.z, 0.2F + reach * easeOut(t), 0.35F, Draw.argb(hop.length == BRIDGE_STEP ? 0xFFD050 : 0xFFFFFF, 0.8F * (1 - t)));
        }
    }

    private void ambience(SceneMesh glows, BoardData board, float time) {
        float pitch = PITCH * Mth.DEG_TO_RAD;
        for (float[] lamp : TycoonLayout.LAMPS) {
            glows.sprite(lamp[0], 2.3F, lamp[1], 1.7F, pitch, 0xA0FFD070);
            glows.sprite(lamp[0], 2.3F, lamp[1], 4.2F, pitch, 0x30FFA040);
        }
        for (int node = 0; node < BoardData.NODES; node++) {
            LootRarity rarity = board.cell(node).rarity();
            glows.sprite(TycoonLayout.x(node), TycoonLayout.y(node) + 0.45F, TycoonLayout.z(node), 1.1F, pitch, Draw.argb(tileColor(rarity, time, node), INTENSITY[rarity.ordinal()] * 0.7F));
            if (rarity != LootRarity.LEGENDARY) continue;
            for (int i = 0; i < 5; i++) {
                float life = Mth.positiveModulo(time * 0.7F + i * 0.2F + node * 0.13F, 1), angle = i * 2.4F + time;
                glows.sprite(TycoonLayout.x(node) + 0.42F * Mth.cos(angle), TycoonLayout.y(node) + life * 1.3F, TycoonLayout.z(node) + 0.42F * Mth.sin(angle), 0.16F, pitch, Draw.argb(0xFFF4C0, 1 - life));
            }
        }
        for (int i = 0; i < 70; i++) {
            float x = -11 + Mth.positiveModulo(i * 7.31F + time * (0.15F + i % 3 * 0.08F), 32), z = -9 + Mth.positiveModulo(i * 4.77F, 20);
            float y = 0.6F + i % 7 * 0.55F + 0.35F * Mth.sin(time * 1.2F + i);
            glows.sprite(x + 0.5F * Mth.sin(time * 0.6F + i), y, z, 0.14F + i % 3 * 0.05F, pitch, Draw.argb(i % 4 == 0 ? 0xC8FF90 : 0xFFDC80, 0.45F + 0.4F * Mth.sin(time * 2.4F + i * 1.7F)));
        }
    }

    private void trail(SceneMesh glows, float time) {
        float pitch = PITCH * Mth.DEG_TO_RAD;
        if (time > WALK && time < arrive + 0.4F) {
            for (int i = 1; i <= 9; i++) {
                Vector3f p = position(Math.max(WALK, time - i * 0.045F));
                float fade = 1 - i / 10F;
                glows.sprite(p.x + 0.08F * Mth.sin(i * 5F), p.y + 0.35F, p.z + 0.12F, 0.5F * fade, pitch, Draw.argb(i % 2 == 0 ? 0xFFD860 : 0x70FFB0, 0.55F * fade));
            }
        }
        float landed = time - LAND;
        if (landed > 0 && landed < 0.7F) {
            for (int i = 0; i < 16; i++) {
                float angle = Mth.TWO_PI * i / 16, r = 0.5F + 1.1F * easeOut(landed / 0.7F);
                glows.sprite(TycoonLayout.TRAY_X + Mth.cos(angle) * r, TycoonLayout.TRAY_Y + 0.2F + 2 * landed - 3 * landed * landed, TycoonLayout.TRAY_Z + Mth.sin(angle) * r * 0.8F, 0.28F, pitch, Draw.argb(0xFFE890, 1 - landed / 0.7F));
            }
        }
    }

    private void fireworks(SceneMesh glows, float time) {
        float pitch = PITCH * Mth.DEG_TO_RAD;
        Vector3f center = hops.getLast().to;
        for (int burst = 0; burst < bursts(); burst++) {
            float life = time - arrive - 0.25F - burst * 0.3F;
            if (life < 0 || life > 1.1F) continue;
            float cx = center.x + (burst % 2 == 0 ? -1 : 1) * (1.2F + burst * 0.7F), cy = center.y + 1.8F + burst % 3 * 0.6F, cz = center.z - 1 - burst % 2;
            int color = burst % 2 == 0 ? tileColor(landedRarity(), time, burst) : CONFETTI[burst % CONFETTI.length];
            glows.sprite(cx, cy, cz, 3 * (1 - life / 1.1F), pitch, Draw.argb(color, 0.5F * (1 - life / 1.1F)));
            for (int i = 0; i < 30; i++) {
                float a = i * 2.399F, h = 1 - 2 * (i + 0.5F) / 30, ring = Mth.sqrt(1 - h * h), r = 1.9F * easeOut(life / 1.1F);
                for (int tail = 0; tail < 3; tail++) {
                    float k = r * (1 - tail * 0.1F);
                    glows.sprite(cx + Mth.cos(a) * ring * k, cy + h * k - 0.8F * life * life, cz + Mth.sin(a) * ring * k, 0.26F - tail * 0.06F, pitch, Draw.argb(tail == 0 ? 0xFFFFFF : color, (1 - life / 1.1F) * (1 - tail * 0.25F)));
                }
            }
        }
    }

    private void confetti(GuiGraphics g, float time) {
        for (int i = 0; i < 90; i++) {
            float x = i * 61.7F % (W + 80) - 40 + 8 * Mth.sin(time * 3 + i), y = -20 - i * 23 % 120 + time * (55 + i % 5 * 12);
            if (y < -10 || y > H + 10) continue;
            int half = Math.max(1, Math.round(2 * Math.abs(Mth.cos(time * 6 + i))));
            g.fill((int) x - half, (int) y - 1, (int) x + half, (int) y + 2, 0xFF000000 | CONFETTI[i % CONFETTI.length]);
        }
    }

    private void drawChest(PoseStack pose, MultiBufferSource.BufferSource buffers, float time) {
        String animation = time > arrive + REVEAL ? "reward" : time < ROLL || time >= WALK ? "idle_open" : "roll_" + game.roll();
        float seconds = time > arrive + REVEAL ? time - arrive - REVEAL : time < ROLL ? time : time >= WALK ? time - WALK : time - ROLL;
        pose.pushPose();
        float size = TycoonLayout.CHEST_SIZE;
        pose.translate(TycoonLayout.CHEST_X - size / 2, TycoonLayout.CHEST_Y, TycoonLayout.CHEST_Z - size / 2);
        pose.scale(size, size, size);
        ChestModels.render(game.chest(), animation, seconds, Direction.SOUTH, pose, buffers, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    private void drawItems(PoseStack pose, MultiBufferSource.BufferSource buffers, BoardData board, float time) {
        Vector3f pawn = position(time);
        for (int node = 0; node < BoardData.NODES; node++) {
            float x = TycoonLayout.x(node), z = TycoonLayout.z(node);
            float near = Mth.clamp(Mth.sqrt(Mth.square(x - pawn.x) + Mth.square(z - pawn.z)) * 1.4F - 0.5F, 0, 1);
            float scale = 0.68F * near;
            if (time >= lapTime) scale *= back(phase(time, lapTime + node * 0.015F, 0.35F));
            if (scale < 0.03F) continue;
            Reward reward = board.cell(node);
            pose.pushPose();
            pose.translate(x, TycoonLayout.y(node) + 0.42F + 0.04F * Mth.sin(time * 2.5F + node), z);
            pose.mulPose(Axis.XP.rotationDegrees(-PITCH));
            pose.scale(scale, scale, scale);
            pose.pushPose();
            pose.scale(1, 1, 0.5F);
            minecraft.getItemRenderer().renderStatic(reward.stack(), ItemDisplayContext.GUI, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, buffers, minecraft.level, 0);
            pose.popPose();
            if (reward.stack().getCount() > 1) {
                Component text = Component.literal("x" + reward.stack().getCount());
                pose.translate(0.62F, -0.12F, 0.45F);
                pose.scale(0.048F, -0.048F, 0.048F);
                font.drawInBatch8xOutline(text.getVisualOrderText(), -font.width(text), 0, 0xFF5CF0FF, 0xFF10263A, pose.last().pose(), buffers, LightTexture.FULL_BRIGHT);
            }
            pose.popPose();
        }
    }

    private void hud(GuiGraphics g, float time) {
        int done = 0;
        for (int i = 1; i < arrivals.length; i++) if (time >= arrivals[i]) done = i;
        boolean rolled = time >= LAND;
        int face = rolled ? game.roll() : 1 + (int) (time * 14) % BoardData.DIE;
        float x = W / 2F, y = H - 34;
        Draw.glow(g, x, y, 74 + 6 * Mth.sin(time * 5), 0xFFC040, 0.6F);
        Draw.texture(g, BADGE, x - 18, y - 18, 36, 36, 0, 0, 48, 48, 48, 48);
        if (time >= ROLL) Draw.texture(g, DICE, x - 9, y - 9, 18, 18, (face - 1) * 16, 0, 16, 16, 96, 16);
        g.fill((int) x - 26, H - 15, (int) x + 26, H - 3, 0xD0140C08);
        Draw.centered(g, Component.literal(rolled ? done + "/" + game.roll() : "?"), x, H - 13, 1, 0xFFFFF2C8);
    }

    private void banner(GuiGraphics g, String key, float t) {
        if (t <= 0) return;
        Component text = Component.translatable("screen.trove_of_wonders." + key);
        int half = font.width(text) / 2 + 10;
        g.fill(W / 2 - half, 22, W / 2 + half, 40, Draw.argb(0x8A1420, t));
        g.renderOutline(W / 2 - half, 22, half * 2, 18, Draw.argb(0xFFD468, t));
        Draw.centered(g, text, W / 2F, 27, 1, Draw.argb(0xFFF2C8, t));
    }

    private void hoverName(GuiGraphics g, BoardData board, float mouseX, float mouseY) {
        Matrix4f full = new Matrix4f(projection).mul(view);
        int hovered = -1;
        float best = 14 * 14;
        for (int node = 0; node < BoardData.NODES; node++) {
            Vector3f p = full.transformProject(TycoonLayout.tile(node).add(0, 0.25F, 0));
            float distance = Mth.square(canvasX((p.x + 1) / 2) - mouseX) + Mth.square(canvasY((1 - p.y) / 2) - mouseY);
            if (distance >= best) continue;
            best = distance;
            hovered = node;
        }
        if (hovered < 0) return;
        Component name = name(board.cell(hovered));
        float half = font.width(name) / 2F + 4, x = Mth.clamp(mouseX, half + 2, Math.max(half + 2, W - half - 2)), y = Math.max(16, mouseY - 6);
        g.pose().pushPose();
        g.pose().translate(0, 0, 320);
        g.fill((int) (x - half), (int) y - 14, (int) (x + half), (int) y, 0xE0100818);
        Draw.centered(g, name, x, y - 11, 1, 0xFF000000 | board.cell(hovered).rarity().color);
        g.pose().popPose();
    }
}
