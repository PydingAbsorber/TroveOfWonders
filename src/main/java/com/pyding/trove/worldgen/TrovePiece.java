package com.pyding.trove.worldgen;

import com.pyding.trove.ModRegistry;
import com.pyding.trove.block.TroveChestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;

public class TrovePiece extends StructurePiece {
    private static final int FOUNDATION_DEPTH = 24;

    private final DungeonKind kind;
    private final BlockPos origin;
    private final Rotation rotation;
    private final long seed;
    private final boolean end;
    private volatile DungeonBlueprint blueprint;

    public TrovePiece(DungeonKind kind, BlockPos origin, Rotation rotation, long seed, boolean end) {
        super(ModRegistry.PIECE.get(), 0, new BoundingBox(origin.getX() - kind.halfSize, origin.getY() + (kind.onSurface() ? 0 : kind.minY), origin.getZ() - kind.halfSize,
                origin.getX() + kind.halfSize, origin.getY() + kind.maxY, origin.getZ() + kind.halfSize));
        this.kind = kind;
        this.origin = origin;
        this.rotation = rotation;
        this.seed = seed;
        this.end = end;
    }

    public TrovePiece(CompoundTag tag) {
        super(ModRegistry.PIECE.get(), tag);
        kind = DungeonKind.values()[Math.floorMod(tag.getInt("Kind"), DungeonKind.values().length)];
        origin = BlockPos.of(tag.getLong("Origin"));
        rotation = Rotation.values()[tag.getInt("Rot") & 3];
        seed = tag.getLong("Seed");
        end = tag.getBoolean("End");
    }

    @Override
    protected void addAdditionalSaveData(net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext context, CompoundTag tag) {
        tag.putInt("Kind", kind.ordinal());
        tag.putLong("Origin", origin.asLong());
        tag.putInt("Rot", rotation.ordinal());
        tag.putLong("Seed", seed);
        tag.putBoolean("End", end);
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox box, ChunkPos chunk, BlockPos pivot) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        Rotation inverse = rotation == Rotation.CLOCKWISE_90 ? Rotation.COUNTERCLOCKWISE_90 : rotation == Rotation.COUNTERCLOCKWISE_90 ? Rotation.CLOCKWISE_90 : rotation;
        RandomSource blockRandom = RandomSource.create(seed);
        DungeonBlueprint blueprint = blueprint();
        for (int x = Math.max(box.minX(), boundingBox.minX()); x <= Math.min(box.maxX(), boundingBox.maxX()); x++) {
            for (int z = Math.max(box.minZ(), boundingBox.minZ()); z <= Math.min(box.maxZ(), boundingBox.maxZ()); z++) {
                BlockPos local = new BlockPos(x - origin.getX(), 0, z - origin.getZ()).rotate(inverse);
                for (int dy = kind.minY; dy <= kind.maxY; dy++) {
                    pos.set(x, origin.getY() + dy, z);
                    long hash = Mth.getSeed(pos) ^ seed;
                    blockRandom.setSeed(hash * 0x9E3779B97F4A7C15L);
                    BlockState state = blueprint.at(local.getX(), dy, local.getZ(), blockRandom);
                    if (state == null) continue;
                    place(level, pos, state.rotate(rotation), hash, local);
                    if (dy == kind.minY && kind.onSurface()) foundation(level, pos, state);
                }
            }
        }
    }

    private DungeonBlueprint blueprint() {
        DungeonBlueprint ready = blueprint;
        if (ready == null) blueprint = ready = new DungeonBlueprint(kind, seed, end);
        return ready;
    }

    private void place(WorldGenLevel level, BlockPos pos, BlockState state, long hash, BlockPos local) {
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        if (state.getBlock() instanceof CrossCollisionBlock || state.getBlock() instanceof WallBlock || state.getBlock() instanceof StairBlock) {
            level.getChunk(pos).markPosForPostprocessing(pos.immutable());
        }
        if (!state.getFluidState().isEmpty()) level.scheduleTick(pos.immutable(), state.getFluidState().getType(), 0);
        if (state.is(ModRegistry.CHESTS.get(kind.chest).get())) {
            if (level.getBlockEntity(pos) instanceof TroveChestBlockEntity chest) chest.guardians().arm(kind.roomRadius);
        } else if (state.getBlock() instanceof BarrelBlock) {
            int corner = (local.getX() > 0 ? 1 : 0) + (local.getZ() > 0 ? 2 : 0);
            BarrelLoot barrel = BarrelLoot.of(kind, seed, corner);
            RandomizableContainer.setBlockEntityLootTable(level, RandomSource.create(hash), pos, ResourceKey.create(Registries.LOOT_TABLE, barrel.table()));
            BlockEntity entity = level.getBlockEntity(pos);
            if (entity != null) barrel.hideKeys(entity);
        }
    }

    private static void foundation(WorldGenLevel level, BlockPos base, BlockState state) {
        BlockPos.MutableBlockPos pos = base.mutable();
        for (int i = 0; i < FOUNDATION_DEPTH; i++) {
            pos.move(0, -1, 0);
            if (level.isOutsideBuildHeight(pos)) return;
            BlockState there = level.getBlockState(pos);
            if (!there.isAir() && there.getFluidState().isEmpty() && !there.canBeReplaced()) return;
            level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        }
    }
}
