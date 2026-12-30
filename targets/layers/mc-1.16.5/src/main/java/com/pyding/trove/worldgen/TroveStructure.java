package com.pyding.trove.worldgen;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.pyding.trove.TroveConfig;
import com.pyding.trove.TroveOfWonders;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldgenRandom;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.StructureFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureManager;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

public class TroveStructure extends StructureFeature<NoneFeatureConfiguration> {
    private static final Set<ResourceLocation> MAGICAL = magical();
    private static final int MAX_SLOPE = 9;
    private static final int VILLAGE_MIN_CHUNKS = 4;
    private static final int SUBMERGED_DEPTH = 14;
    private static final int[] NETHER_ROOM = {24, 15, 8};
    public final DungeonKind kind;

    public TroveStructure(DungeonKind kind) {
        super(NoneFeatureConfiguration.CODEC);
        this.kind = kind;
    }

    private static Set<ResourceLocation> magical() {
        Set<ResourceLocation> ids = new HashSet<>();
        try (InputStreamReader reader = new InputStreamReader(TroveStructure.class.getResourceAsStream("/data/trove_of_wonders/tags/worldgen/biome/magical.json"), StandardCharsets.UTF_8)) {
            for (JsonElement entry : new JsonParser().parse(reader).getAsJsonObject().getAsJsonArray("values")) {
                String id = entry.isJsonObject() ? entry.getAsJsonObject().get("id").getAsString() : entry.getAsString();
                if (!id.startsWith("#")) ids.add(new ResourceLocation(id));
            }
        } catch (Exception e) {
            TroveOfWonders.LOGGER.error("Cannot read the list of magical biomes", e);
        }
        return ids;
    }

    public StructureFeatureConfiguration placement() {
        return switch (kind) {
            case DESERT_TOMB -> new StructureFeatureConfiguration(24, 10, 719230100);
            case SUNKEN_TEMPLE -> new StructureFeatureConfiguration(24, 10, 719238019);
            case INFERNAL_CASINO -> new StructureFeatureConfiguration(16, 7, 719245938);
            case MAGIC_TOWER -> new StructureFeatureConfiguration(20, 9, 719253857);
            case TYCOON_VILLA -> new StructureFeatureConfiguration(24, 10, 719261776);
            case TYCOON_VAULT -> new StructureFeatureConfiguration(18, 8, 719269695);
            case TYCOON_BANK -> new StructureFeatureConfiguration(5, 2, 719277614);
            case GLADIATOR_ARENA -> new StructureFeatureConfiguration(26, 11, 719284451);
        };
    }

    public boolean fits(ResourceLocation id, Biome.BiomeCategory category) {
        boolean nether = category == Biome.BiomeCategory.NETHER, end = category == Biome.BiomeCategory.THEEND, magical = MAGICAL.contains(id);
        return switch (kind) {
            case DESERT_TOMB -> category == Biome.BiomeCategory.DESERT;
            case SUNKEN_TEMPLE -> category == Biome.BiomeCategory.OCEAN;
            case INFERNAL_CASINO -> nether;
            case MAGIC_TOWER -> magical || !nether && !end && category != Biome.BiomeCategory.NONE;
            case TYCOON_VILLA, TYCOON_VAULT, TYCOON_BANK -> !nether && !end && category != Biome.BiomeCategory.NONE;
            case GLADIATOR_ARENA -> category == Biome.BiomeCategory.PLAINS || category == Biome.BiomeCategory.SAVANNA || category == Biome.BiomeCategory.MESA;
        };
    }

    public boolean adjustsSurface() {
        return kind.onSurface();
    }

    @Override
    public GenerationStep.Decoration step() {
        return kind == DungeonKind.INFERNAL_CASINO || kind == DungeonKind.TYCOON_VAULT ? GenerationStep.Decoration.UNDERGROUND_STRUCTURES : GenerationStep.Decoration.SURFACE_STRUCTURES;
    }

    @Override
    public String getFeatureName() {
        return TroveOfWonders.id(kind.getSerializedName()).toString();
    }

    @Override
    public StructureStartFactory<NoneFeatureConfiguration> getStartFactory() {
        return Start::new;
    }

    private record Context(ChunkGenerator generator, RegistryAccess registries, long seed) {
        int height(int x, int z, Heightmap.Types type) {
            return generator.getFirstFreeHeight(x, z, type);
        }

        Biome biome(int x, int y, int z) {
            return generator.getBiomeSource().getNoiseBiome(x >> 2, y >> 2, z >> 2);
        }

        ResourceLocation id(Biome biome) {
            return registries.registryOrThrow(Registry.BIOME_REGISTRY).getKey(biome);
        }
    }

    private final class Start extends StructureStart<NoneFeatureConfiguration> {
        private final long seed;

        Start(StructureFeature<NoneFeatureConfiguration> feature, int x, int z, BoundingBox box, int references, long seed) {
            super(feature, x, z, box, references, seed);
            this.seed = seed;
        }

        @Override
        public void generatePieces(RegistryAccess registries, ChunkGenerator generator, StructureManager structures, int chunkX, int chunkZ, Biome biome, NoneFeatureConfiguration config) {
            TrovePiece piece = find(new Context(generator, registries, seed), new ChunkPos(chunkX, chunkZ), random);
            if (piece == null) return;
            pieces.add(piece);
            calculateBoundingBox();
        }
    }

    private TrovePiece find(Context context, ChunkPos chunk, WorldgenRandom random) {
        if (!TroveConfig.NATURAL_CHESTS.get()) return null;
        int x = chunk.getMinBlockX() + 8;
        int z = chunk.getMinBlockZ() + 8;
        double roll = random.nextDouble();
        if (roll >= maxChance()) return null;
        if (kind == DungeonKind.TYCOON_BANK && !nearVillage(context, chunk)) return null;
        int y;
        if (kind == DungeonKind.INFERNAL_CASINO) {
            y = netherFloor(context, x, z, random);
        } else {
            int surface = context.height(x, z, Heightmap.Types.WORLD_SURFACE_WG);
            int solid = context.height(x, z, Heightmap.Types.OCEAN_FLOOR_WG);
            if (kind == DungeonKind.SUNKEN_TEMPLE) {
                if (surface - solid < SUBMERGED_DEPTH) return null;
                y = solid;
            } else if (kind == DungeonKind.TYCOON_VAULT) {
                int top = Math.min(solid - 16, 40);
                int bottom = 14;
                if (top <= bottom) return null;
                y = bottom + random.nextInt(top - bottom);
            } else {
                if (surface != solid) return null;
                int min = surface;
                int max = surface;
                int sum = surface;
                int d = kind.halfSize - 4;
                for (int i = 0; i < 9; i++) {
                    if (i == 4) continue;
                    int cx = x + (i % 3 - 1) * d;
                    int cz = z + (i / 3 - 1) * d;
                    int h = context.height(cx, cz, Heightmap.Types.WORLD_SURFACE_WG);
                    if (h != context.height(cx, cz, Heightmap.Types.OCEAN_FLOOR_WG)) return null;
                    min = Math.min(min, h);
                    max = Math.max(max, h);
                    sum += h;
                }
                if (max - min > MAX_SLOPE || min <= 8) return null;
                y = Math.round(sum / 9F);
            }
        }
        BlockPos pos = new BlockPos(x, y, z);
        Biome biome = context.biome(x, y, z);
        if (!fits(context.id(biome), biome.getBiomeCategory()) || roll >= chance(MAGICAL.contains(context.id(biome)))) return null;
        boolean end = biome.getBiomeCategory() == Biome.BiomeCategory.THEEND;
        if (end && (long) x * x + (long) z * z < 1000L * 1000L) return null;
        Rotation rotation = Rotation.getRandom(random);
        return new TrovePiece(kind, pos, rotation, random.nextLong(), end);
    }

    private double maxChance() {
        return kind == DungeonKind.MAGIC_TOWER ? Math.max(TroveConfig.MAGIC_TOWER_ANYWHERE.get(), TroveConfig.MAGIC_TOWER_MAGICAL.get()) : chance(false);
    }

    private double chance(boolean magical) {
        return switch (kind) {
            case DESERT_TOMB -> TroveConfig.DESERT_TOMB.get();
            case SUNKEN_TEMPLE -> TroveConfig.SUNKEN_TEMPLE.get();
            case INFERNAL_CASINO -> TroveConfig.INFERNAL_CASINO.get();
            case MAGIC_TOWER -> (magical ? TroveConfig.MAGIC_TOWER_MAGICAL : TroveConfig.MAGIC_TOWER_ANYWHERE).get();
            case TYCOON_VILLA -> TroveConfig.TYCOON_VILLA.get();
            case TYCOON_VAULT -> TroveConfig.TYCOON_VAULT.get();
            case TYCOON_BANK -> TroveConfig.TYCOON_BANK.get();
            case GLADIATOR_ARENA -> TroveConfig.GLADIATOR_ARENA.get();
        };
    }

    private static int netherFloor(Context context, int x, int z, WorldgenRandom random) {
        BlockGetter column = context.generator.getBaseColumn(x, z);
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(x, 0, z);
        for (int needed : NETHER_ROOM) {
            int free = 0;
            for (int y = 110; y > 33; y--) {
                BlockState state = column.getBlockState(pos.set(x, y, z));
                if (state.isAir()) {
                    free++;
                } else {
                    if (free >= needed && state.getFluidState().isEmpty()) return y + 1;
                    free = 0;
                }
            }
        }
        return 45 + random.nextInt(35);
    }

    private static boolean nearVillage(Context context, ChunkPos chunk) {
        StructureFeatureConfiguration placement = context.generator.getSettings().getConfig(StructureFeature.VILLAGE);
        if (placement == null) return false;
        int radius = Math.max(VILLAGE_MIN_CHUNKS + 1, TroveConfig.VILLAGE_RADIUS.get());
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                ChunkPos village = StructureFeature.VILLAGE.getPotentialFeatureChunk(placement, context.seed, new WorldgenRandom(), chunk.x + dx * placement.spacing(), chunk.z + dz * placement.spacing());
                int distance = Math.max(Math.abs(village.x - chunk.x), Math.abs(village.z - chunk.z));
                if (distance < VILLAGE_MIN_CHUNKS || distance > radius) continue;
                if (context.biome((village.x << 4) + 9, 0, (village.z << 4) + 9).getGenerationSettings().isValidStart(StructureFeature.VILLAGE)) return true;
            }
        }
        return false;
    }
}
