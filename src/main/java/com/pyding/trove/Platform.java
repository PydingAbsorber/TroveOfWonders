package com.pyding.trove;

import com.pyding.trove.game.BoardData;
import com.pyding.trove.game.Pity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;

import java.nio.file.Path;

public final class Platform {
    public static Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    public static boolean isModLoaded(String id) {
        return ModList.get().isLoaded(id);
    }

    public static CompoundTag data(Entity entity) {
        return entity.getPersistentData();
    }

    public static CompoundTag data(BlockEntity entity) {
        return entity.getPersistentData();
    }

    public static BoardData board(ServerPlayer player) {
        return player.getData(ModRegistry.BOARD);
    }

    public static void setBoard(ServerPlayer player, BoardData board) {
        player.setData(ModRegistry.BOARD, board);
    }

    public static Pity pity(ServerPlayer player) {
        return player.getData(ModRegistry.PITY);
    }

    public static void setPity(ServerPlayer player, Pity pity) {
        player.setData(ModRegistry.PITY, pity);
    }

    public static void give(Player player, ItemStack stack) {
        ItemHandlerHelper.giveItemToPlayer(player, stack);
    }

    public static void finalizeSpawn(ServerLevel level, Mob mob) {
        EventHooks.finalizeMobSpawn(mob, level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.TRIGGERED, null);
    }

    public static void openMenu(Player player, MenuProvider menu, ChestType type) {
        player.openMenu(menu, buf -> ChestType.STREAM_CODEC.encode(buf, type));
    }

    public static void send(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    private Platform() {}
}
