package com.pyding.trove;

import com.pyding.trove.game.BoardData;
import com.pyding.trove.game.Pity;
import com.pyding.trove.network.ModNetwork;
import com.pyding.trove.shim.CustomPacketPayload;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.network.NetworkHooks;

import java.nio.file.Path;

public final class Platform {
    private static final String BOARD = "trove_of_wonders:board", PITY = "trove_of_wonders:pity";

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

    static void copy(ServerPlayer from, ServerPlayer to) {
        for (String key : new String[]{BOARD, PITY}) if (data(from).contains(key)) data(to).put(key, data(from).get(key).copy());
    }

    public static BoardData board(ServerPlayer player) {
        BoardData board = new BoardData();
        if (data(player).contains(BOARD)) board.deserializeNBT(player.level().registryAccess(), data(player).getCompound(BOARD));
        return board;
    }

    public static void setBoard(ServerPlayer player, BoardData board) {
        data(player).put(BOARD, board.serializeNBT(player.level().registryAccess()));
    }

    public static Pity pity(ServerPlayer player) {
        return data(player).contains(PITY) ? Pity.CODEC.parse(NbtOps.INSTANCE, data(player).get(PITY)).result().orElse(Pity.NONE) : Pity.NONE;
    }

    public static void setPity(ServerPlayer player, Pity pity) {
        Pity.CODEC.encodeStart(NbtOps.INSTANCE, pity).result().ifPresent(tag -> data(player).put(PITY, tag));
    }

    public static void give(Player player, ItemStack stack) {
        ItemHandlerHelper.giveItemToPlayer(player, stack);
    }

    public static void finalizeSpawn(ServerLevel level, Mob mob) {
        ForgeEventFactory.onFinalizeSpawn(mob, level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.TRIGGERED, null, null);
    }

    public static void openMenu(Player player, MenuProvider menu, ChestType type) {
        if (player instanceof ServerPlayer opener) NetworkHooks.openScreen(opener, menu, buf -> ChestType.STREAM_CODEC.encode(buf, type));
    }

    public static void send(ServerPlayer player, CustomPacketPayload payload) {
        ModNetwork.send(player, payload);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        ModNetwork.sendToServer(payload);
    }

    private Platform() {}
}
