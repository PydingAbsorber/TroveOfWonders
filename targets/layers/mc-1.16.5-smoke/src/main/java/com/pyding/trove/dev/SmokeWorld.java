package com.pyding.trove.dev;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import com.pyding.trove.worldgen.TrovePiece;

final class SmokeWorld {
    static final Minecraft MC = Minecraft.getInstance();

    static void create() {
        MC.setScreen(net.minecraft.client.gui.screens.worldselection.CreateWorldScreen.create(null));
        Thread thread = new Thread(() -> {
            for (int i = 0; i < 40 && MC.level == null; i++) {
                try {
                    Thread.sleep(3000);
                } catch (InterruptedException e) {
                    return;
                }
                MC.execute(SmokeWorld::press);
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private static void press() {
        if (MC.screen == null || MC.level != null) return;
        com.pyding.trove.TroveOfWonders.LOGGER.info("SCREEN {}", MC.screen.getClass().getName());
        for (net.minecraft.client.gui.components.events.GuiEventListener child : MC.screen.children()) {
            if (child instanceof net.minecraft.client.gui.components.Button button && java.util.List.of("Create New World", "Yes", "Proceed", "I know what I'm doing!").contains(button.getMessage().getString())) {
                button.onPress();
                return;
            }
        }
    }

    static void command(MinecraftServer server, String command) {
        server.getCommands().performCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
    }

    static void shot(String name) {
        Screenshot.grab(MC.gameDirectory, name + ".png", MC.getWindow().getWidth(), MC.getWindow().getHeight(), MC.getMainRenderTarget(), c -> {});
    }

    static ServerLevel level(ServerPlayer player) {
        return player.getLevel();
    }

    static void kill(LivingEntity entity) {
        entity.hurt(net.minecraft.world.damagesource.DamageSource.OUT_OF_WORLD, Float.MAX_VALUE);
    }

    static void build(ServerLevel level, TrovePiece piece, BlockPos at) {
        piece.postProcess(level, level.structureFeatureManager(), level.getChunkSource().getGenerator(), level.random, piece.getBoundingBox(), new ChunkPos(at), at);
    }

    static void hideGui(boolean hide) {
        MC.options.hideGui = hide;
        MC.options.renderDistance = 8;
        MC.options.bobView = false;
    }

    static void clickCanvas(double x, double y) {
        var w = MC.getWindow();
        int px = Math.min(w.getWidth() / 320, w.getHeight() / 180);
        double gui = w.getGuiScale();
        MC.screen.mouseClicked(((w.getWidth() - 320 * px) / 2.0 + x * px) / gui, ((w.getHeight() - 180 * px) / 2.0 + y * px) / gui, 0);
    }
}
