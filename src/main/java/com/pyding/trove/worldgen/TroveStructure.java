package com.pyding.trove.worldgen;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.TroveConfig;
import com.pyding.trove.TroveOfWonders;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.StructureTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;

import java.util.Optional;

public class TroveStructure extends Structure {
    public static final MapCodec<TroveStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            settingsCodec(i), DungeonKind.CODEC.fieldOf("dungeon").forGetter(s -> s.kind)).apply(i, TroveStructure::new));
    public static final TagKey<Biome> MAGICAL = TagKey.create(Registries.BIOME, TroveOfWonders.id("magical"));
    private static final int MAX_SLOPE = 9;
    private static final int VILLAGE_MIN_CHUNKS = 4;
    private static final int SUBMERGED_DEPTH = 14;
    private static final int[] NETHER_ROOM = {24, 15, 8};

    private final DungeonKind kind;

    public TroveStructure(StructureSettings settings, DungeonKind kind) {
        super(settings);
        this.kind = kind;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext context) {
        if (!TroveConfig.NATURAL_CHESTS.get()) return Optional.empty();
        WorldgenRandom random = context.random();
        ChunkPos chunk = context.chunkPos();
        int x = chunk.getMiddleBlockX();
        int z = chunk.getMiddleBlockZ();
        double roll = random.nextDouble();
        if (roll >= maxChance()) return Optional.empty();
        if (kind == DungeonKind.TYCOON_BANK && !nearVillage(context, chunk)) return Optional.empty();

        int y;
        if (kind == DungeonKind.INFERNAL_CASINO) {
            y = netherFloor(context, x, z, random);
        } else {
            int surface = height(context, x, z, Heightmap.Types.WORLD_SURFACE_WG);
            int solid = height(context, x, z, Heightmap.Types.OCEAN_FLOOR_WG);
            if (kind == DungeonKind.SUNKEN_TEMPLE) {
                if (surface - solid < SUBMERGED_DEPTH) return Optional.empty();
                y = solid;
            } else if (kind == DungeonKind.TYCOON_VAULT) {
                int top = Math.min(solid - 16, 40);
                int bottom = context.heightAccessor().getMinBuildHeight() + 14;
                if (top <= bottom) return Optional.empty();
                y = bottom + random.nextInt(top - bottom);
            } else {
                if (surface != solid) return Optional.empty();
                int min = surface;
                int max = surface;
                int sum = surface;
                int d = kind.halfSize - 4;
                for (int i = 0; i < 9; i++) {
                    if (i == 4) continue;
                    int cx = x + (i % 3 - 1) * d;
                    int cz = z + (i / 3 - 1) * d;
                    int h = height(context, cx, cz, Heightmap.Types.WORLD_SURFACE_WG);
                    if (h != height(context, cx, cz, Heightmap.Types.OCEAN_FLOOR_WG)) return Optional.empty();
                    min = Math.min(min, h);
                    max = Math.max(max, h);
                    sum += h;
                }
                if (max - min > MAX_SLOPE || min <= context.heightAccessor().getMinBuildHeight() + 8) return Optional.empty();
                y = Math.round(sum / 9F);
            }
        }
        BlockPos pos = new BlockPos(x, y, z);
        Holder<Biome> biome = context.biomeSource().getNoiseBiome(QuartPos.fromBlock(x), QuartPos.fromBlock(y), QuartPos.fromBlock(z), context.randomState().sampler());
        if (roll >= chance(biome)) return Optional.empty();
        boolean end = biome.is(net.minecraft.tags.BiomeTags.IS_END);
        if (end && (long) x * x + (long) z * z < 1000L * 1000L) return Optional.empty();
        Rotation rotation = Rotation.getRandom(random);
        long seed = random.nextLong();
        return Optional.of(new GenerationStub(pos, builder -> builder.addPiece(new TrovePiece(kind, pos, rotation, seed, end))));
    }

    private double maxChance() {
        return kind == DungeonKind.MAGIC_TOWER ? Math.max(TroveConfig.MAGIC_TOWER_ANYWHERE.get(), TroveConfig.MAGIC_TOWER_MAGICAL.get()) : chance(null);
    }

    private double chance(Holder<Biome> biome) {
        return switch (kind) {
            case DESERT_TOMB -> TroveConfig.DESERT_TOMB.get();
            case SUNKEN_TEMPLE -> TroveConfig.SUNKEN_TEMPLE.get();
            case INFERNAL_CASINO -> TroveConfig.INFERNAL_CASINO.get();
            case MAGIC_TOWER -> (biome.is(MAGICAL) ? TroveConfig.MAGIC_TOWER_MAGICAL : TroveConfig.MAGIC_TOWER_ANYWHERE).get();
            case TYCOON_VILLA -> TroveConfig.TYCOON_VILLA.get();
            case TYCOON_VAULT -> TroveConfig.TYCOON_VAULT.get();
            case TYCOON_BANK -> TroveConfig.TYCOON_BANK.get();
            case GLADIATOR_ARENA -> TroveConfig.GLADIATOR_ARENA.get();
        };
    }

    private static int height(GenerationContext context, int x, int z, Heightmap.Types type) {
        return context.chunkGenerator().getFirstFreeHeight(x, z, type, context.heightAccessor(), context.randomState());
    }

    private static int netherFloor(GenerationContext context, int x, int z, WorldgenRandom random) {
        NoiseColumn column = context.chunkGenerator().getBaseColumn(x, z, context.heightAccessor(), context.randomState());
        for (int needed : NETHER_ROOM) {
            int free = 0;
            for (int y = 110; y > 33; y--) {
                if (column.getBlock(y).isAir()) {
                    free++;
                } else {
                    if (free >= needed && column.getBlock(y).getFluidState().isEmpty()) return y + 1;
                    free = 0;
                }
            }
        }
        return 45 + random.nextInt(35);
    }

    private static boolean nearVillage(GenerationContext context, ChunkPos chunk) {
        int radius = Math.max(VILLAGE_MIN_CHUNKS + 1, TroveConfig.VILLAGE_RADIUS.get());
        for (StructureSet set : context.registryAccess().registryOrThrow(Registries.STRUCTURE_SET)) {
            if (!(set.placement() instanceof RandomSpreadStructurePlacement placement)) continue;
            if (set.structures().stream().noneMatch(e -> e.structure().is(StructureTags.VILLAGE))) continue;
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    ChunkPos village = placement.getPotentialStructureChunk(context.seed(), chunk.x + dx * placement.spacing(), chunk.z + dz * placement.spacing());
                    int distance = village.getChessboardDistance(chunk);
                    if (distance < VILLAGE_MIN_CHUNKS || distance > radius) continue;
                    int vx = village.getMiddleBlockX();
                    int vz = village.getMiddleBlockZ();
                    int vy = height(context, vx, vz, Heightmap.Types.WORLD_SURFACE_WG);
                    Holder<Biome> biome = context.biomeSource().getNoiseBiome(QuartPos.fromBlock(vx), QuartPos.fromBlock(vy), QuartPos.fromBlock(vz), context.randomState().sampler());
                    if (set.structures().stream().anyMatch(e -> e.structure().value().biomes().contains(biome))) return true;
                }
            }
        }
        return false;
    }

    @Override
    public StructureType<?> type() {
        return ModRegistry.STRUCTURE.get();
    }
}
