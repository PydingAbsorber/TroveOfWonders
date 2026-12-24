package com.pyding.trove.client.screen;

import com.mojang.math.Axis;
import com.pyding.trove.client.Draw;
import com.pyding.trove.loot.Reward;
import com.pyding.trove.network.OpenGamePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

public class DesertScreen extends MinigameScreen {
    private static final ResourceLocation BACKGROUND = Draw.gui("desert"), POST = Draw.gui("scale_post"), BEAM = Draw.gui("scale_beam"), PAN = Draw.gui("scale_pan");
    private static final float START = 1.3F, DUEL = 1.9F;
    private static final float PIVOT_X = 160, PIVOT_Y = 66, ARM = 58;

    private record Duel(int left, int right, int heavy, boolean newOnRight) {}

    private final Duel[] duels;
    private final float end;

    public DesertScreen(OpenGamePayload game) {
        super(game, "desert");
        int n = game.items().size();
        int[] order = new int[n];
        for (int i = 0; i < n; i++) order[i] = i;
        for (int i = n - 1; i > 0; i--) {
            int j = random.nextInt(i + 1), swap = order[i];
            order[i] = order[j];
            order[j] = swap;
        }
        duels = new Duel[n - 1];
        int left = order[0], right = -1;
        for (int i = 1; i < n; i++) {
            boolean onRight = right < 0;
            if (onRight) right = order[i];
            else left = order[i];
            int heavy = right == game.value() ? 1 : left == game.value() ? -1 : random.nextBoolean() ? 1 : -1;
            duels[i - 1] = new Duel(left, right, heavy, onRight);
            if (heavy > 0) left = -1;
            else right = -1;
        }
        end = START + DUEL * duels.length;
    }

    @Override
    protected float duration() {
        return end + 3.6F;
    }

    @Override
    protected void step(float time) {
        if (at(0.1F)) sound(SoundEvents.BRUSH_SAND, 1, 0.7F);
        for (int i = 0; i < duels.length; i++) {
            float t = START + DUEL * i;
            if (at(t + 0.35F)) sound(SoundEvents.CHAIN_PLACE, 1, 0.8F);
            if (at(t + 1.15F)) sound(SoundEvents.ANVIL_LAND, 0.25F, 0.7F + i * 0.08F);
            if (at(t + 1.25F)) sound(SoundEvents.SAND_BREAK, 1, 0.8F);
        }
        if (at(end + 0.3F)) rewardSound(game.items().get(game.value()));
    }

    @Override
    protected void draw(GuiGraphics g, float time, float mouseX, float mouseY) {
        Draw.texture(g, BACKGROUND, 0, 0, W, H);
        clip(g, 0, 0, W, H);
        float flicker = 0.32F + 0.08F * Mth.sin(time * 13) + 0.05F * Mth.sin(time * 31);
        Draw.glow(g, 50, 146, 110, 0xFF8A20, flicker);
        Draw.glow(g, 272, 146, 110, 0xFF8A20, flicker);
        title(g, 20);

        int index = Mth.clamp((int) Math.floor((time - START) / DUEL), 0, duels.length - 1);
        Duel duel = duels[index];
        float t = time - START - DUEL * index;
        float tilt = tilt(index, t, time);

        Draw.texture(g, POST, PIVOT_X - 20, PIVOT_Y - 4, 40, 104);
        g.pose().pushPose();
        g.pose().translate(PIVOT_X, PIVOT_Y, 0);
        g.pose().mulPose(Axis.ZP.rotationDegrees(tilt));
        Draw.texture(g, BEAM, -66, -12, 132, 24);
        g.pose().popPose();
        float rad = tilt * Mth.DEG_TO_RAD;
        float dx = Mth.cos(rad) * ARM, dy = Mth.sin(rad) * ARM;
        pan(g, PIVOT_X - dx, PIVOT_Y - dy, duel, false, t, time);
        pan(g, PIVOT_X + dx, PIVOT_Y + dy, duel, true, t, time);
        queue(g, index, t, time);
        if (time > end) {
            Draw.centered(g, Component.translatable("screen.trove_of_wonders.desert.verdict"), W / 2F, 146, 1, Draw.argb(0xFFE08A, phase(time, end + 0.4F, 0.5F)));
        }
        present(g, game.items().get(game.value()), W / 2F, 88, phase(time, end + 0.2F, 0.6F), time);
        unclip(g);
    }

    private float tilt(int index, float t, float time) {
        if (time >= end) return Mth.lerp(phase(time, end, 0.5F), 13 * duels[index].heavy, 0);
        Duel duel = duels[index];
        float before = index == 0 ? 0 : 13 * duels[index - 1].heavy;
        float rock = Mth.sin((t - 0.35F) * 13) * 9;
        if (t < 0.35F) return before;
        if (t < 1.15F) return Mth.lerp(phase(t, 0.35F, 0.2F), before, rock);
        return Mth.lerp(back(phase(t, 1.15F, 0.35F)), rock * 0.3F, 13 * duel.heavy);
    }

    private void pan(GuiGraphics g, float x, float y, Duel duel, boolean right, float t, float time) {
        Draw.texture(g, PAN, x - 22, y - 2, 44, 46);
        if (time >= end + 0.2F) return;
        int item = right ? duel.right : duel.left;
        boolean fresh = right == duel.newOnRight;
        boolean loses = right != duel.heavy > 0;
        boolean first = duel == duels[0];
        Reward reward = game.items().get(item);
        float drop = fresh ? phase(t, 0, 0.35F) : first ? phase(time, 0.5F, 0.4F) : 1;
        if (drop <= 0) return;
        float iy = y + 21 - 60 * (1 - drop * drop);
        float gone = loses ? phase(t, 1.2F, 0.5F) : 0;
        if (gone < 1) {
            Draw.glow(g, x, iy, 30, reward.rarity().color, 0.45F * (1 - gone) * drop);
            Draw.item(g, reward.stack(), x, iy + 6 * gone, 1.1F * (1 - gone), 0, true);
        }
        if (gone > 0) {
            for (int i = 0; i < 26; i++) {
                float a = i * 2.4F, fall = gone * gone * (24 + i % 7 * 5), spread = (3 + i % 6) * (0.6F + gone);
                int px = (int) (x + Mth.cos(a) * spread), py = (int) (iy + Mth.sin(a) * 6 + fall);
                g.fill(px, py, px + 1 + i % 2, py + 1 + i % 2, Draw.argb(i % 3 == 0 ? 0xF4D48A : 0xCF9F50, 1 - gone * 0.8F));
            }
        }
    }

    private void queue(GuiGraphics g, int index, float t, float time) {
        int waiting = duels.length - index - (t >= 0 ? 1 : 0);
        for (int i = 0; i < waiting; i++) {
            Duel duel = duels[duels.length - waiting + i];
            Reward reward = game.items().get(duel.newOnRight ? duel.right : duel.left);
            float x = W / 2F + (i - (waiting - 1) / 2F) * 22, y = 43 + Mth.sin(time * 2 + i) * 1.5F;
            Draw.glow(g, x, y, 24, reward.rarity().color, 0.4F);
            Draw.item(g, reward.stack(), x, y, 0.9F, 0, true);
        }
    }
}
