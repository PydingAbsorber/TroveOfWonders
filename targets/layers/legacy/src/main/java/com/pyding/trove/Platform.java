package com.pyding.trove;

import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.game.BoardData;
import com.pyding.trove.game.Pity;
import com.pyding.trove.mc.BlockPos;
import com.pyding.trove.mc.CompoundTag;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.network.ModNetwork;
import com.pyding.trove.old.V;
import com.pyding.trove.shim.CustomPacketPayload;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.Loader;

import java.nio.file.Path;
import java.util.EnumMap;
import java.util.Map;

public final class Platform {
    private static final String BOARD = "trove_of_wonders:board", PITY = "trove_of_wonders:pity";

    public static Path configDir() {
        return Loader.instance().getConfigDir().toPath();
    }

    public static boolean isModLoaded(String id) {
        return Loader.isModLoaded(id);
    }

    public static CompoundTag data(Entity entity) {
        return new CompoundTag(entity.getEntityData());
    }

    static void copy(EntityPlayer from, EntityPlayer to) {
        for (String key : new String[]{BOARD, PITY}) if (data(from).contains(key)) data(to).put(key, data(from).getCompound(key));
    }

    public static BoardData board(EntityPlayerMP player) {
        BoardData board = new BoardData();
        if (data(player).contains(BOARD)) board.deserializeNBT(null, data(player).getCompound(BOARD));
        return board;
    }

    public static void setBoard(EntityPlayerMP player, BoardData board) {
        data(player).put(BOARD, board.serializeNBT(null));
    }

    public static Pity pity(EntityPlayerMP player) {
        if (!data(player).contains(PITY)) return Pity.NONE;
        CompoundTag tag = data(player).getCompound(PITY);
        Map<ChestType, Integer> misses = new EnumMap<>(ChestType.class);
        for (ChestType type : ChestType.values()) if (tag.contains(type.getSerializedName())) misses.put(type, tag.getInt(type.getSerializedName()));
        return new Pity(misses);
    }

    public static void setPity(EntityPlayerMP player, Pity pity) {
        CompoundTag tag = new CompoundTag();
        pity.misses().forEach((type, count) -> tag.putInt(type.getSerializedName(), count));
        data(player).put(PITY, tag);
    }

    public static void give(EntityPlayer player, ItemStack stack) {
        V.give(player, stack);
    }

    public static void openMenu(EntityPlayer player, TroveChestBlockEntity chest) {
        BlockPos pos = chest.at();
        player.openGui(TroveOfWonders.instance, 0, chest.level(), pos.getX(), pos.getY(), pos.getZ());
    }

    public static void send(EntityPlayerMP player, CustomPacketPayload payload) {
        ModNetwork.send(player, payload);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        ModNetwork.sendToServer(payload);
    }

    private Platform() {}
}
