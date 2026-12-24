package com.pyding.trove.client.screen;

import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.client.Draw;
import com.pyding.trove.loot.Reward;
import com.pyding.trove.network.GameFinishedPayload;
import com.pyding.trove.network.OpenGamePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

public abstract class MinigameScreen extends Screen {
    protected static final int W = 320;
    protected static final int H = 180;

    private static final ResourceLocation KNOB = Draw.gui("switch");
    private static final Component AGAIN = Component.translatable("screen.trove_of_wonders.again"), CLOSE = Component.translatable("screen.trove_of_wonders.close");
    private static final int REPLAY_TIMEOUT = 60;
    private static final float HOLD = 30, OFFER = 1.2F;
    private static final int PLATE_X = W - 62, PLATE_Y = H - 31, PLATE_W = 58, PLATE_H = 27;
    private static final int BUTTON_Y = H - 17, BUTTON_H = 14, BUTTON_GAP = 4, OFFER_CENTER = 156;

    private record Theme(int frame, int light, int dark, int base, int text, int accent) {
        static Theme of(ChestType type) {
            return switch (type) {
                case DESERT -> new Theme(0x3A2010, 0xF6D68C, 0x8A5A26, 0xC4934C, 0x3A2010, 0x2FA39A);
                case WATER -> new Theme(0x0A2A3A, 0x8FF0EC, 0x1A5A6E, 0x2A7F90, 0xF0FFFF, 0xFF8FA0);
                case CASINO -> new Theme(0x2A0610, 0xFFD75E, 0x8A5A10, 0x7A1020, 0xFFE9A0, 0x2FB45A);
                case MAGIC -> new Theme(0x120A2C, 0xB79CFF, 0x3A2478, 0x2A1C5C, 0xF0E8FF, 0x55D8E8);
                case TYCOON -> new Theme(0x0A2A1C, 0xFFD75E, 0x9A6A1C, 0x17603F, 0xFFF6D0, 0xE0A52E);
                case WEAPON -> new Theme(0x24140C, 0xE8C890, 0x5A3A22, 0x7A1A20, 0xFFF0D0, 0xE8602A);
            };
        }
    }

    private static boolean auto;
    private static boolean series;
    private static float knob;

    protected final OpenGamePayload game;
    protected final RandomSource random;
    private final Theme theme;
    private final boolean continued = series;
    private int ticks;
    private int replayTicks = -1;
    private boolean finished;
    private float originX, originY, scale;

    protected MinigameScreen(OpenGamePayload game, String title) {
        super(Component.translatable("screen.trove_of_wonders." + title));
        this.game = game;
        this.random = RandomSource.create(game.seed());
        this.theme = Theme.of(game.chest());
    }

    static void startSeries(boolean continues) {
        series = continues;
        if (continues) return;
        auto = false;
        knob = 0;
    }

    final boolean isReplaying() {
        return replayTicks >= 0;
    }

    protected final boolean isAuto() {
        return auto && keys() > 0;
    }

    protected final boolean isHolding() {
        return !auto && !isReplaying() && keys() > 0;
    }

    protected final boolean isOffering() {
        return isHolding() && now() >= duration() - OFFER;
    }

    private int keys() {
        return minecraft == null || minecraft.player == null ? 0 : minecraft.player.getInventory().countItem(ModRegistry.KEYS.get(game.chest()).get());
    }

    private void playAgain() {
        if (isReplaying()) return;
        replayTicks = 0;
        finish(true);
    }

    private void finish(boolean again) {
        if (finished) return;
        finished = true;
        if (minecraft.getConnection() != null) PacketDistributor.sendToServer(new GameFinishedPayload(game.pos(), again));
    }

    protected abstract float duration();

    protected abstract void draw(GuiGraphics g, float time, float mouseX, float mouseY);

    protected void step(float time) {}

    protected void dispose() {}

    protected final float canvasX(float fraction) {
        return (fraction * width - originX) / scale;
    }

    protected final float canvasY(float fraction) {
        return (fraction * height - originY) / scale;
    }

    protected boolean clicked(float x, float y) {
        return false;
    }

    protected final float now() {
        return ticks / 20F;
    }

    protected final boolean at(float moment) {
        return now() >= moment && now() - 0.05F < moment;
    }

    @Override
    protected void init() {
        Window window = minecraft.getWindow();
        int pixels = Math.max(1, Math.min(window.getWidth() / W, window.getHeight() / H));
        scale = (float) (pixels / window.getGuiScale());
        originX = Math.round((window.getWidth() - W * pixels) / 2F) / (float) window.getGuiScale();
        originY = Math.round((window.getHeight() - H * pixels) / 2F) / (float) window.getGuiScale();
    }

    @Override
    public final void tick() {
        ticks++;
        knob += ((auto ? 1 : 0) - knob) * 0.5F;
        if (isReplaying()) {
            if (++replayTicks > REPLAY_TIMEOUT) minecraft.setScreen(null);
            return;
        }
        step(now());
        if (now() < duration()) return;
        if (isAuto()) playAgain();
        else if (!isHolding() || now() >= duration() + HOLD) minecraft.setScreen(null);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        float time = (ticks + minecraft.getTimer().getGameTimeDeltaPartialTick(false)) / 20F;
        g.fill(0, 0, width, height, Draw.argb(0x05030A, continued ? 0.75F : 0.75F * Mth.clamp(time * 3, 0, 1)));
        g.pose().pushPose();
        g.pose().translate(originX, originY, 0);
        g.pose().scale(scale, scale, 1);
        float canvasX = (mouseX - originX) / scale, canvasY = (mouseY - originY) / scale;
        draw(g, time, canvasX, canvasY);
        g.flush();
        g.pose().translate(0, 0, 600);
        if (auto || keys() > 0) autoPlate(g, time, canvasX, canvasY);
        if (isOffering()) offer(g, time, canvasX, canvasY);
        g.flush();
        g.pose().popPose();
    }

    private void plate(GuiGraphics g, int x, int y, int w, int h, boolean lit) {
        int base = lit ? Draw.mix(theme.base, 0xFFFFFF, 0.18F) : theme.base;
        g.fill(x + 1, y, x + w - 1, y + h, 0xFF000000 | theme.frame);
        g.fill(x, y + 1, x + w, y + h - 1, 0xFF000000 | theme.frame);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF000000 | theme.dark);
        g.fill(x + 1, y + 1, x + w - 2, y + h - 2, 0xFF000000 | theme.light);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, 0xFF000000 | base);
    }

    private void autoPlate(GuiGraphics g, float time, float mouseX, float mouseY) {
        int x = PLATE_X, y = PLATE_Y;
        plate(g, x, y, PLATE_W, PLATE_H, overPlate(mouseX, mouseY));
        Component label = Component.translatable("screen.trove_of_wonders.auto");
        float fit = Math.min(1, 27F / font.width(label));
        label(g, label, x + 18, y + 8 - 4 * fit, fit);
        int trackX = x + 33, trackY = y + 4;
        g.fill(trackX, trackY, trackX + 21, trackY + 8, 0xFF000000 | theme.frame);
        g.fill(trackX + 1, trackY + 1, trackX + 20, trackY + 7, 0xFF000000 | Draw.mix(Draw.mix(theme.frame, 0x808080, 0.3F), theme.accent, knob));
        float knobX = trackX + 5 + 11 * knob;
        if (auto) Draw.glow(g, knobX, trackY + 4, 20 + 3 * Mth.sin(time * 5), theme.light, 0.7F);
        Draw.texture(g, KNOB, knobX - 5, trackY - 1, 10, 10, game.chest().ordinal() * 10, auto ? 0 : 10, 10, 10, 60, 20);
        Draw.item(g, ModRegistry.key(game.chest()), x + 19, y + 19, 0.65F, 0, false);
        label(g, Component.literal("x" + keys()), x + 35, y + 15, 1);
    }

    private void offer(GuiGraphics g, float time, float mouseX, float mouseY) {
        float rise = 1 - easeOut(phase(time, duration() - OFFER, 0.3F));
        int again = againWidth(), close = closeWidth(), x = offerX(), y = BUTTON_Y + Math.round(24 * rise);
        plate(g, x, y, again, BUTTON_H, over(mouseX, mouseY, x, again));
        Draw.item(g, ModRegistry.key(game.chest()), x + 9, y + 7, 0.65F, 0, false);
        label(g, AGAIN, x + 9 + again / 2F, y + 3, 1);
        x += again + BUTTON_GAP;
        plate(g, x, y, close, BUTTON_H, over(mouseX, mouseY, x, close));
        label(g, CLOSE, x + close / 2F, y + 3, 1);
    }

    private void label(GuiGraphics g, Component text, float cx, float y, float size) {
        g.pose().pushPose();
        g.pose().translate(cx - font.width(text) * size / 2, y, 0);
        g.pose().scale(size, size, 1);
        g.drawString(font, text, 0, 0, 0xFF000000 | theme.text, false);
        g.pose().popPose();
    }

    private int againWidth() {
        return font.width(AGAIN) + 24;
    }

    private int closeWidth() {
        return font.width(CLOSE) + 10;
    }

    private int offerX() {
        return Math.min(OFFER_CENTER - (againWidth() + closeWidth() + BUTTON_GAP) / 2, PLATE_X - BUTTON_GAP - againWidth() - closeWidth() - BUTTON_GAP);
    }

    private static boolean over(float x, float y, int left, int width) {
        return x >= left && x < left + width && y >= BUTTON_Y && y < BUTTON_Y + BUTTON_H;
    }

    private static boolean overPlate(float x, float y) {
        return x >= PLATE_X && x < PLATE_X + PLATE_W && y >= PLATE_Y && y < PLATE_Y + PLATE_H;
    }

    private boolean controlClicked(float x, float y) {
        if (overPlate(x, y) && (auto || keys() > 0)) {
            auto = !auto;
            sound(SoundEvents.UI_BUTTON_CLICK.value(), 0.4F, auto ? 1.2F : 0.9F);
            return true;
        }
        if (!isOffering()) return false;
        if (over(x, y, offerX(), againWidth())) playAgain();
        else if (over(x, y, offerX() + againWidth() + BUTTON_GAP, closeWidth())) minecraft.setScreen(null);
        else return false;
        sound(SoundEvents.UI_BUTTON_CLICK.value(), 0.4F, 1);
        return true;
    }

    protected void clip(GuiGraphics g, int x, int y, int w, int h) {
        g.flush();
        Window window = minecraft.getWindow();
        double gui = window.getGuiScale();
        int px = (int) Math.round((originX + x * scale) * gui), py = (int) Math.round((originY + y * scale) * gui);
        int pw = (int) Math.round(w * scale * gui), ph = (int) Math.round(h * scale * gui);
        RenderSystem.enableScissor(px, window.getHeight() - py - ph, pw, ph);
    }

    protected void unclip(GuiGraphics g) {
        g.flush();
        RenderSystem.disableScissor();
    }

    @Override
    public final boolean mouseClicked(double mouseX, double mouseY, int button) {
        float x = (float) (mouseX - originX) / scale, y = (float) (mouseY - originY) / scale;
        return controlClicked(x, y) || clicked(x, y);
    }

    @Override
    public final boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == GLFW.GLFW_KEY_ESCAPE) minecraft.setScreen(null);
        return true;
    }

    @Override
    public final boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public final boolean isPauseScreen() {
        return false;
    }

    @Override
    public final void removed() {
        dispose();
        finish(false);
    }

    protected void sound(SoundEvent sound, float volume, float pitch) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
    }

    protected void rewardSound(Reward reward) {
        sound(SoundEvents.PLAYER_LEVELUP, 0.5F, 0.9F + reward.rarity().ordinal() * 0.12F);
        if (reward.rarity().ordinal() >= 2) sound(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0.6F, 1);
    }

    protected static Component name(Reward reward) {
        return Component.empty().append(Draw.itemName(reward.stack()) + (reward.stack().getCount() > 1 ? " x" + reward.stack().getCount() : ""))
                .withColor(reward.rarity().color);
    }

    protected static float phase(float time, float start, float length) {
        return Mth.clamp((time - start) / length, 0, 1);
    }

    protected static float easeOut(float t) {
        return 1 - (1 - t) * (1 - t) * (1 - t);
    }

    protected static float smooth(float t) {
        return t * t * (3 - 2 * t);
    }

    protected static float back(float t) {
        float u = t - 1;
        return 1 + 2.7F * u * u * u + 1.7F * u * u;
    }

    protected void title(GuiGraphics g, float y) {
        Draw.centered(g, title, W / 2F, y, 1, 0xFFFFF2C8);
    }

    protected void present(GuiGraphics g, Reward reward, float cx, float cy, float t, float time) {
        if (t <= 0) return;
        int color = reward.rarity().color;
        g.pose().pushPose();
        g.pose().translate(0, 0, 250);
        int rays = 6 + reward.rarity().ordinal() * 3;
        for (int i = 0; i < rays; i++) {
            float a = time * 0.5F + Mth.TWO_PI * i / rays;
            float r = (38 + 10 * Mth.sin(time * 3 + i * 2)) * t;
            Draw.beam(g, cx, cy, 1, cx + Mth.cos(a) * r, cy + Mth.sin(a) * r, 8 * t, color, 0.55F);
        }
        Draw.glow(g, cx, cy, 90 * t, color, 0.8F);
        Draw.item(g, reward.stack(), cx, cy, 2 * back(t), 0, true);
        float width = font.width(name(reward)) / 2F + 6;
        float alpha = phase(t, 0.4F, 0.6F);
        g.fill((int) (cx - width), (int) cy + 26, (int) (cx + width), (int) cy + 39, Draw.argb(0x08060E, 0.72F * alpha));
        Draw.centered(g, name(reward), cx, cy + 29, 1, Draw.argb(color, alpha));
        g.pose().popPose();
    }
}
