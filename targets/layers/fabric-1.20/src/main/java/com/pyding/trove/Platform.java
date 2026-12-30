package com.pyding.trove;

import com.pyding.trove.game.BoardData;
import com.pyding.trove.game.Pity;
import com.pyding.trove.shim.CustomPacketPayload;
import com.pyding.trove.shim.DataHolder;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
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

public final class Platform {
    public static Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    public static boolean isModLoaded(String id) {
        return FabricLoader.getInstance().isModLoaded(id);
    }

    public static CompoundTag data(Entity entity) {
        return ((DataHolder) entity).trove$data();
    }

    public static CompoundTag data(BlockEntity entity) {
        return ((DataHolder) entity).trove$data();
    }

    static boolean hasData(Entity entity) {
        return ((DataHolder) entity).trove$hasData();
    }

    static void copy(ServerPlayer from, ServerPlayer to) {
        for (String key : new String[]{"Board", "Pity"}) if (data(from).contains(key)) data(to).put(key, data(from).get(key).copy());
    }

    public static BoardData board(ServerPlayer player) {
        BoardData board = new BoardData();
        if (data(player).contains("Board")) board.deserializeNBT(player.level().registryAccess(), data(player).getCompound("Board"));
        return board;
    }

    public static void setBoard(ServerPlayer player, BoardData board) {
        data(player).put("Board", board.serializeNBT(player.level().registryAccess()));
    }

    public static Pity pity(ServerPlayer player) {
        return data(player).contains("Pity") ? Pity.CODEC.parse(NbtOps.INSTANCE, data(player).get("Pity")).result().orElse(Pity.NONE) : Pity.NONE;
    }

    public static void setPity(ServerPlayer player, Pity pity) {
        Pity.CODEC.encodeStart(NbtOps.INSTANCE, pity).result().ifPresent(tag -> data(player).put("Pity", tag));
    }

    public static void give(Player player, ItemStack stack) {
        if (!player.getInventory().add(stack) || !stack.isEmpty()) player.drop(stack, false);
    }

    public static void finalizeSpawn(ServerLevel level, Mob mob) {
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.TRIGGERED, null, null);
    }

    public static void openMenu(Player player, MenuProvider menu, ChestType type) {
        player.openMenu(new ExtendedScreenHandlerFactory() {
            @Override
            public void writeScreenOpeningData(ServerPlayer opener, FriendlyByteBuf buf) {
                ChestType.STREAM_CODEC.encode(buf, type);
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

    private static FriendlyByteBuf bytes(CustomPacketPayload payload) {
        FriendlyByteBuf buf = PacketByteBufs.create();
        payload.write(buf);
        return buf;
    }

    public static void send(ServerPlayer player, CustomPacketPayload payload) {
        ServerPlayNetworking.send(player, payload.type().id(), bytes(payload));
    }

    public static void sendToServer(CustomPacketPayload payload) {
        ClientPlayNetworking.send(payload.type().id(), bytes(payload));
    }

    private Platform() {}
}
