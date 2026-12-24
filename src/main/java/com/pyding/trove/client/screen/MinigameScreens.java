package com.pyding.trove.client.screen;

import com.pyding.trove.network.OpenGamePayload;
import net.minecraft.client.Minecraft;

public final class MinigameScreens {
    public static void open(OpenGamePayload game) {
        MinigameScreen.startSeries(Minecraft.getInstance().screen instanceof MinigameScreen last && last.isReplaying());
        Minecraft.getInstance().setScreen(switch (game.chest()) {
            case DESERT -> new DesertScreen(game);
            case WATER -> new WaterScreen(game);
            case CASINO -> new CasinoScreen(game);
            case MAGIC -> new MagicScreen(game);
            case TYCOON -> new TycoonScreen(game);
            case WEAPON -> new ArenaScreen(game);
        });
    }

    private MinigameScreens() {}
}
