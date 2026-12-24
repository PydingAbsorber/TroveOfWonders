package com.pyding.trove.client.screen;

import com.pyding.trove.client.Draw;
import com.pyding.trove.loot.ChestLoot;
import com.pyding.trove.loot.LootManager;
import com.pyding.trove.loot.LootRarity;
import com.pyding.trove.loot.Reward;
import com.pyding.trove.network.OpenGamePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

import java.util.List;

public class CasinoScreen extends MinigameScreen {
    private static final ResourceLocation BACKGROUND = Draw.gui("casino"), BALL = Draw.gui("lever_ball"), BULB = Draw.gui("bulb");
    private static final float AUTO_PULL = 20, SELF_PULL = 0.8F;
    private static final int REEL_Y = 58, REEL_W = 48, REEL_H = 62, CELL = 31;
    private static final float[] SPIN = {2.0F, 3.0F, 4.2F};
    private static final int[] ROD = {0xFF39424E, 0xFFB9C6D4, 0xFFFFFFFF, 0xFF8E9BAA, 0xFF39424E};
    private static final int[] PASS = {26, 40, 56};

    private final Reward[][] strips = new Reward[3][];
    private final boolean jackpot = game.value() > 1;
    private float pulledAt = -1;

    public CasinoScreen(OpenGamePayload game) {
        super(game, "casino");
        List<ChestLoot.Entry> pool = LootManager.getClient(game.chest()).entries();
        for (int reel = 0; reel < 3; reel++) {
            strips[reel] = new Reward[PASS[reel] + 3];
            for (int i = 0; i < strips[reel].length; i++) {
                if (i == PASS[reel] || pool.isEmpty()) strips[reel][i] = game.items().get(reel);
                else {
                    ChestLoot.Entry entry = pool.get(random.nextInt(pool.size()));
                    strips[reel][i] = new Reward(entry.stack(), entry.rarity());
                }
            }
        }
    }

    @Override
    protected float duration() {
        return pulledAt < 0 ? AUTO_PULL + 30 : pulledAt + SPIN[2] + (jackpot ? 5.5F : 3.6F);
    }

    private boolean overLever(float x, float y) {
        return x >= 242 && x <= 282 && y >= 40 && y <= 130;
    }

    @Override
    protected boolean clicked(float x, float y) {
        if (pulledAt >= 0 || now() < 0.4F || !overLever(x, y)) return false;
        pull();
        return true;
    }

    private void pull() {
        pulledAt = now();
        sound(SoundEvents.LEVER_CLICK, 1, 0.7F);
        sound(SoundEvents.PISTON_EXTEND, 0.4F, 1.3F);
    }

    @Override
    protected void step(float time) {
        if (pulledAt < 0) {
            if (time >= AUTO_PULL || isAuto() && time >= SELF_PULL) pull();
            return;
        }
        float t = time - pulledAt;
        for (int reel = 0; reel < 3; reel++) {
            if (t < SPIN[reel] && (int) position(reel, t) != (int) position(reel, t - 0.05F)) sound(SoundEvents.NOTE_BLOCK_HAT.value(), 0.25F, 1.1F + reel * 0.2F);
            if (at(pulledAt + SPIN[reel])) {
                sound(SoundEvents.NOTE_BLOCK_BELL.value(), 0.8F, 0.8F + reel * 0.25F);
                sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 0.4F, 1.4F);
            }
        }
        if (at(pulledAt + SPIN[2] + 0.4F)) {
            if (jackpot) sound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1, 1);
            else sound(SoundEvents.PLAYER_LEVELUP, 0.6F, 1.1F);
        }
        if (jackpot && t > SPIN[2] + 0.4F && random.nextInt(3) == 0) sound(SoundEvents.EXPERIENCE_ORB_PICKUP, 0.4F, 0.8F + random.nextFloat() * 0.8F);
    }

    private float position(int reel, float t) {
        float k = Mth.clamp(t / SPIN[reel], 0, 1);
        float cruise = 0.45F, speed = 2 / (1 + cruise);
        float eased = k < cruise ? speed * k : 1 - speed * (1 - k) * (1 - k) / (2 * (1 - cruise));
        return eased * PASS[reel] * Mth.lerp(phase(t, 0, 0.25F), 0.4F, 1);
    }

    @Override
    protected void draw(GuiGraphics g, float time, float mouseX, float mouseY) {
        Draw.texture(g, BACKGROUND, 0, 0, W, H);
        float t = pulledAt < 0 ? -1 : time - pulledAt;
        float win = pulledAt < 0 ? 0 : phase(t, SPIN[2] + 0.3F, 0.4F);
        for (int reel = 0; reel < 3; reel++) reel(g, reel, Math.max(0, t), time);
        bulbs(g, time, win);
        lever(g, t, time, mouseX, mouseY);

        Component sign = pulledAt < 0 && (int) (time * 2) % 4 != 3 ? Component.translatable("screen.trove_of_wonders.pull") : title;
        int signColor = 0xFFE066;
        if (win > 0 && jackpot) {
            sign = Component.translatable("screen.trove_of_wonders.jackpot", game.value());
            signColor = (int) (time * 8) % 2 == 0 ? 0xFFFFFF : 0xFFC02E;
        }
        float fit = Math.min(jackpot && win > 0 ? 1.6F : 1.2F, 168F / font.width(sign));
        Draw.glow(g, 156, 29, 120, signColor, 0.18F);
        Draw.centered(g, sign, 156, 29 - 4 * fit, fit, 0xFF000000 | signColor);
        if (win > 0) prizes(g, time, win);
        if (jackpot && win > 0) coins(g, t - SPIN[2] - 0.3F);
    }

    private void reel(GuiGraphics g, int reel, float t, float time) {
        int x = 80 + reel * 52;
        float p = position(reel, t);
        clip(g, x + 1, REEL_Y + 1, REEL_W - 2, REEL_H - 2);
        int base = (int) p;
        for (int k = base - 1; k <= base + 2; k++) {
            Reward reward = strips[reel][Math.floorMod(k, strips[reel].length)];
            float y = REEL_Y + REEL_H / 2F + (p - k) * CELL;
            Draw.glow(g, x + REEL_W / 2F, y, 30, reward.rarity() == LootRarity.COMMON ? 0x9A9A9A : reward.rarity().color, 0.25F);
            Draw.item(g, reward.stack(), x + REEL_W / 2F, y, 1.5F, 0, false);
        }
        unclip(g);
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        g.fillGradient(x + 1, REEL_Y + 1, x + REEL_W - 1, REEL_Y + 19, 0xC0140A08, 0x00140A08);
        g.fillGradient(x + 1, REEL_Y + REEL_H - 19, x + REEL_W - 1, REEL_Y + REEL_H - 1, 0x00140A08, 0xC0140A08);
        if (pulledAt >= 0 && t >= SPIN[reel]) {
            float flash = 1 - phase(t, SPIN[reel], 0.35F);
            int color = game.items().get(reel).rarity().color;
            g.fill(x + 1, REEL_Y + 1, x + REEL_W - 1, REEL_Y + REEL_H - 1, Draw.argb(0xFFFFFF, flash * 0.6F));
            g.renderOutline(x, REEL_Y, REEL_W, REEL_H, Draw.argb(color, 0.6F + 0.4F * Mth.sin(time * 6 + reel)));
        }
        g.flush();
        g.pose().popPose();
    }

    private void bulbs(GuiGraphics g, float time, float win) {
        int step = (int) (time * (win > 0 ? 12 : pulledAt >= 0 ? 8 : 3));
        for (int i = 0; i < 18; i++) {
            boolean on = win > 0 && jackpot ? step % 2 == 0 : (i + step) % 3 == 0;
            int x = 66 + i * 10;
            for (int row = 0; row < 2; row++) {
                int y = row == 0 ? 43 : 129;
                if (on) Draw.glow(g, x + 4, y + 3, 16, 0xFFD060, 0.5F);
                Draw.texture(g, BULB, x, y - 1, 8, 8, on ? 8 : 0, 0, 8, 8, 16, 8);
            }
        }
    }

    private void lever(GuiGraphics g, float t, float time, float mouseX, float mouseY) {
        float down = t < 0 ? 0 : t < 0.25F ? smooth(t / 0.25F) : 1 - easeOut(phase(t, 0.35F, 0.6F));
        float pivotY = 92, tipY = Mth.lerp(down, 58, 122), x = 259;
        boolean hover = pulledAt < 0 && overLever(mouseX, mouseY);
        int top = (int) Math.min(pivotY, tipY), bottom = (int) Math.max(pivotY, tipY);
        g.pose().pushPose();
        g.pose().translate(0, 0, 200);
        for (int i = 0; i < ROD.length; i++) g.fill((int) x - 2 + i, top, (int) x - 1 + i, bottom, ROD[i]);
        Draw.texture(g, BALL, x - 7.5F, pivotY - 8, 16, 16, 16, 0, 16, 16, 32, 16);
        if (pulledAt < 0) Draw.glow(g, x, tipY, hover ? 46 : 34 + 6 * Mth.sin(time * 5), 0xFF4040, 0.6F);
        float size = hover ? 20 : 17;
        Draw.texture(g, BALL, x + 0.5F - size / 2, tipY - size / 2, size, size, 0, 0, 16, 16, 32, 16);
        g.pose().popPose();
    }

    private void prizes(GuiGraphics g, float time, float win) {
        g.pose().pushPose();
        g.pose().translate(0, 0, 220);
        for (int i = 0; i < 3; i++) {
            Reward reward = game.items().get(i).multiplied(game.value());
            float x = 116 + i * 40;
            Draw.glow(g, x, 150, 34, reward.rarity().color, 0.7F * win);
            Draw.item(g, reward.stack(), x, 150 - 14 * (1 - win), back(win), 0, true);
        }
        if (!jackpot) {
            g.pose().popPose();
            return;
        }
        float cx = 156, cy = 89;
        for (int i = 0; i < 14; i++) {
            float a = time * 0.8F + Mth.TWO_PI * i / 14;
            Draw.beam(g, cx, cy, 2, cx + Mth.cos(a) * 130, cy + Mth.sin(a) * 90, 14, 0xFFC02E, 0.3F * win);
        }
        g.pose().popPose();
    }

    private void coins(GuiGraphics g, float t) {
        clip(g, 0, 0, W, H);
        g.pose().pushPose();
        g.pose().translate(0, 0, 400);
        for (int i = 0; i < 70; i++) {
            float life = t - i * 0.045F;
            if (life < 0) continue;
            float vx = (i * 0.618F % 1 - 0.5F) * 170, vy = -120 - i * 29 % 70;
            float x = 156 + vx * life, y = 110 + vy * life + 150 * life * life;
            float spin = Math.abs(Mth.cos(life * 9 + i));
            int w = Math.max(1, Math.round(3 * spin));
            g.fill((int) x - w, (int) y - 3, (int) x + w, (int) y + 3, 0xFFB87810);
            g.fill((int) x - w, (int) y - 3, (int) x + w - 1, (int) y + 2, 0xFFFFD84A);
        }
        g.pose().popPose();
        unclip(g);
    }
}
