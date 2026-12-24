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
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jetbrains.annotations.Nullable;

final class DungeonBlueprint {
    private static final BlockState AIR = Blocks.AIR.defaultBlockState();
    private static final BlockState WATER = Blocks.WATER.defaultBlockState();

    private final DungeonKind kind;
    private final boolean end;

    DungeonBlueprint(DungeonKind kind, boolean end) {
        this.kind = kind;
        this.end = end;
    }

    @Nullable
    BlockState at(int x, int y, int z, RandomSource r) {
        if (x == 0 && z == 0 && y == 1) {
            return ModRegistry.CHESTS.get(kind.chest).get().defaultBlockState().setValue(TroveChestBlock.SEALED, true)
                    .setValue(TroveChestBlock.WATERLOGGED, kind == DungeonKind.SUNKEN_TEMPLE).setValue(TroveChestBlock.FACING, Direction.NORTH);
        }
        return switch (kind) {
            case DESERT_TOMB -> tomb(x, y, z, r);
            case SUNKEN_TEMPLE -> temple(x, y, z, r);
            case INFERNAL_CASINO -> casino(x, y, z, r);
            case MAGIC_TOWER -> tower(x, y, z, r);
            case TYCOON_VILLA -> villa(x, y, z, r);
            case TYCOON_VAULT -> vault(x, y, z, r);
            case TYCOON_BANK -> bank(x, y, z, r);
            case GLADIATOR_ARENA -> arena(x, y, z, r);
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

    private static BlockState hedge(RandomSource r) {
        return b(r.nextInt(3) == 0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.AZALEA_LEAVES).setValue(BlockStateProperties.PERSISTENT, true);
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

    private static BlockState ringStairs(Block block, int x, int z) {
        if (Math.abs(x) > Math.abs(z)) return stairs(block, x > 0 ? Direction.WEST : Direction.EAST);
        return stairs(block, z > 0 ? Direction.NORTH : Direction.SOUTH);
    }

    @Nullable
    private static BlockState podium(int x, int y, int z, Block block, Block accent, Block slab) {
        if (y != 0 || cheb(x, z) > 2) return null;
        if (cheb(x, z) == 2) return b(slab);
        return b(x == 0 || z == 0 ? block : accent);
    }

    private BlockState tomb(int x, int y, int z, RandomSource r) {
        int c = cheb(x, z);
        int w = 13 - Math.max(0, y);
        if (z == -15 && Math.abs(x) == 4 && y >= -4) {
            if (y < 0) return b(Blocks.SANDSTONE);
            return y <= 4 ? b(y == 2 ? Blocks.CHISELED_SANDSTONE : Blocks.CUT_SANDSTONE) : y == 5 ? b(Blocks.YELLOW_GLAZED_TERRACOTTA) : null;
        }
        if (z < -13 && Math.abs(x) <= 1) return y == -1 ? b(Blocks.SMOOTH_SANDSTONE) : y < -1 ? b(Blocks.SANDSTONE) : y <= 3 ? AIR : null;
        if (y > 13 || c > w) return null;
        if (y < -1) return b(Blocks.SANDSTONE);
        if (y == -1) {
            if (c > 9) return b(Blocks.SMOOTH_SANDSTONE);
            if (c == 8) return b((x + z & 1) == 0 ? Blocks.ORANGE_TERRACOTTA : Blocks.BLUE_TERRACOTTA);
            if (c == 3) return b(Blocks.BLUE_TERRACOTTA);
            if (Math.abs(x) == Math.abs(z)) return b(Blocks.CHISELED_SANDSTONE);
            return pick(r, Blocks.SMOOTH_SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.SAND);
        }
        boolean corridor = z < 0 && Math.abs(x) <= 1 && y <= 2;
        boolean room = c <= 9 && c <= w - 2;
        if (corridor && !room) return AIR;
        if (z <= -9 && Math.abs(x) == 2 && y <= 3 && !room) return b(y == 3 ? Blocks.CHISELED_SANDSTONE : Blocks.CUT_SANDSTONE);
        if (z <= -9 && Math.abs(x) <= 1 && y == 3 && !room) return b(x == 0 ? Blocks.BLUE_GLAZED_TERRACOTTA : Blocks.CHISELED_SANDSTONE);
        if (!room) {
            if (y == 13) return b(Blocks.YELLOW_GLAZED_TERRACOTTA);
            if (c == w && z == -w && Math.abs(x) <= 2 && y > 4) return Math.abs(x) == 2 ? b(Blocks.CHISELED_SANDSTONE) : stairs(Blocks.SMOOTH_SANDSTONE_STAIRS, Direction.SOUTH);
            if (c == w && Math.abs(x) == Math.abs(z)) return b(y % 2 == 0 ? Blocks.ORANGE_TERRACOTTA : Blocks.CUT_SANDSTONE);
            if (c == w) return b(y % 3 == 0 ? Blocks.CUT_SANDSTONE : Blocks.SMOOTH_SANDSTONE);
            if (c <= 10 && y == 2) return b(Blocks.CHISELED_SANDSTONE);
            if (c <= 10 && y == 3) return b((x + z & 1) == 0 ? Blocks.BLUE_GLAZED_TERRACOTTA : Blocks.ORANGE_TERRACOTTA);
            if (y == 7) return b(Blocks.BLUE_TERRACOTTA);
            return pick(r, Blocks.SANDSTONE, Blocks.CUT_SANDSTONE, Blocks.SMOOTH_SANDSTONE);
        }
        BlockState podium = podium(x, y, z, Blocks.CHISELED_SANDSTONE, Blocks.YELLOW_GLAZED_TERRACOTTA, Blocks.CUT_SANDSTONE_SLAB);
        if (podium != null) return podium;
        if (Math.abs(x) == 5 && Math.abs(z) == 5) return b(y == 0 || y == 4 ? Blocks.CHISELED_SANDSTONE : y == 2 ? Blocks.ORANGE_TERRACOTTA : Blocks.CUT_SANDSTONE);
        if (Math.max(Math.abs(x), Math.abs(z)) == 5 && y == 5 && c <= w - 3) return b((x + z & 1) == 0 ? Blocks.CUT_SANDSTONE : Blocks.BLUE_TERRACOTTA);
        if (Math.abs(x) == 8 && Math.abs(z) == 8) return y == 0 ? b(Blocks.CHISELED_SANDSTONE) : y == 1 ? lantern(Blocks.LANTERN, false) : AIR;
        if (Math.abs(x) == 8 && Math.abs(z) <= 4 && Math.abs(z) >= 2) {
            if (y == 0) return b(Math.abs(z) == 3 ? Blocks.CHISELED_SANDSTONE : Blocks.YELLOW_GLAZED_TERRACOTTA);
            if (y == 1) return b(Blocks.SMOOTH_SANDSTONE_SLAB);
        }
        if (y == 0) {
            if (z == 9 && Math.abs(x) == 6) return barrel();
            if (z == 9 && x == 0) return b(Blocks.BLUE_GLAZED_TERRACOTTA);
            if (c == 9 && r.nextInt(7) == 0 && Math.abs(x) > 2) return b(Blocks.DECORATED_POT);
            if (c >= 6 && r.nextInt(14) == 0) return b(Blocks.SAND);
        }
        if (z == 9 && x == 0 && y <= 2) return b(y == 1 ? Blocks.CHISELED_SANDSTONE : Blocks.YELLOW_GLAZED_TERRACOTTA);
        if (y == 9 && c == 0) return b(Blocks.CHAIN);
        if (y == 8 && c == 0) return lantern(Blocks.LANTERN, true);
        return y == 10 && c == 0 ? b(Blocks.CHAIN) : AIR;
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

    private BlockState casino(int x, int y, int z, RandomSource r) {
        int ax = Math.abs(x);
        int az = Math.abs(z);
        int c = cheb(x, z);
        int cut = ax + az;
        if (az > 10 && ax <= 2 && c <= 17) {
            if (y == -1) return b(ax == 2 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS);
            if (y == 0 && ax == 2) return az % 3 == 0 ? b(Blocks.POLISHED_BLACKSTONE_BRICK_WALL) : AIR;
            if (y == 1 && ax == 2 && az % 3 == 0) return lantern(Blocks.LANTERN, false);
            return y >= 0 && y <= 4 ? AIR : null;
        }
        if (y < -1) {
            return c <= 10 + (y + 1) * 2 && cut <= 16 + (y + 1) * 2 ? pick(r, Blocks.BLACKSTONE, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS) : null;
        }
        if (c > 10 || cut > 16) return null;
        boolean wall = c == 10 || cut >= 16;
        if (y == -1) {
            if (wall) return b(Blocks.POLISHED_BLACKSTONE_BRICKS);
            double d = Math.sqrt(x * x + z * z);
            if (d > 3 && d <= 4 || d > 7.4 && d <= 8.3) return b(Blocks.MAGMA_BLOCK);
            if (d > 4 && d <= 7.4) {
                int pocket = Math.floorMod((int) Math.floor(Math.atan2(z, x) / (Math.PI / 8)), 16);
                return b(pocket == 0 ? Blocks.LIME_CONCRETE : (pocket & 1) == 0 ? Blocks.BLACK_CONCRETE : Blocks.RED_CONCRETE);
            }
            if (c == 9) return glazed(Blocks.YELLOW_GLAZED_TERRACOTTA, x, z);
            return b((x + z & 1) == 0 ? Blocks.RED_CONCRETE : Blocks.BLACK_CONCRETE);
        }
        if (y == 7) return b(wall ? Blocks.MAGMA_BLOCK : Blocks.POLISHED_BLACKSTONE);
        if (y == 8) return wall ? b((x + z & 1) == 0 ? Blocks.MAGMA_BLOCK : Blocks.SHROOMLIGHT) : b(Blocks.POLISHED_BLACKSTONE);
        if (y == 9 || y == 10) {
            if (ax < 5 || ax > 6 || az < 5 || az > 6) return null;
            return b((ax + az + y & 1) == 0 ? Blocks.WHITE_CONCRETE : (x > 0) == (z > 0) ? Blocks.RED_CONCRETE : Blocks.BLACK_CONCRETE);
        }
        if (y > 8) return null;
        if (wall) {
            if (ax <= 1 && az == 10 && y <= 3) return AIR;
            if (ax <= 2 && az == 10 && y <= 4) return b(Blocks.MAGMA_BLOCK);
            if (az == 10 && y == 5 && ax <= 2) return b(ax == 1 ? Blocks.RED_CONCRETE : Blocks.SHROOMLIGHT);
            if (y == 0 || y == 6) return b(Blocks.POLISHED_BLACKSTONE_BRICKS);
            if (y == 3 && (x + z & 1) == 0) return b(Blocks.SHROOMLIGHT);
            return b((ax == 10 ? az : ax) % 4 == 2 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.RED_NETHER_BRICKS);
        }
        BlockState podium = podium(x, y, z, Blocks.MAGMA_BLOCK, Blocks.POLISHED_BLACKSTONE, Blocks.POLISHED_BLACKSTONE_SLAB);
        if (podium != null) return podium;
        if (y == 0 && ax <= 1) return b(Blocks.RED_CARPET);
        if (ax == 9 && az <= 6 && az % 2 == 0) {
            if (y == 0) return b(Blocks.RED_CONCRETE);
            if (y == 1) return b(Blocks.TARGET);
            if (y == 2) return b(Blocks.MAGMA_BLOCK);
            if (y == 3) return b(Blocks.REDSTONE_LAMP).setValue(BlockStateProperties.LIT, false);
        }
        if (ax >= 5 && ax <= 6 && az >= 4 && az <= 6) {
            if (y == 0) return b(Blocks.CRIMSON_PLANKS);
            if (y == 1) return b(Blocks.GREEN_CARPET);
        }
        if (y == 0 && ax >= 4 && ax <= 7 && (az == 3 || az == 7) && (ax & 1) == 1) return stairs(Blocks.CRIMSON_STAIRS, (az == 3) == (z > 0) ? Direction.NORTH : Direction.SOUTH);
        if (y == 0 && az == 9 && ax == 5) return barrel();
        if (ax == 4 && az == 4 || c == 0) {
            if (y == 6) return b(Blocks.CHAIN);
            if (y == 5) return b(Blocks.SHROOMLIGHT);
        }
        return AIR;
    }

    private BlockState tower(int x, int y, int z, RandomSource r) {
        double d = Math.sqrt(x * x + z * z);
        Block brick = end ? Blocks.END_STONE_BRICKS : Blocks.DEEPSLATE_BRICKS;
        Block brick2 = end ? Blocks.END_STONE : Blocks.CRACKED_DEEPSLATE_BRICKS;
        Block trim = end ? Blocks.PURPUR_PILLAR : Blocks.POLISHED_DEEPSLATE;
        Block roof = end ? Blocks.PURPLE_CONCRETE : Blocks.PURPUR_BLOCK;
        double angle = Math.atan2(z, x);
        int sector = Math.floorMod((int) Math.round(angle / (Math.PI / 6)), 12);
        boolean onSpoke = Math.abs(Math.sin(angle * 4)) < 0.22;

        if (y < 0) {
            if (d > 10.5) return null;
            if (y < -1) return b(brick);
            if (d > 9.3) return b(trim);
            if (d > 7.5 && d <= 8.5) return b(Blocks.PURPLE_GLAZED_TERRACOTTA);
            double star = 3.4 + 3.2 * Math.pow(Math.abs(Math.cos(angle * 2)), 3);
            if (d <= star) return b(d > star - 1 ? Blocks.MAGENTA_GLAZED_TERRACOTTA : Blocks.PURPLE_CONCRETE);
            return b(end ? Blocks.PURPUR_BLOCK : Blocks.POLISHED_BLACKSTONE);
        }
        if (x == 0 && z == 5 && y <= 10) return b(trim);
        if (x == 0 && z == 4 && y <= 10) return b(Blocks.LADDER).setValue(LadderBlock.FACING, Direction.NORTH);

        if (y <= 8) {
            if (d > 10.5) return null;
            boolean door = z < 0 && Math.abs(x) <= 1 && y <= 3;
            if (d > 9.3) {
                if (door) return AIR;
                if (z < 0 && Math.abs(x) <= 2 && y <= 4) return b(Blocks.PURPLE_GLAZED_TERRACOTTA);
                if (y == 0 || y == 8) return b(trim);
                if (onSpoke) return b(trim);
                if (y >= 3 && y <= 6 && sector % 2 == 0) return b(Blocks.PURPLE_STAINED_GLASS);
                return b(r.nextInt(5) == 0 ? brick2 : brick);
            }
            if (y == 8) return b(d < 4 && d > 3 ? Blocks.PURPLE_GLAZED_TERRACOTTA : brick);
            BlockState podium = podium(x, y, z, Blocks.PURPLE_GLAZED_TERRACOTTA, Blocks.MAGENTA_GLAZED_TERRACOTTA, Blocks.PURPUR_SLAB);
            if (podium != null) return podium;
            if (d > 8.3 && !(z < 0 && Math.abs(x) <= 2)) {
                if (y <= 2 && sector % 2 == 1) return b(r.nextInt(4) == 0 ? Blocks.CHISELED_BOOKSHELF : Blocks.BOOKSHELF);
                if (y == 3 && sector % 2 == 1 && r.nextInt(2) == 0) return candles(Blocks.PURPLE_CANDLE, r);
                if (y == 0 && r.nextInt(4) == 0) return b(Blocks.AMETHYST_CLUSTER);
            }
            if (Math.abs(x) == 6 && Math.abs(z) == 3 && y == 0) return barrel();
            if (x == 5 && z == 5) return y == 0 ? b(Blocks.LECTERN) : AIR;
            if (x == -5 && z == 5) return y == 0 ? b(Blocks.BREWING_STAND) : AIR;
            if (Math.abs(x) == 4 && Math.abs(z) == 4) return y == 7 ? b(Blocks.CHAIN) : y == 6 ? lantern(Blocks.SOUL_LANTERN, true) : AIR;
            return AIR;
        }
        if (y <= 22) {
            if (y == 9) return d <= 10.5 ? b(d > 9.3 ? (Math.floorMod((int) Math.round(angle * 9), 2) == 0 ? trim : brick) : d > 6.4 ? roof : d > 5.4 ? trim : brick) : null;
            if (y == 10 && d > 9.3 && d <= 10.5 && Math.floorMod((int) Math.round(angle * 9), 2) == 0) return b(Blocks.PURPUR_SLAB);
            if (d > 6.4) return null;
            if (d > 5.3) {
                if (y % 6 == 3) return b(Blocks.PURPLE_GLAZED_TERRACOTTA);
                if (y % 6 <= 1 && onSpoke) return b(Blocks.PURPLE_STAINED_GLASS);
                return b(r.nextInt(5) == 0 ? brick2 : brick);
            }
            if (y == 22) return b(brick);
            if (y == 10 && d > 4.3 && z < 3) return b(r.nextInt(6) == 0 ? Blocks.BARREL : Blocks.BOOKSHELF);
            if (y == 11 && d > 4.3 && z < 3) return b(Blocks.BOOKSHELF);
            if (y == 12 && d > 4.3 && z < 3 && r.nextInt(3) == 0) return candles(Blocks.WHITE_CANDLE, r);
            if (x == 0 && z == 0) return y == 10 ? b(Blocks.LECTERN) : y >= 19 ? (y == 19 ? lantern(Blocks.SOUL_LANTERN, true) : b(Blocks.CHAIN)) : AIR;
            return AIR;
        }
        double rr = 8.2 - (y - 23) * 0.68;
        if (y >= 35) return x == 0 && z == 0 ? b(y == 35 ? Blocks.PURPLE_GLAZED_TERRACOTTA : Blocks.END_ROD) : null;
        if (d > rr) return null;
        if (y == 23 && d > 6.8) return b(Blocks.PURPUR_BLOCK);
        return d > rr - 1.4 ? b((y & 3) == 3 ? Blocks.PURPUR_PILLAR : onSpoke ? Blocks.MAGENTA_TERRACOTTA : roof) : AIR;
    }

    private BlockState villa(int x, int y, int z, RandomSource r) {
        int ax = Math.abs(x);
        int az = Math.abs(z);
        int c = cheb(x, z);
        if (y < 0) {
            if (c > 12) return null;
            if (y < -1) return b(Blocks.POLISHED_DIORITE);
            if (c == 12) return b(Blocks.WHITE_CONCRETE);
            if (c == 8) return glazed(Blocks.GREEN_GLAZED_TERRACOTTA, x, z);
            if (c == 4) return b(Blocks.GREEN_CONCRETE);
            return b((x + z & 1) == 0 ? Blocks.POLISHED_DIORITE : Blocks.POLISHED_ANDESITE);
        }
        if (y <= 6) {
            if (c > 12) return null;
            if (c == 12) return ax % 4 == 0 && az % 4 == 0 && y <= 5 ? b(Blocks.BONE_BLOCK) : y == 6 ? b(Blocks.WHITE_CONCRETE) : y == 0 && Math.min(ax, az) > 2 ? hedge(r) : AIR;
            if (y == 6 && c >= 10) return b(c == 11 ? Blocks.CALCITE : Blocks.WHITE_CONCRETE);
            if (c == 11) return AIR;
            if (c == 10) {
                if (az == 10 && ax <= 1 && y <= 3) return AIR;
                if (az == 10 && ax == 2 && y <= 3 || az == 10 && ax <= 2 && y == 4) return b(Blocks.HONEYCOMB_BLOCK);
                int along = ax == 10 ? az : ax;
                if (along == 10 || along % 4 == 2) return b(Blocks.BONE_BLOCK);
                if (y >= 1 && y <= 4 && along % 4 == 0) return b(Blocks.LIME_STAINED_GLASS);
                return b(Blocks.CALCITE);
            }
            BlockState interior = tycoonHall(x, y, z, r);
            return interior != null ? interior : AIR;
        }
        if (y == 7) return c <= 12 ? (c >= 9 ? b(c == 12 ? Blocks.POLISHED_DIORITE : Blocks.WHITE_CONCRETE) : dome(x, y, z)) : null;
        return dome(x, y, z);
    }

    @Nullable
    private static BlockState dome(int x, int y, int z) {
        double d = Math.sqrt(x * x + z * z + (y - 6) * (y - 6));
        if (x == 0 && z == 0 && y >= 15) return b(y == 15 ? Blocks.HONEYCOMB_BLOCK : Blocks.END_ROD);
        if (d > 9.4) return y == 7 ? b(Blocks.WHITE_CONCRETE) : null;
        if (d > 8.3) return b(x == 0 || z == 0 ? Blocks.HONEYCOMB_BLOCK : (x * x + z * z) < 9 ? Blocks.LIME_STAINED_GLASS : Blocks.WARPED_PLANKS);
        if (x == 0 && z == 0) return y >= 12 ? b(Blocks.CHAIN) : y == 11 ? b(Blocks.GLOWSTONE) : AIR;
        return AIR;
    }

    @Nullable
    private static BlockState tycoonHall(int x, int y, int z, RandomSource r) {
        int ax = Math.abs(x);
        int az = Math.abs(z);
        BlockState podium = podium(x, y, z, Blocks.LIME_GLAZED_TERRACOTTA, Blocks.HONEYCOMB_BLOCK, Blocks.POLISHED_DIORITE_SLAB);
        if (podium != null) return podium;
        if (ax == 6 && az == 6) return y == 5 ? lantern(Blocks.LANTERN, true) : y == 6 ? b(Blocks.CHAIN) : y == 0 ? b(Blocks.WHITE_CONCRETE) : y == 1 ? b(Blocks.FLOWERING_AZALEA) : null;
        if (y == 0) {
            if (ax == 7 && az <= 3) return b(Blocks.DARK_OAK_PLANKS);
            if (ax == 9 && az <= 4 && az % 2 == 0) return r.nextInt(3) == 0 ? b(Blocks.HONEYCOMB_BLOCK) : b(Blocks.YELLOW_TERRACOTTA);
            if (ax == 8 && z == 9) return barrel();
            if (ax <= 1 && az > 2) return b(Blocks.GREEN_CARPET);
        }
        if (y == 1 && ax == 7 && az <= 3) return az % 2 == 1 ? b(Blocks.IRON_BARS) : r.nextInt(3) == 0 ? candles(Blocks.GREEN_CANDLE, r) : AIR;
        return null;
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

    private BlockState bank(int x, int y, int z, RandomSource r) {
        int ax = Math.abs(x);
        int az = Math.abs(z);
        int c = cheb(x, z);
        if (z < -10) {
            if (ax > 7) return null;
            if (y < 0) return z >= -13 ? b(y == -1 ? Blocks.SMOOTH_STONE : Blocks.STONE_BRICKS) : z == -14 && ax <= 3 && y == -1 ? stairs(Blocks.STONE_BRICK_STAIRS, Direction.SOUTH) : null;
            if (z < -13) return y <= 5 && ax <= 3 ? AIR : null;
            if (y <= 5) return z == -13 && (ax == 7 || ax == 4) ? b(Blocks.BONE_BLOCK) : AIR;
            if (y == 6) return b(Blocks.WHITE_CONCRETE);
            int gable = 7 - (y - 7) * 2;
            if (y > 10 || ax > gable) return null;
            if (z == -13 && x == 0 && y == 8) return b(Blocks.HONEYCOMB_BLOCK);
            return b(ax >= gable - 1 ? Blocks.WHITE_CONCRETE : Blocks.WHITE_CONCRETE);
        }
        if (c > 10) return null;
        if (y < -1) return b(Blocks.STONE_BRICKS);
        if (y == -1) {
            if (c == 10) return b(Blocks.STONE_BRICKS);
            if (c == 4 || c == 9) return b(Blocks.DARK_OAK_PLANKS);
            return b((x + z & 1) == 0 ? Blocks.POLISHED_ANDESITE : Blocks.SMOOTH_STONE);
        }
        if (y <= 7) {
            if (c == 10) {
                if (z == -10 && ax <= 1 && y <= 3) return AIR;
                if (z == -10 && ax <= 2 && y <= 4) return b(Blocks.WHITE_CONCRETE);
                int along = ax == 10 ? az : ax;
                if (along == 10) return b(Blocks.CALCITE);
                if (y == 0) return b(Blocks.STONE_BRICKS);
                if (y == 7) return b(Blocks.WHITE_CONCRETE);
                if (y >= 2 && y <= 5 && along % 4 <= 1 && z != -10) return b(along % 4 == 0 ? Blocks.GLASS : Blocks.BRICKS);
                return b(Blocks.BRICKS);
            }
            if (y == 7) return b(Blocks.DARK_OAK_PLANKS);
            if (y == 6) return ax % 4 == 2 ? b(Blocks.DARK_OAK_LOG).setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z) : ax == 6 && az == 6 ? b(Blocks.CHAIN) : AIR;
            BlockState interior = tycoonHall(x, y, z, r);
            return interior != null ? interior : AIR;
        }
        if (c <= 3 && y <= 17) {
            if (y == 17) return b(Blocks.POLISHED_DIORITE);
            if (c == 3) {
                if (ax == 3 && az == 3) return b(Blocks.BONE_BLOCK);
                boolean face = Math.min(ax, az) <= 1 && y >= 13 && y <= 15;
                if (face) return b(Math.min(ax, az) == 0 && y == 14 ? Blocks.HONEYCOMB_BLOCK : Blocks.WHITE_CONCRETE);
                return b(Blocks.BRICKS);
            }
            return y == 8 || y == 16 ? b(Blocks.DARK_OAK_PLANKS) : AIR;
        }
        if (y >= 18) {
            int w = 3 - (y - 18);
            if (c <= w) return b(Blocks.WARPED_PLANKS);
            return x == 0 && z == 0 && y == 22 ? b(Blocks.END_ROD) : null;
        }
        int w = 10 - (y - 8) * 2;
        if (c > w) return null;
        if (c == w) return ringStairs(Blocks.WARPED_STAIRS, x, z);
        return b(Blocks.WARPED_PLANKS);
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
