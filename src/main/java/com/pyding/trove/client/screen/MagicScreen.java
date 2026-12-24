package com.pyding.trove.client.screen;

import com.mojang.math.Axis;
import com.pyding.trove.client.Draw;
import com.pyding.trove.loot.Reward;
import com.pyding.trove.network.OpenGamePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

public class MagicScreen extends MinigameScreen {
    private static final ResourceLocation STAR = Draw.gui("star");
    private static final int STARS = 170;
    private static final float APPEAR = 1.0F, COLOR = 2.6F, DIVE = 3.3F, FLASH = 4.1F, SILHOUETTE = 4.5F, REVEAL = 5.3F, RANK = 5.8F, END = 9.5F;
    private static final int START_COLOR = 0xCFE4FF;

    private final Reward reward = game.items().getFirst();
    private final int color = reward.rarity().color;
    private final int rank = reward.rarity().ordinal() + 2;
    private final float[] starX = new float[STARS], starY = new float[STARS], starSize = new float[STARS];
    private float left, top, right, bottom;

    public MagicScreen(OpenGamePayload game) {
        super(game, "magic");
        for (int i = 0; i < STARS; i++) {
            starX[i] = random.nextFloat();
            starY[i] = random.nextFloat();
            starSize[i] = 0.4F + random.nextFloat() * random.nextFloat() * 1.4F;
        }
    }

    @Override
    protected float duration() {
        return END;
    }

    @Override
    protected void step(float time) {
        if (at(0.1F)) sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 1, 0.5F);
        if (at(APPEAR)) sound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.8F, 0.6F);
        if (at(1.5F)) sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1, 0.8F);
        if (at(COLOR)) {
            sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1, 0.7F + rank * 0.1F);
            sound(SoundEvents.BEACON_POWER_SELECT, 0.7F, 0.9F + rank * 0.1F);
        }
        if (at(DIVE)) sound(SoundEvents.TRIDENT_RIPTIDE_2.value(), 0.7F, 0.8F);
        if (at(FLASH)) sound(SoundEvents.GENERIC_EXPLODE.value(), 0.35F, 1.4F);
        if (at(REVEAL)) rewardSound(reward);
        for (int i = 0; i < rank; i++) if (at(RANK + i * 0.18F)) sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 0.8F, 1 + i * 0.15F);
    }

    @Override
    protected void draw(GuiGraphics g, float time, float mouseX, float mouseY) {
        float unit = g.pose().last().pose().m00();
        left = W / 2F - width / unit / 2;
        right = W / 2F + width / unit / 2;
        top = H / 2F - height / unit / 2;
        bottom = H / 2F + height / unit / 2;
        float night = smooth(phase(time, 0, 0.9F));
        if (time < FLASH + 0.15F) {
            sky(g, time, night);
            meteor(g, time);
        } else {
            stage(g, time);
        }
        float flash = time < FLASH ? smooth(phase(time, FLASH - 0.25F, 0.25F)) : 1 - phase(time, FLASH + 0.2F, 0.6F);
        rect(g, 500, Draw.argb(Draw.mix(0xFFFFFF, color, 0.25F), flash), Draw.argb(Draw.mix(0xFFFFFF, color, 0.1F), flash));
        if (isHolding()) return;
        int fade = Draw.argb(0, phase(time, END - 0.5F, 0.45F));
        rect(g, 500, fade, fade);
    }

    private void rect(GuiGraphics g, float z, int from, int to) {
        if ((from >>> 24) == 0 && (to >>> 24) == 0) return;
        g.pose().pushPose();
        g.pose().translate(0, 0, z);
        Draw.quad(g, false, left, top, from, left, bottom, to, right, bottom, to, right, top, from);
        g.pose().popPose();
    }

    private static float travel(float time) {
        float t = Math.max(0, time - APPEAR);
        float dive = Math.max(0, time - DIVE);
        return t * 0.035F + t * t * 0.012F + dive * dive * 0.35F;
    }

    private void sky(GuiGraphics g, float time, float night) {
        float mid = Mth.lerp(0.55F, top, bottom);
        int high = Draw.argb(0x03040F, night), middle = Draw.argb(0x131A48, night), low = Draw.argb(0x4A3C86, night);
        Draw.quad(g, false, left, top, high, left, mid, middle, right, mid, middle, right, top, high);
        Draw.quad(g, false, left, mid, middle, left, bottom, low, right, bottom, low, right, mid, middle);
        float w = right - left, h = bottom - top, move = travel(time);
        for (int i = 0; i < 9; i++) {
            float k = i / 8F;
            Draw.glow(g, left + w * (k - move * 0.4F + 0.1F), bottom - h * (0.35F + k * 0.55F) + 8 * Mth.sin(i * 2.1F), 120, i % 2 == 0 ? 0x5A6AD0 : 0x8A5AC8, 0.20F * night);
        }
        for (int i = 0; i < STARS; i++) {
            float depth = starSize[i];
            float x = left + w * Mth.positiveModulo(starX[i] - move * (0.35F + depth * 0.6F), 1);
            float y = top + h * Mth.positiveModulo(starY[i] - move * (0.2F + depth * 0.35F), 1);
            float twinkle = 0.55F + 0.45F * Mth.sin(time * (2 + i % 5) + i);
            Draw.glow(g, x, y, 4 + depth * 5, i % 7 == 0 ? 0xFFD8B0 : i % 5 == 0 ? 0xB0C8FF : 0xFFFFFF, night * twinkle);
            if (time > DIVE) {
                float s = (time - DIVE) * 60 * depth;
                Draw.beam(g, x, y, 0.4F, x + s, y + s * 0.6F, 0.4F, 0xFFFFFF, 0.5F * twinkle);
            }
        }
        for (int layer = 0; layer < 3; layer++) {
            for (int i = 0; i < 12; i++) {
                float x = left + w * (Mth.positiveModulo(i / 12F * 1.4F + layer * 0.06F - move * (0.6F + layer * 0.4F), 1.4F) - 0.2F);
                Draw.glow(g, x, bottom - 4 + layer * 5 + 5 * Mth.sin(i * 1.7F + layer), 110 - layer * 16, layer == 0 ? 0x3A3A80 : layer == 1 ? 0x6A58B0 : 0xA88AD8, 0.42F * night);
            }
        }
    }

    private void meteor(GuiGraphics g, float time) {
        float in = phase(time, APPEAR, 1.5F);
        if (in <= 0) return;
        float dive = phase(time, DIVE, FLASH - DIVE);
        float k = easeOut(in);
        float x = Mth.lerp(k, right + 40, W / 2F + 6), y = Mth.lerp(k, top - 60, H / 2F - 8);
        x += Mth.sin(time * 2.2F) * 3 * k;
        y += Mth.cos(time * 1.9F) * 2 * k + dive * dive * 14;
        float tint = smooth(phase(time, COLOR, 0.35F));
        int body = Draw.mix(START_COLOR, color, tint);
        float size = 1 + 0.25F * tint + dive * dive * 5;
        float len = (150 + 40 * tint) * (0.4F + 0.6F * in);
        float dx = 0.86F, dy = -0.51F;

        Draw.beam(g, x, y, 13 * size, x + dx * len * 1.25F, y + dy * len * 1.25F, 1, body, 0.28F);
        Draw.beam(g, x, y, 7 * size, x + dx * len, y + dy * len, 1, body, 0.65F);
        Draw.beam(g, x, y, 3 * size, x + dx * len * 0.7F, y + dy * len * 0.7F, 0.5F, 0xFFFFFF, 0.9F);
        Draw.cap(g, x, y, dx, dy, 13 * size, body, 0.28F);
        Draw.cap(g, x, y, dx, dy, 7 * size, body, 0.65F);
        Draw.cap(g, x, y, dx, dy, 3 * size, 0xFFFFFF, 0.9F);
        for (int i = 0; i < 34; i++) {
            float life = (time * (0.7F + i % 5 * 0.12F) + i * 0.29F) % 1;
            float along = life * len * 1.1F, side = Mth.sin(i * 12.9F) * (3 + 16 * life) * size;
            Draw.glow(g, x + dx * along - dy * side, y + dy * along + dx * side, (2 + i % 3) * (1.4F - life), i % 3 == 0 ? 0xFFFFFF : body, (1 - life) * in);
        }
        float pulse = 1 + 0.08F * Mth.sin(time * 18);
        Draw.glow(g, x, y, 74 * size * pulse, body, 0.75F);
        Draw.glow(g, x, y, 34 * size, body, 1);
        Draw.glow(g, x, y, 18 * size, 0xFFFFFF, 1);
        float burst = phase(time, COLOR, 0.8F);
        if (burst > 0 && burst < 1) {
            Draw.ring(g, x, y, 120 * easeOut(burst), 7, color, 1 - burst);
            Draw.ring(g, x, y, 70 * easeOut(burst), 4, 0xFFFFFF, 0.8F * (1 - burst));
            Draw.glow(g, x, y, 260 * easeOut(burst), color, 0.9F * (1 - burst));
            for (int i = 0; i < 18; i++) {
                float a = Mth.TWO_PI * i / 18 + i % 3 * 0.1F, r = (60 + i % 4 * 22) * easeOut(burst);
                Draw.beam(g, x + Mth.cos(a) * r, y + Mth.sin(a) * r, 1.2F, x + Mth.cos(a) * r * 0.55F, y + Mth.sin(a) * r * 0.55F, 0.2F, color, 1 - burst);
            }
        }
    }

    private void stage(GuiGraphics g, float time) {
        int deep = Draw.mix(0x07060F, color, 0.10F), soft = Draw.mix(0x120E26, color, 0.32F);
        rect(g, 0, Draw.argb(deep, 1), Draw.argb(soft, 1));
        float w = right - left, h = bottom - top;
        float cx = W / 2F + 34, cy = H / 2F - 4;
        for (int i = 0; i < 16; i++) {
            float a = time * 0.12F + Mth.TWO_PI * i / 16;
            Draw.beam(g, cx, cy, 3, cx + Mth.cos(a) * w * 0.6F, cy + Mth.sin(a) * w * 0.6F, 26, color, 0.16F + 0.06F * Mth.sin(time * 2 + i));
        }
        for (int i = 0; i < 60; i++) {
            float y = bottom - Mth.positiveModulo(starY[i] * h + time * (6 + i % 9 * 3), h);
            Draw.glow(g, left + starX[i] * w + 4 * Mth.sin(time + i), y, 3 + i % 4, i % 3 == 0 ? 0xFFFFFF : color, 0.5F + 0.4F * Mth.sin(time * 3 + i));
        }
        float in = phase(time, SILHOUETTE - 0.2F, 0.6F), reveal = phase(time, REVEAL, 0.35F);
        float scale = Mth.lerp(easeOut(in), 9, 4.6F) + 0.10F * Mth.sin(time * 1.6F);
        float x = cx, y = cy + 2 * Mth.sin(time * 1.3F);
        Draw.glow(g, x, y, 170, color, 0.55F * in);
        Draw.ring(g, x, y, 52, 1.2F, color, 0.7F * in);
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().mulPose(Axis.ZP.rotationDegrees(time * 14));
        for (int i = 0; i < 4; i++) Draw.texture(g, STAR, Mth.cos(i * Mth.HALF_PI) * 52 - 3, Mth.sin(i * Mth.HALF_PI) * 52 - 3, 6, 6, 0, 0, 16, 16, 16, 16);
        g.pose().popPose();

        if (in > 0) {
            float light = smooth(reveal);
            g.setColor(light, light, light, 1);
            Draw.item(g, reward.stack(), x, y, scale, 0, false);
            g.setColor(1, 1, 1, 1);
        }
        g.pose().pushPose();
        g.pose().translate(0, 0, 300);
        float pop = phase(time, REVEAL, 0.7F);
        if (pop > 0 && pop < 1) {
            Draw.glow(g, x, y, 230 * easeOut(pop), 0xFFFFFF, 0.9F * (1 - pop));
            Draw.ring(g, x, y, 130 * easeOut(pop), 5, color, 1 - pop);
            for (int i = 0; i < 24; i++) {
                float a = i * 2.399F, r = (30 + i * 5) * easeOut(pop);
                Draw.glow(g, x + Mth.cos(a) * r, y + Mth.sin(a) * r, 9 * (1 - pop), i % 2 == 0 ? 0xFFFFFF : color, 1);
            }
        }
        label(g, time);
        g.pose().popPose();
    }

    private void label(GuiGraphics g, float time) {
        float slide = easeOut(phase(time, REVEAL + 0.15F, 0.5F));
        if (slide <= 0) return;
        float x = Math.max(left + 14, W / 2F - 140) - 40 * (1 - slide), y = H / 2F + 8;
        String name = Draw.itemName(reward.stack()) + (reward.stack().getCount() > 1 ? " x" + reward.stack().getCount() : "");
        float scale = Math.min(1.5F, 130F / font.width(name));
        Draw.quad(g, false, left, y - 8, Draw.argb(0, 0.55F * slide), left, y + 34, Draw.argb(0, 0.55F * slide), W / 2F + 30, y + 34, Draw.argb(0, 0), W / 2F + 30, y - 8, Draw.argb(0, 0));
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1);
        g.drawString(font, name, 0, 0, Draw.argb(0xFFFFFF, Math.max(0.05F, slide)));
        g.flush();
        g.pose().popPose();
        for (int i = 0; i < rank; i++) {
            float t = phase(time, RANK + i * 0.18F, 0.3F);
            if (t <= 0) continue;
            float size = 11 * back(t), sx = x + 6 + i * 13, sy = y + 22;
            Draw.glow(g, sx, sy, 24, 0xFFC94A, 0.8F - 0.4F * t);
            g.setColor(1, 0.82F, 0.3F, 1);
            Draw.starTexture(g, STAR, sx, sy, size);
            g.setColor(1, 1, 1, 1);
        }
        Draw.centered(g, reward.rarity().displayName(), x + 6 + rank * 13 + 24, y + 18, 1, Draw.argb(color, phase(time, RANK + rank * 0.18F, 0.3F)));
    }
}
