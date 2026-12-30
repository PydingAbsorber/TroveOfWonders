package com.pyding.trove.old;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.gen.structure.MapGenVillage;
import net.minecraftforge.common.BiomeDictionary;

import java.util.HashMap;
import java.util.Map;

public final class Terrain {
    private final WorldServer world;
    private final Map<Long, Chunk> chunks = new HashMap<>();

    public record Place(World world, Biome biome) {
        public boolean is(String tag) {
            int dimension = world.provider.getDimension();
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
            return BiomeDictionary.hasType(biome, type);
        }
    }

    public Terrain(World world) {
        this.world = (WorldServer) world;
    }

    public static Place place(World world, int x, int z) {
        return new Place(world, world.getBiomeProvider().getBiome(new BlockPos(x, 0, z)));
    }

    public static boolean villageBiome(World world, int x, int z) {
        return world.getBiomeProvider().areBiomesViable(x, z, 0, MapGenVillage.VILLAGE_SPAWN_BIOMES);
    }

    private IBlockState state(int x, int y, int z) {
        Chunk chunk = chunks.computeIfAbsent((long) (x >> 4) << 32 | (z >> 4) & 0xFFFFFFFFL, key -> world.getChunkProvider().chunkGenerator.generateChunk(x >> 4, z >> 4));
        return chunk.getBlockState(x & 15, y, z & 15);
    }

    public boolean isAir(int x, int y, int z) {
        return state(x, y, z).getMaterial() == Material.AIR;
    }

    public boolean isLiquid(int x, int y, int z) {
        return state(x, y, z).getMaterial().isLiquid();
    }

    public int surface(int x, int z) {
        for (int y = 254; y > 0; y--) if (!isAir(x, y, z)) return y + 1;
        return 0;
    }

    public int floor(int x, int z) {
        for (int y = 254; y > 0; y--) if (state(x, y, z).getMaterial().blocksMovement()) return y + 1;
        return 0;
    }
}
