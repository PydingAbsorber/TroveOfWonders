package com.pyding.trove;

import com.pyding.trove.game.BoardData;
import com.pyding.trove.game.Pity;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.nio.file.Path;

@SuppressWarnings("UnstableApiUsage")
public final class Platform {
    private static final AttachmentType<CompoundTag> DATA = AttachmentRegistry.createPersistent(TroveOfWonders.id("data"), CompoundTag.CODEC);
    private static final AttachmentType<CompoundTag> BOARD = AttachmentRegistry.<CompoundTag>builder().persistent(CompoundTag.CODEC).copyOnDeath().buildAndRegister(TroveOfWonders.id("tycoon_board"));
    private static final AttachmentType<Pity> PITY = AttachmentRegistry.<Pity>builder().persistent(Pity.CODEC).copyOnDeath().buildAndRegister(TroveOfWonders.id("pity"));

    static void init() {}

    public static Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    public static boolean isModLoaded(String id) {
        return FabricLoader.getInstance().isModLoaded(id);
    }

    public static CompoundTag data(Entity entity) {
        return ((AttachmentTarget) entity).getAttachedOrCreate(DATA, CompoundTag::new);
    }

    public static CompoundTag data(BlockEntity entity) {
        return ((AttachmentTarget) entity).getAttachedOrCreate(DATA, CompoundTag::new);
    }

    static boolean hasData(Entity entity) {
        return ((AttachmentTarget) entity).hasAttached(DATA);
    }

    public static BoardData board(ServerPlayer player) {
        BoardData board = new BoardData();
        CompoundTag saved = ((AttachmentTarget) player).getAttached(BOARD);
        if (saved != null) board.deserializeNBT(player.registryAccess(), saved);
        return board;
    }

    public static void setBoard(ServerPlayer player, BoardData board) {
        ((AttachmentTarget) player).setAttached(BOARD, board.serializeNBT(player.registryAccess()));
    }

    public static Pity pity(ServerPlayer player) {
        return ((AttachmentTarget) player).getAttachedOrElse(PITY, Pity.NONE);
    }

    public static void setPity(ServerPlayer player, Pity pity) {
        ((AttachmentTarget) player).setAttached(PITY, pity);
    }

    public static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack) || !stack.isEmpty()) player.drop(stack, false);
    }

    public static void finalizeSpawn(ServerLevel level, Mob mob) {
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.TRIGGERED, null);
    }

    public static void openMenu(Player player, MenuProvider menu, ChestType type) {
        player.openMenu(new ExtendedScreenHandlerFactory<ChestType>() {
            @Override
            public ChestType getScreenOpeningData(ServerPlayer opener) {
                return type;
            }

            @Override
            public Component getDisplayName() {
                return menu.getDisplayName();
            }

            @Override
            public AbstractContainerMenu createMenu(int id, Inventory inventory, Player opener) {
                return menu.createMenu(id, inventory, opener);
            }
        });
    }

    public static void send(ServerPlayer player, CustomPacketPayload payload) {
        ServerPlayNetworking.send(player, payload);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        ClientPlayNetworking.send(payload);
    }

    private Platform() {}
}
