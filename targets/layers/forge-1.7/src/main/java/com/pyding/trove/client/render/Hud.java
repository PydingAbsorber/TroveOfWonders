package com.pyding.trove.client.render;

import com.pyding.trove.network.HudPayload;
import com.pyding.trove.old.VC;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.util.IChatComponent;

public final class Hud {
    private static final long KEEP = 1500;
    private static String title = "";
    private static float progress;
    private static long until;

    public static void show(HudPayload payload) {
        String text = payload.json().isEmpty() ? "" : IChatComponent.Serializer.func_150699_a(payload.json()).getFormattedText();
        if (payload.progress() == HudPayload.ACTION_BAR) {
            VC.mc().ingameGUI.func_110326_a(text, false);
            return;
        }
        title = text;
        progress = payload.progress();
        if (progress >= 0) until = System.currentTimeMillis() + KEEP;
        else if (until > 0) clear();
    }

    private static void clear() {
        until = 0;
        BossStatus.statusBarTime = 0;
    }

    static void frame() {
        if (until == 0) return;
        if (System.currentTimeMillis() > until) {
            clear();
            return;
        }
        BossStatus.bossName = title;
        BossStatus.healthScale = progress;
        BossStatus.statusBarTime = 2;
        BossStatus.hasColorModifier = false;
    }

    private Hud() {}
}
