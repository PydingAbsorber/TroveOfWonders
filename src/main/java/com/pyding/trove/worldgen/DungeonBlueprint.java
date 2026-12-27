package com.pyding.trove.worldgen;

import com.pyding.trove.ModRegistry;
import com.pyding.trove.block.TroveChestBlock;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BaseCoralPlantTypeBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

final class DungeonBlueprint {
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState WATER = Blocks.WATER.defaultBlockState();

    private final DungeonKind kind;
    private final Canvas canvas;

    DungeonBlueprint(DungeonKind kind, long seed, boolean end) {
        this.kind = kind;
        this.canvas = new Canvas(seed, end);
        switch (kind) {
            case DESERT_TOMB -> DesertBuild.build(canvas);
            case INFERNAL_CASINO -> CasinoBuild.build(canvas);
            case TYCOON_BANK -> TycoonBuilds.greenhouse(canvas);
            case TYCOON_VILLA -> TycoonBuilds.pavilion(canvas);
            case MAGIC_TOWER -> {
                if ((seed >> 7 & 1) == 0) MagicBuilds.hat(canvas);
                else MagicBuilds.shroom(canvas);
            }
            default -> {}
        }
    }

    @Nullable
    BlockState at(int x, int y, int z, RandomSource r) {
        if (x == 0 && z == 0 && y == 1) {
            return ModRegistry.CHESTS.get(kind.chest).get().defaultBlockState().setValue(TroveChestBlock.SEALED, true)
                    .setValue(TroveChestBlock.WATERLOGGED, kind == DungeonKind.SUNKEN_TEMPLE).setValue(TroveChestBlock.FACING, Direction.NORTH);
        }
        return switch (kind) {
            case SUNKEN_TEMPLE -> temple(x, y, z, r);
            case TYCOON_VAULT -> vault(x, y, z, r);
            case GLADIATOR_ARENA -> arena(x, y, z, r);
            default -> canvas.get(x, y, z);
        };
    }

    private static BlockState b(Block block) {
        return block.defaultBlockState();
    }

    private static int cheb(int x, int z) {
        return Math.max(Math.abs(x), Math.abs(z));
    }

    private static BlockState pick(RandomSource r, Block... blocks) {
        return b(blocks[r.nextInt(blocks.length)]);
    }

    private static BlockState lantern(Block block, boolean hanging) {
        return b(block).setValue(LanternBlock.HANGING, hanging);
    }

    private static BlockState glazed(Block block, int x, int z) {
        Direction[] turns = {Direction.NORTH, Direction.EAST, Direction.WEST, Direction.SOUTH};
        return b(block).setValue(BlockStateProperties.HORIZONTAL_FACING, turns[(x & 1) + (z & 1) * 2]);
    }

    private static BlockState barrel() {
        return b(Blocks.BARREL).setValue(BarrelBlock.FACING, Direction.UP);
    }

    private static BlockState candles(Block block, RandomSource r) {
        return b(block).setValue(CandleBlock.CANDLES, 1 + r.nextInt(4)).setValue(CandleBlock.LIT, true);
    }

    private static BlockState stairs(Block block, Direction facing) {
        return b(block).setValue(StairBlock.FACING, facing);
    }

    @Nullable
    private static BlockState podium(int x, int y, int z, Block block, Block accent, Block slab) {
        if (y != 0 || cheb(x, z) > 2) return null;
        if (cheb(x, z) == 2) return b(slab);
        return b(x == 0 || z == 0 ? block : accent);
    }

    private static final Block[] CORAL_BLOCKS = {Blocks.TUBE_CORAL_BLOCK, Blocks.BRAIN_CORAL_BLOCK, Blocks.BUBBLE_CORAL_BLOCK, Blocks.FIRE_CORAL_BLOCK, Blocks.HORN_CORAL_BLOCK};
    private static final Block[] CORALS = {Blocks.TUBE_CORAL, Blocks.BRAIN_CORAL_FAN, Blocks.BUBBLE_CORAL, Blocks.FIRE_CORAL_FAN, Blocks.HORN_CORAL,
            Blocks.TUBE_CORAL_FAN, Blocks.BRAIN_CORAL, Blocks.BUBBLE_CORAL_FAN, Blocks.FIRE_CORAL, Blocks.HORN_CORAL_FAN};

    private BlockState temple(int x, int y, int z, RandomSource r) {
        double flat = Math.sqrt(x * x + z * z);
        double dist = Math.sqrt(x * x + z * z + Math.max(0, y) * Math.max(0, y));
        if (y < 0) {
            if (flat > 11.8) return null;
            if (y < -1) return b(Blocks.PRISMARINE_BRICKS);
            if (flat > 9.5) return b(Blocks.DARK_PRISMARINE);
            if (cheb(x, z) == 3 || Math.abs(x) == Math.abs(z) && flat > 6) return b(Blocks.SEA_LANTERN);
            if (x == 0 || z == 0) return b(Blocks.DARK_PRISMARINE);
            if (flat > 6 && flat <= 7.2) return glazed(Blocks.CYAN_GLAZED_TERRACOTTA, x, z);
            return pick(r, Blocks.PRISMARINE_BRICKS, Blocks.PRISMARINE_BRICKS, Blocks.PRISMARINE);
        }
        if (z < -8 && Math.abs(x) <= 3 && y <= 4 && flat <= 12.5) {
            boolean opening = Math.abs(x) <= 1 && y <= 3 || Math.abs(x) == 2 && y <= 2;
            if (opening) return WATER;
            return b(y == 4 && x == 0 ? Blocks.SEA_LANTERN : Blocks.DARK_PRISMARINE);
        }
        if (dist > 11.5) return y == 12 && flat < 1 ? b(Blocks.SEA_LANTERN) : null;
        if (dist > 10.4) {
            boolean rib = x == 0 || z == 0 || Math.abs(Math.abs(x) - Math.abs(z)) == 0;
            if (y <= 1) return b(Blocks.PRISMARINE_BRICKS);
            if (rib || y == 2 || y == 6) return b(Blocks.DARK_PRISMARINE);
            return b((x * 3 + y + z * 5 & 3) == 0 ? Blocks.LIGHT_BLUE_STAINED_GLASS : Blocks.CYAN_STAINED_GLASS);
        }
        BlockState podium = podium(x, y, z, Blocks.PRISMARINE_BRICKS, Blocks.SEA_LANTERN, Blocks.DARK_PRISMARINE_SLAB);
        if (podium != null) return podium.hasProperty(BlockStateProperties.WATERLOGGED) ? podium.setValue(BlockStateProperties.WATERLOGGED, true) : podium;
        if (Math.abs(x) == 5 && Math.abs(z) == 5) return b(y == 5 ? Blocks.SEA_LANTERN : Blocks.PRISMARINE_BRICKS);
        if (y == 0 && z == 8 && Math.abs(x) == 3) return barrel();
        boolean aisle = Math.abs(x) <= 2 && z < 0;
        if (flat > 6 && !aisle) {
            if (y == 0 && r.nextInt(4) == 0) return pick(r, CORAL_BLOCKS);
            if (y <= 1 && r.nextInt(5) == 0 && y == 0) return pick(r, CORALS).setValue(BaseCoralPlantTypeBlock.WATERLOGGED, true);
            if (y == 0 && r.nextInt(6) == 0) return b(Blocks.SEAGRASS);
        }
        return WATER;
    }

    private BlockState vault(int x, int y, int z, RandomSource r) {
        double d = Math.sqrt(x * x + z * z);
        int ax = Math.abs(x);
        int az = Math.abs(z);
        boolean gate = (ax <= 1 || az <= 1) && y >= 0 && y <= 2;
        boolean gateFrame = (ax <= 2 || az <= 2) && y >= -1 && y <= 3;
        if (d > 11.4) {
            if (cheb(x, z) > 13 || !gateFrame) return null;
            return gate ? AIR : b(Blocks.POLISHED_DEEPSLATE);
        }
        if (y < 0) {
            if (y < -1) return b(Blocks.POLISHED_DEEPSLATE);
            if (d > 9.6) return b(Blocks.SMOOTH_STONE);
            if (d > 5 && d < 6.8 && Math.abs(Math.sin(Math.atan2(z, x) * 2.5)) < 0.35) return b(Blocks.YELLOW_TERRACOTTA);
            if (d > 7.6 && d < 8.6 || d > 3.6 && d < 4.4) return b(Blocks.POLISHED_GRANITE);
            return b((x + z & 1) == 0 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES);
        }
        double shell = Math.sqrt(x * x + z * z + Math.pow(Math.max(0, y - 3) * 1.3, 2));
        if (shell > 11.4) return null;
        if (y == 9 || shell > 9.6) {
            if (gate) return AIR;
            if (gateFrame) return b(Blocks.SMOOTH_STONE);
            if (y == 9) return b(Blocks.SMOOTH_STONE);
            if (y == 5) return b(Blocks.TUFF_BRICKS);
            if (y == 4) return b((x + z) % 3 == 0 ? Blocks.OCHRE_FROGLIGHT : Blocks.ORANGE_TERRACOTTA);
            if (y >= 1 && y <= 3) return b((x + y + z & 1) == 0 ? Blocks.CHISELED_TUFF_BRICKS : Blocks.SMOOTH_STONE);
            return b(Blocks.POLISHED_DEEPSLATE);
        }
        BlockState podium = podium(x, y, z, Blocks.LIME_GLAZED_TERRACOTTA, Blocks.HONEYCOMB_BLOCK, Blocks.SMOOTH_STONE_SLAB);
        if (podium != null) return podium;
        if (ax == 5 && az == 5) return b(y % 3 == 0 ? Blocks.HONEYCOMB_BLOCK : Blocks.SMOOTH_STONE);
        if (ax == 6 && az == 6 && y == 0) return barrel();
        if (d > 7.5 && ax > 2 && az > 2) {
            if (y == 0 && r.nextInt(3) > 0) return pick(r, Blocks.HONEYCOMB_BLOCK, Blocks.YELLOW_TERRACOTTA, Blocks.DECORATED_POT, Blocks.HAY_BLOCK);
        }
        if (y == 7 && ax == 3 && az == 3) return lantern(Blocks.LANTERN, true);
        if (y == 8 && ax == 3 && az == 3) return b(Blocks.CHAIN);
        return AIR;
    }

    @Nullable
    private static BlockState arena(int x, int y, int z, RandomSource r) {
        int ax = Math.abs(x);
        int az = Math.abs(z);
        double d = Math.sqrt(x * x + z * z);
        double angle = Math.atan2(z, x);
        if (d > 15.6) return az > 14 && ax <= 2 && y < 0 && az <= 16 ? b(y == -1 ? Blocks.SMOOTH_STONE : Blocks.STONE_BRICKS) : null;
        if (y < -1) return b(Blocks.STONE_BRICKS);
        if (y == -1) {
            if (d > 9.3) return b(ax <= 1 && az > 9 ? Blocks.SMOOTH_STONE : Blocks.STONE_BRICKS);
            if (d > 5 && d <= 6) return b(Blocks.RED_SAND);
            return pick(r, Blocks.SAND, Blocks.SAND, Blocks.SAND, Blocks.SAND, Blocks.SMOOTH_SANDSTONE, Blocks.RED_SAND);
        }
        if (d > 9.3 && ax <= 2 && az > 6 && y <= 3) {
            if (ax == 2 || y == 3) return b(ax == 0 ? Blocks.CHISELED_STONE_BRICKS : Blocks.POLISHED_ANDESITE);
            return z > 0 && d <= 10.5 ? b(Blocks.IRON_BARS) : AIR;
        }
        int sector = Math.floorMod((int) Math.round(angle * 12 / Math.PI), 24);
        if (d > 14.4) {
            if (y <= 4) {
                if (sector % 3 == 0) return b(Blocks.POLISHED_ANDESITE);
                return b(y >= 1 && y <= 3 && sector % 3 == 1 && sector % 2 == 0 ? Blocks.RED_WOOL : r.nextInt(5) == 0 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS);
            }
            if (y <= 6) return sector % 3 == 0 ? b(Blocks.POLISHED_ANDESITE) : AIR;
            if (y == 7) return b(sector % 3 == 0 ? Blocks.CHISELED_STONE_BRICKS : Blocks.STONE_BRICKS);
            if (y == 8) return sector % 3 == 0 ? b(Blocks.STONE_BRICK_WALL) : (x + z & 1) == 0 ? b(Blocks.STONE_BRICK_SLAB) : null;
            return sector % 6 == 0 ? lantern(Blocks.LANTERN, false) : null;
        }
        if (d > 10.5) {
            int seat = 2 + (int) ((d - 10.5) / 1.3);
            if (y < seat) return b(Blocks.STONE_BRICKS);
            if (y == seat) return stairs(Blocks.STONE_BRICK_STAIRS, outward(x, z));
            return AIR;
        }
        if (d > 9.3) {
            if (y <= 1) return b(sector % 3 == 0 ? Blocks.POLISHED_ANDESITE : r.nextInt(4) == 0 ? Blocks.CRACKED_STONE_BRICKS : Blocks.STONE_BRICKS);
            if (y == 2) return b(sector % 3 == 0 ? Blocks.CHISELED_STONE_BRICKS : Blocks.STONE_BRICKS);
            return y == 3 && sector % 3 == 0 ? lantern(Blocks.LANTERN, false) : AIR;
        }
        BlockState podium = podium(x, y, z, Blocks.CHISELED_STONE_BRICKS, Blocks.POLISHED_ANDESITE, Blocks.STONE_BRICK_SLAB);
        if (podium != null) return podium;
        if (ax == 5 && az == 5) return y == 0 ? b(Blocks.HAY_BLOCK) : y == 1 ? b(Blocks.TARGET) : AIR;
        if (y == 0) {
            if (ax == 8 && az == 2) return barrel();
            if (x == 7 && z == -4) return b(Blocks.DAMAGED_ANVIL);
            if (x == -7 && z == -4) return b(Blocks.SMITHING_TABLE);
            if (d > 6.5 && ax > 2 && r.nextInt(16) == 0) return b(r.nextInt(3) == 0 ? Blocks.BONE_BLOCK : Blocks.SKELETON_SKULL);
        }
        return AIR;
    }

    private static Direction outward(int x, int z) {
        if (Math.abs(x) > Math.abs(z)) return x > 0 ? Direction.EAST : Direction.WEST;
        return z > 0 ? Direction.SOUTH : Direction.NORTH;
    }
}
