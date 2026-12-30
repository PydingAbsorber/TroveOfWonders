package com.pyding.trove.dev;

import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import com.pyding.trove.worldgen.TrovePiece;

final class SmokeWorld {
    static final Minecraft MC = Minecraft.getInstance();

    static void create() {
        MC.createWorldOpenFlows().createFreshLevel("smoke_" + System.currentTimeMillis(),
                new LevelSettings("smoke", GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(), WorldDataConfiguration.DEFAULT),
                new WorldOptions(20241224L, true, false), WorldPresets::createNormalWorldDimensions, new TitleScreen());
    }

    static void command(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), command);
    }

    static void shot(String name) {
        Screenshot.grab(MC.gameDirectory, name + ".png", MC.getMainRenderTarget(), c -> {});
    }

    static ServerLevel level(ServerPlayer player) {
        return player.serverLevel();
    }

    static void kill(LivingEntity entity) {
        entity.hurt(entity.damageSources().genericKill(), Float.MAX_VALUE);
    }

    static void build(ServerLevel level, TrovePiece piece, BlockPos at) {
        piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), level.random, piece.getBoundingBox(), new ChunkPos(at), at);
    }

    static void hideGui(boolean hide) {
        MC.options.hideGui = hide;
        MC.options.renderDistance().set(8);
        MC.options.bobView().set(false);
    }

    static void clickCanvas(double x, double y) {
        var w = MC.getWindow();
        int px = Math.min(w.getWidth() / 320, w.getHeight() / 180);
        double gui = w.getGuiScale();
        MC.screen.mouseClicked(((w.getWidth() - 320 * px) / 2.0 + x * px) / gui, ((w.getHeight() - 180 * px) / 2.0 + y * px) / gui, 0);
    }
}
