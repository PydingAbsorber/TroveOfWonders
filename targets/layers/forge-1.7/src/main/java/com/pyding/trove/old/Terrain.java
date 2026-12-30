package com.pyding.trove.old;

import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.structure.MapGenVillage;
import net.minecraftforge.common.BiomeDictionary;

import java.util.HashMap;
import java.util.Map;

public final class Terrain {
    private final WorldServer world;
    private final Map<Long, Chunk> chunks = new HashMap<>();

    public record Place(World world, BiomeGenBase biome) {
        public boolean is(String tag) {
            int dimension = world.provider.dimensionId;
            return switch (tag) {
                case "nether" -> dimension == -1;
                case "end" -> dimension == 1;
                case "desert" -> has(BiomeDictionary.Type.SANDY) && has(BiomeDictionary.Type.HOT) && has(BiomeDictionary.Type.DRY) && !has(BiomeDictionary.Type.BEACH) && !has(BiomeDictionary.Type.MESA);
                case "ocean" -> has(BiomeDictionary.Type.OCEAN);
                case "magical" -> has(BiomeDictionary.Type.MAGICAL);
                case "plains" -> has(BiomeDictionary.Type.PLAINS);
                case "savanna" -> has(BiomeDictionary.Type.SAVANNA);
                case "mesa" -> has(BiomeDictionary.Type.MESA);
                default -> false;
            };
        }

        private boolean has(BiomeDictionary.Type type) {
            return BiomeDictionary.isBiomeOfType(biome, type);
        }
    }

    public Terrain(World world) {
        this.world = (WorldServer) world;
    }

    public static Place place(World world, int x, int z) {
        return new Place(world, world.getWorldChunkManager().getBiomeGenAt(x, z));
    }

    public static boolean villageBiome(World world, int x, int z) {
        return world.getWorldChunkManager().areBiomesViable(x, z, 0, MapGenVillage.villageSpawnBiomes);
    }

    private Material material(int x, int y, int z) {
        Chunk chunk = chunks.computeIfAbsent((long) (x >> 4) << 32 | (z >> 4) & 0xFFFFFFFFL, key -> world.theChunkProviderServer.currentChunkProvider.provideChunk(x >> 4, z >> 4));
        return chunk.getBlock(x & 15, y, z & 15).getMaterial();
    }

    public boolean isAir(int x, int y, int z) {
        return material(x, y, z) == Material.air;
    }

    public boolean isLiquid(int x, int y, int z) {
        return material(x, y, z).isLiquid();
    }

    public int surface(int x, int z) {
        for (int y = 254; y > 0; y--) if (!isAir(x, y, z)) return y + 1;
        return 0;
    }

    public int floor(int x, int z) {
        for (int y = 254; y > 0; y--) if (material(x, y, z).blocksMovement()) return y + 1;
        return 0;
    }
}
