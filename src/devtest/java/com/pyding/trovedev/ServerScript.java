package com.pyding.trovedev;

import com.pyding.trove.worldgen.DungeonKind;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;

public class ServerScript {
    static void run(MinecraftServer server) {
        for (DungeonKind kind : DungeonKind.values()) {
            for (ResourceKey<Level> dim : dims(kind)) {
                long t = System.currentTimeMillis();
                BlockPos from = dim == Level.END ? new BlockPos(1500, 64, 0) : BlockPos.ZERO;
                TroveDev.LOGGER.info("CHECK locate {} in {}: {} ({} ms)", kind, dim.location(), locate(server.getLevel(dim), kind, from, 60), System.currentTimeMillis() - t);
            }
        }
        ServerLevel level = server.overworld();
        BlockPos bank = locate(level, DungeonKind.TYCOON_BANK, BlockPos.ZERO, 60);
        BlockPos village = bank == null ? null : level.findNearestMapStructure(net.minecraft.tags.StructureTags.VILLAGE, bank, 20, false);
        TroveDev.LOGGER.info("CHECK bank {} nearest village {} distance {}", bank, village, village == null ? null : Math.sqrt(village.distSqr(bank)));
        TroveDev.LOGGER.info("CHECK server done");
        server.halt(false);
    }

    static java.util.List<ResourceKey<Level>> dims(DungeonKind kind) {
        return switch (kind) {
            case INFERNAL_CASINO -> java.util.List.of(Level.NETHER);
            case MAGIC_TOWER -> java.util.List.of(Level.OVERWORLD, Level.END);
            default -> java.util.List.of(Level.OVERWORLD);
        };
    }

    static BlockPos locate(ServerLevel level, DungeonKind kind, BlockPos from, int radius) {
        var registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
        var holder = registry.getHolderOrThrow(ResourceKey.create(Registries.STRUCTURE, com.pyding.trove.TroveOfWonders.id(kind.getSerializedName())));
        var found = level.getChunkSource().getGenerator().findNearestMapStructure(level, HolderSet.<Structure>direct(holder), from, radius, false);
        return found == null ? null : found.getFirst();
    }
}
