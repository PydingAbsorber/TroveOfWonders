package com.pyding.trove.client.screen;

import com.pyding.trove.client.Draw;
import com.pyding.trove.loot.Reward;
import com.pyding.trove.network.OpenGamePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

public class WaterScreen extends MinigameScreen {
    private static final ResourceLocation BACKGROUND = Draw.gui("water"), BUBBLE = Draw.gui("bubble"), POP = Draw.gui("bubble_pop");
    private static final float BURST = 1.1F, FLIGHT = 1.4F, CHEST_X = 160, CHEST_Y = 166;

    private final int count;
    private final float[] homeX, homeY, popAt, launchAt;
    private final float lastPop;

    public WaterScreen(OpenGamePayload game) {
        super(game, "water");
        count = game.items().size();
        homeX = new float[count];
        homeY = new float[count];
        popAt = new float[count];
        launchAt = new float[count];
        placeBubbles();
        int[] order = new int[count];
        for (int i = 0; i < count; i++) {
            order[i] = i;
            launchAt[i] = BURST + random.nextFloat() * 0.35F;
        }
        for (int i = count - 1; i > 0; i--) {
            int j = random.nextInt(i + 1), swap = order[i];
            order[i] = order[j];
            order[j] = swap;
        }
        float t = BURST + FLIGHT + 1.1F;
        int left = count - 1;
        for (int index : order) {
            if (index == game.value()) continue;
            popAt[index] = t;
            t += left <= 4 ? 0.55F + (4 - left) * 0.18F : 0.3F + random.nextFloat() * 0.16F;
            left--;
        }
        lastPop = t;
        popAt[game.value()] = t + 1.3F;
    }

    private void placeBubbles() {
        for (int i = 0; i < count; i++) {
            float best = -1;
            for (int attempt = 0; attempt < 40; attempt++) {
                float x = 24 + random.nextFloat() * (W - 48), y = 34 + random.nextFloat() * 78;
                float nearest = Float.MAX_VALUE;
                for (int j = 0; j < i; j++) nearest = Math.min(nearest, Mth.square(x - homeX[j]) + Mth.square(y - homeY[j]));
                if (nearest > best) {
                    best = nearest;
                    homeX[i] = x;
                    homeY[i] = y;
                }
            }
        }
    }

    @Override
    protected float duration() {
        return lastPop + 4F;
    }

    @Override
    protected void step(float time) {
        if (at(0.2F)) sound(SoundEvents.CHEST_OPEN, 0.7F, 0.8F);
        if (at(BURST)) {
            sound(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 1, 1);
            sound(SoundEvents.PLAYER_SPLASH, 0.6F, 1.2F);
        }
        for (float pop : popAt) if (at(pop)) sound(SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, 1, 0.8F + random.nextFloat() * 0.5F);
        if (at(popAt[game.value()])) rewardSound(game.items().get(game.value()));
    }

    @Override
    protected void draw(GuiGraphics g, float time, float mouseX, float mouseY) {
        Draw.texture(g, BACKGROUND, 0, 0, W, H);
        clip(g, 0, 0, W, H);
        for (int i = 0; i < 26; i++) {
            float speed = 9 + i * 7 % 13, y = H - (time * speed + i * 37) % (H + 20), x = (i * 53 + 17) % W + 3 * Mth.sin(time * 2 + i);
            float size = 3 + i % 4;
            Draw.texture(g, BUBBLE, x, y, size, size, 0, 0, 32, 32, 32, 32);
        }
        title(g, 6);
        boolean opening = time < 1.5F;
        Draw.glow(g, CHEST_X, CHEST_Y - 14, 90, 0x60E8FF, 0.45F * phase(time, 0.6F, 0.8F));
        Draw.chest(g, game.chest(), opening ? "open" : "idle_open", opening ? time : time - 1.5F, CHEST_X, CHEST_Y, 34, 0);
        g.pose().pushPose();
        g.pose().translate(0, 0, 150);
        for (int i = 0; i < count; i++) bubble(g, i, time);
        for (int i = 0; i < 22; i++) {
            float t = phase(time, BURST + i * 0.03F, 1.1F);
            if (t <= 0 || t >= 1) continue;
            float a = -Mth.HALF_PI + (i * 0.618F % 1 - 0.5F) * 2.6F, r = 70 * easeOut(t), size = (4 + i % 5) * (1 - t * 0.5F);
            Draw.texture(g, BUBBLE, CHEST_X + Mth.cos(a) * r, CHEST_Y - 22 + Mth.sin(a) * r, size, size, 0, 0, 32, 32, 32, 32);
        }
        g.pose().popPose();
        present(g, game.items().get(game.value()), W / 2F, 76, phase(time, popAt[game.value()], 0.5F), time);
        unclip(g);
    }

    private void bubble(GuiGraphics g, int i, float time) {
        float flight = phase(time, launchAt[i], FLIGHT);
        if (flight <= 0) return;
        Reward reward = game.items().get(i);
        boolean winner = i == game.value();
        float t = easeOut(flight);
        float bob = time * 1.7F + i * 1.3F;
        float x = Mth.lerp(t, CHEST_X, homeX[i] + 3 * Mth.sin(bob)), y = Mth.lerp(t, CHEST_Y - 24, homeY[i] + 3 * Mth.cos(bob * 0.8F));
        float size = 28 * (0.3F + 0.7F * t);
        if (winner) {
            float centre = smooth(phase(time, lastPop + 0.1F, 0.9F));
            x = Mth.lerp(centre, x, W / 2F);
            y = Mth.lerp(centre, y, 76);
            size += 24 * centre;
        }
        float popped = time - popAt[i];
        if (popped < 0) {
            float shiver = popped > -0.35F ? Mth.sin(time * 70) * 1.2F : 0;
            Draw.glow(g, x, y, size * 1.5F, reward.rarity().color, 0.28F);
            Draw.item(g, reward.stack(), x + shiver, y, size / 28F, 4 * Mth.sin(bob), true);
            g.pose().pushPose();
            g.pose().translate(0, 0, 120);
            float squash = 1 + 0.04F * Mth.sin(time * 5 + i);
            Draw.texture(g, BUBBLE, x + shiver - size * squash / 2, y - size / squash / 2, size * squash, size / squash, 0, 0, 32, 32, 32, 32);
            g.pose().popPose();
        } else {
            if (popped < 0.25F) {
                float s = size * (1 + popped * 2.4F);
                Draw.texture(g, POP, x - s / 2, y - s / 2, s, s, 0, 0, 32, 32, 32, 32);
            }
            if (!winner && popped < 0.6F) {
                float k = popped / 0.6F;
                Draw.item(g, reward.stack(), x, y + 26 * k * k, 1 - k, 90 * k, false);
            }
        }
    }
}
