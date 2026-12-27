package com.pyding.trove.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

final class TycoonBuilds {
    private static final Block[] STONES = {Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.ANDESITE, Blocks.COBBLESTONE, Blocks.MOSSY_STONE_BRICKS};
    private static final Block[] GREENS = {Blocks.AZALEA_LEAVES, Blocks.AZALEA_LEAVES, Blocks.FLOWERING_AZALEA_LEAVES};
    private static final Block[] FLOWERS = {Blocks.ALLIUM, Blocks.PINK_TULIP, Blocks.RED_TULIP, Blocks.POPPY, Blocks.AZURE_BLUET, Blocks.FERN, Blocks.AZALEA, Blocks.FLOWERING_AZALEA, Blocks.CORNFLOWER, Blocks.OXEYE_DAISY};

    static void greenhouse(Canvas c) {
        c.layer(-3, 13, (x, y, z) -> Canvas.octagon(x, z, 12), (x, y, z) -> c.pick(STONES));
        c.layer(-2, 13, (x, y, z) -> Canvas.octagon(x, z, 12), (x, y, z) -> c.pick(STONES));
        c.layer(-1, 13, (x, y, z) -> Canvas.octagon(x, z, 12), (x, y, z) -> {
            if (!Canvas.octagon(x, z, 10)) return c.pick(STONES);
            boolean bed = !Canvas.octagon(x, z, 8) && !(z < 0 && Math.abs(x) <= 2);
            if (bed) return Blocks.GRASS_BLOCK.defaultBlockState();
            if (Canvas.octagon(x, z, 8) && !Canvas.octagon(x, z, 7)) return Blocks.SPRUCE_PLANKS.defaultBlockState();
            return ((x + z & 1) == 0 ? Blocks.POLISHED_ANDESITE : Blocks.SMOOTH_STONE).defaultBlockState();
        });
        for (int y = 0; y <= 7; y++) c.layer(y, 11, (x, h, z) -> Canvas.octagon(x, z, 11), (x, h, z) -> Canvas.AIR);
        c.rim(0, 12, (x, y, z) -> Canvas.octagon(x, z, 12), (x, y, z) -> c.pick(STONES));
        c.rim(1, 12, (x, y, z) -> Canvas.octagon(x, z, 12), (x, y, z) -> (c.random.nextInt(4) == 0 ? Blocks.COBBLESTONE_SLAB : Blocks.STONE_BRICK_SLAB).defaultBlockState());
        for (int y = 0; y <= 7; y++) {
            c.rim(y, 11, (x, h, z) -> Canvas.octagon(x, z, 11), (x, h, z) -> {
                if (h <= 1) return c.pick(STONES);
                if (h >= 6) return Blocks.SPRUCE_PLANKS.defaultBlockState();
                if (isPost(x, z)) return Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
                return (h == 2 ? Blocks.OAK_PLANKS : Blocks.LIGHT_BLUE_STAINED_GLASS).defaultBlockState();
            });
        }
        c.rim(7, 12, (x, y, z) -> Canvas.octagon(x, z, 12), (x, y, z) -> Blocks.OAK_PLANKS.defaultBlockState());
        c.rim(6, 12, (x, y, z) -> Canvas.octagon(x, z, 12), (x, y, z) -> isPost(x, z) ? Blocks.STRIPPED_OAK_LOG.defaultBlockState() : Canvas.stairs(Blocks.SPRUCE_STAIRS, Canvas.inward(x, z), true));
        c.rim(7, 13, (x, y, z) -> Canvas.octagon(x, z, 13), (x, y, z) -> Canvas.stairs(Blocks.SPRUCE_STAIRS, Canvas.inward(x, z), true));
        c.rim(8, 12, (x, y, z) -> Canvas.octagon(x, z, 12), (x, y, z) -> Blocks.SPRUCE_SLAB.defaultBlockState());

        c.shell(12, 8, 19, (x, y, z) -> y <= 18 && y >= 7 && Canvas.octagon(x, z, glass(y)), (x, y, z) -> {
            if (isPost(x, z) || y == 18) return Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
            return (y % 3 == 2 ? Blocks.OAK_PLANKS : Blocks.LIGHT_BLUE_STAINED_GLASS).defaultBlockState();
        });
        c.layer(8, 11, (x, y, z) -> Canvas.octagon(x, z, 10), (x, y, z) -> Canvas.AIR);
        for (int y = 8; y <= 17; y++) {
            int r = (int) Math.round(glass(y));
            for (Direction dir : Direction.Plane.HORIZONTAL) {
                c.set(dir.getStepX() * (r + 1), y, dir.getStepZ() * (r + 1), Blocks.STRIPPED_SPRUCE_LOG);
            }
            if (y % 3 == 2) c.rim(y, 12, (x, h, z) -> Canvas.octagon(x, z, r + 1), (x, h, z) -> c.isFree(x, h, z) ? Blocks.OAK_SLAB.defaultBlockState() : null);
        }
        c.layer(19, 3, (x, y, z) -> Canvas.octagon(x, z, 2), (x, y, z) -> Blocks.SPRUCE_PLANKS.defaultBlockState());
        c.set(0, 20, 0, Blocks.STRIPPED_SPRUCE_LOG);
        c.set(0, 21, 0, Blocks.LIGHTNING_ROD);
        for (Direction dir : Direction.Plane.HORIZONTAL) c.set(dir.getStepX(), 20, dir.getStepZ(), Canvas.stairs(Blocks.SPRUCE_STAIRS, dir.getOpposite(), false));

        door(c, -11, Blocks.OAK_PLANKS, Blocks.STRIPPED_OAK_LOG);
        for (int x = -3; x <= 3; x++) for (int z = -14; z <= -12; z++) c.set(x, -1, z, c.pick(STONES));
        c.pair(3, 0, -13, Blocks.STONE_BRICK_WALL);
        c.pair(3, 1, -13, Blocks.LANTERN);

        c.creep(8, 19, 0.44, 13, (x, y, z) -> !(z < -9 && Math.abs(x) <= 2 && y < 7), GREENS);
        for (int x = -12; x <= 12; x++) for (int z = -12; z <= 12; z++) {
            boolean outside = Canvas.octagon(x, z, 12) && !Canvas.octagon(x, z, 11);
            if (outside && !isPost(x, z) && !(z < 0 && Math.abs(x) <= 3) && c.random.nextInt(5) < 2) {
                c.set(x, 6, z, Blocks.SPRUCE_PLANKS);
                c.berries(x, 5, z, 2 + c.random.nextInt(3));
            }
            boolean bed = c.get(x, -1, z) != null && c.get(x, -1, z).is(Blocks.GRASS_BLOCK);
            if (bed && c.isFree(x, 0, z) && c.random.nextInt(10) < 7) c.set(x, 0, z, c.pick(FLOWERS));
        }
        office(c);
        c.hang(0, 18, 0, 8, Blocks.LANTERN);
        c.quad(5, 8, 5, Blocks.CHAIN.defaultBlockState());
        for (int y = 9; y <= 14; y++) if (c.isFree(5, y, 5)) c.quad(5, y, 5, Blocks.CHAIN.defaultBlockState());
        c.quad(5, 7, 5, Blocks.LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
        barrels(c, 6, 7);
    }

    private static double glass(int y) {
        return Canvas.table(y, 7, 11, 9, 10.6, 11, 10, 13, 8.7, 15, 6.8, 17, 4.2, 18, 2.4);
    }

    private static boolean isPost(int x, int z) {
        int max = Math.max(Math.abs(x), Math.abs(z));
        int min = Math.min(Math.abs(x), Math.abs(z));
        return min == 0 || max == min || Math.abs(min - max * 0.42) < 0.5;
    }

    private static void door(Canvas c, int z, Block frame, Block post) {
        for (int d = z - 1; d <= z; d++) {
            c.box(-2, 0, d, 2, 4, d, frame);
            c.pair(2, 0, d, post);
            c.pair(2, 1, d, post);
            c.pair(2, 2, d, post);
            c.box(-1, 0, d, 1, 3, d, Blocks.AIR);
        }
        c.pair(1, 3, z - 1, Canvas.stairs(Blocks.OAK_STAIRS, Direction.EAST, true));
    }

    private static void office(Canvas c) {
        podium(c, Blocks.LIME_GLAZED_TERRACOTTA, Blocks.HONEYCOMB_BLOCK, Blocks.POLISHED_DIORITE_SLAB);
        for (int z = -2; z <= 2; z++) {
            c.pair(7, 0, z, Blocks.DARK_OAK_PLANKS);
            if (z % 2 != 0) c.pair(7, 1, z, Blocks.DARK_OAK_FENCE);
            else c.pair(7, 1, z, c.candles(Blocks.GREEN_CANDLE));
        }
        c.pair(8, 0, 0, Canvas.stairs(Blocks.DARK_OAK_STAIRS, Direction.EAST, false));
    }

    static void podium(Canvas c, Block block, Block accent, Block slab) {
        c.box(-2, 0, -2, 2, 0, 2, slab);
        c.box(-1, 0, -1, 1, 0, 1, (x, y, z) -> (x == 0 || z == 0 ? block : accent).defaultBlockState());
    }

    private static void barrels(Canvas c, int x, int z) {
        BlockState barrel = Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP);
        c.set(x, 0, z, barrel);
        c.set(-x, 0, z, barrel);
    }

    static void pavilion(Canvas c) {
        for (int y = -3; y <= -2; y++) c.layer(y, 13, (x, h, z) -> Canvas.octagon(x, z, 12), (x, h, z) -> c.pick(STONES));
        c.layer(-1, 14, (x, y, z) -> Canvas.octagon(x, z, 13), (x, y, z) -> {
            if (!Canvas.octagon(x, z, 11)) return Blocks.OAK_PLANKS.defaultBlockState();
            boolean path = z < 0 && Math.abs(x) <= 2;
            if (!Canvas.octagon(x, z, 8) && !path) return Blocks.MOSS_BLOCK.defaultBlockState();
            if (!Canvas.octagon(x, z, 7) || Math.abs(x) == Math.abs(z)) return Blocks.STRIPPED_OAK_LOG.defaultBlockState();
            return ((x + z & 1) == 0 ? Blocks.SMOOTH_SANDSTONE : Blocks.BIRCH_PLANKS).defaultBlockState();
        });
        for (int y = 0; y <= 7; y++) c.layer(y, 12, (x, h, z) -> Canvas.octagon(x, z, 12), (x, h, z) -> Canvas.AIR);
        c.rim(0, 11, (x, y, z) -> Canvas.octagon(x, z, 11), (x, y, z) -> z < 0 && Math.abs(x) <= 2 ? null : c.pick(GREENS));
        c.rim(1, 11, (x, y, z) -> Canvas.octagon(x, z, 11), (x, y, z) -> z < 0 && Math.abs(x) <= 2 ? null : Blocks.OAK_FENCE.defaultBlockState());
        c.rim(7, 11, (x, y, z) -> Canvas.octagon(x, z, 11), (x, y, z) -> isPost(x, z) && Math.min(Math.abs(x), Math.abs(z)) == 0 ? null : Blocks.OAK_PLANKS.defaultBlockState());
        c.rim(6, 11, (x, y, z) -> Canvas.octagon(x, z, 11), (x, y, z) -> Math.min(Math.abs(x), Math.abs(z)) == 3 ? Blocks.OAK_PLANKS.defaultBlockState() : null);

        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) c.oct(11 + dx, 0, 5 + dz, Blocks.OAK_PLANKS);
        for (int y = 1; y <= 7; y++) {
            for (int dx = 0; dx <= 1; dx++) for (int dz = 0; dz <= 1; dz++) {
                c.oct(11 + dx, y, 5 + dz, y == 1 || y == 7 ? Blocks.STRIPPED_OAK_LOG : y == 6 ? Blocks.SHROOMLIGHT : Blocks.SMOOTH_SANDSTONE);
            }
        }
        c.oct(13, 6, 5, Canvas.shutter(Blocks.BIRCH_TRAPDOOR, Direction.EAST));
        c.oct(13, 6, 6, Canvas.shutter(Blocks.BIRCH_TRAPDOOR, Direction.EAST));
        c.oct(10, 6, 5, Canvas.shutter(Blocks.BIRCH_TRAPDOOR, Direction.WEST));
        c.oct(10, 6, 6, Canvas.shutter(Blocks.BIRCH_TRAPDOOR, Direction.WEST));

        c.layer(8, 14, (x, y, z) -> Canvas.octagon(x, z, 13), (x, y, z) -> {
            if (!Canvas.octagon(x, z, 12)) return Canvas.stairs(Blocks.OAK_STAIRS, Canvas.inward(x, z), true);
            return (Canvas.octagon(x, z, 10) ? (x == 0 || z == 0 || Math.abs(x) == Math.abs(z) ? Blocks.STRIPPED_OAK_LOG : Blocks.SPRUCE_PLANKS) : Blocks.OAK_PLANKS).defaultBlockState();
        });
        c.layer(9, 15, (x, y, z) -> Canvas.octagon(x, z, 14), (x, y, z) -> (Canvas.octagon(x, z, 13) ? Blocks.OAK_PLANKS : Blocks.STRIPPED_OAK_LOG).defaultBlockState());
        c.rim(10, 14, (x, y, z) -> Canvas.octagon(x, z, 13), (x, y, z) -> isPost(x, z) ? Blocks.STRIPPED_OAK_LOG.defaultBlockState()
                : c.pick(Blocks.CHERRY_LEAVES, Blocks.CHERRY_LEAVES, Blocks.FLOWERING_AZALEA_LEAVES, Blocks.AZALEA_LEAVES));
        c.rim(11, 14, (x, y, z) -> Canvas.octagon(x, z, 13), (x, y, z) -> Blocks.OAK_SLAB.defaultBlockState());

        roof(c, 10, 23, y -> Canvas.table(y, 10, 11.4, 13, 10.8, 16, 9.6, 18, 8.4, 20, 7.2, 22, 6.4, 23, 6.2));
        for (int turn = 0; turn < 4; turn++) dormer(c, turn);
        for (int y = 10; y <= 19; y++) {
            BlockState part = (y <= 14 ? Blocks.STRIPPED_OAK_LOG : y == 15 ? Blocks.OAK_PLANKS : y == 19 ? Blocks.LANTERN : Blocks.OAK_FENCE).defaultBlockState();
            c.oct(12, y, 6, part);
        }
        c.oct(13, 15, 6, Canvas.stairs(Blocks.OAK_STAIRS, Direction.WEST, true));
        c.oct(11, 15, 6, Canvas.stairs(Blocks.OAK_STAIRS, Direction.EAST, true));
        c.oct(12, 15, 7, Canvas.stairs(Blocks.OAK_STAIRS, Direction.NORTH, true));
        c.oct(12, 15, 5, Canvas.stairs(Blocks.OAK_STAIRS, Direction.SOUTH, true));
        c.oct(11, 12, 6, Blocks.OAK_PLANKS);

        c.layer(24, 9, (x, y, z) -> Canvas.octagon(x, z, 8), (x, y, z) -> Canvas.octagon(x, z, 7) ? Blocks.OAK_PLANKS.defaultBlockState() : Canvas.stairs(Blocks.OAK_STAIRS, Canvas.inward(x, z), true));
        c.rim(25, 8, (x, y, z) -> Canvas.octagon(x, z, 7), (x, y, z) -> Blocks.OAK_FENCE.defaultBlockState());
        for (int y = 25; y <= 29; y++) {
            c.oct(6, y, 3, y == 25 || y == 29 ? Blocks.STRIPPED_OAK_LOG : Blocks.SMOOTH_SANDSTONE);
            if (y == 29) c.rim(y, 7, (x, h, z) -> Canvas.octagon(x, z, 6), (x, h, z) -> Blocks.OAK_PLANKS.defaultBlockState());
        }
        c.layer(30, 9, (x, y, z) -> Canvas.octagon(x, z, 8), (x, y, z) -> Canvas.octagon(x, z, 7) ? Blocks.SPRUCE_PLANKS.defaultBlockState() : Canvas.stairs(Blocks.SPRUCE_STAIRS, Canvas.inward(x, z), true));
        c.hang(0, 29, 0, 1, Blocks.LANTERN);
        roof(c, 31, 39, y -> Canvas.table(y, 31, 6.8, 33, 6.3, 35, 5.3, 37, 3.8, 39, 2));
        for (int y = 31; y <= 34; y++) {
            int r = (int) Math.round(Canvas.table(y, 31, 6.8, 33, 6.3, 35, 5.3)) + 1;
            c.quad(r, y, 0, Blocks.OAK_PLANKS.defaultBlockState());
            c.quad(r, y, 1, (y == 34 ? Blocks.OAK_SLAB : Blocks.STRIPPED_OAK_LOG).defaultBlockState());
            c.quad(r, y, -1, (y == 34 ? Blocks.OAK_SLAB : Blocks.STRIPPED_OAK_LOG).defaultBlockState());
        }
        c.layer(40, 3, (x, y, z) -> Canvas.octagon(x, z, 2), (x, y, z) -> Blocks.OAK_PLANKS.defaultBlockState());
        for (int y = 41; y <= 47; y++) c.set(0, y, 0, y <= 44 ? Blocks.STRIPPED_OAK_LOG : y == 47 ? Blocks.LANTERN : Blocks.OAK_FENCE);
        for (int y : new int[]{41, 43}) {
            int reach = y == 41 ? 3 : 2;
            for (int i = 1; i < reach; i++) c.quad(i, y, 0, Blocks.OAK_PLANKS.defaultBlockState());
            c.quad(reach, y, 0, Canvas.stairs(Blocks.OAK_STAIRS, Direction.WEST, true));
            c.quad(reach, y + 1, 0, Blocks.OAK_SLAB.defaultBlockState());
        }

        for (int x = -11; x <= 11; x++) for (int z = -11; z <= 11; z++) {
            BlockState soil = c.get(x, -1, z);
            if (soil != null && soil.is(Blocks.MOSS_BLOCK) && c.isFree(x, 0, z) && c.random.nextInt(10) < 7) c.set(x, 0, z, c.pick(FLOWERS));
            if (Canvas.octagon(x, z, 12) && !Canvas.octagon(x, z, 11) && c.random.nextInt(4) == 0 && Math.min(Math.abs(x), Math.abs(z)) > 0) c.berries(x, 7, z, 1 + c.random.nextInt(3));
        }
        office(c);
        c.quad(5, 7, 5, Blocks.LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
        barrels(c, 6, 6);
    }

    private static void roof(Canvas c, int from, int to, java.util.function.IntToDoubleFunction radius) {
        c.shell(13, from, to, (x, y, z) -> y >= from && y <= to && Canvas.octagon(x, z, radius.applyAsDouble(y)),
                (x, y, z) -> c.pick(Blocks.DARK_PRISMARINE, Blocks.DARK_PRISMARINE, Blocks.DARK_PRISMARINE, Blocks.WARPED_PLANKS));
        for (int y = from; y <= to; y++) {
            double r = radius.applyAsDouble(y);
            c.rim(y, 13, (x, h, z) -> Canvas.octagon(x, z, r), (x, h, z) -> Math.abs(x) == Math.abs(z) ? Blocks.OAK_PLANKS.defaultBlockState() : null);
        }
    }

    private static void dormer(Canvas c, int turn) {
        for (int d = 6; d <= 13; d++) {
            for (int y = 10; y <= 19; y++) {
                int half = y <= 14 ? 3 : 3 - (y - 14);
                for (int x = -half; x <= half; x++) {
                    if (half < 0) continue;
                    BlockState state;
                    if (d < 13) state = d == 12 && Math.abs(x) <= 1 && y >= 11 && y <= 14 ? Blocks.SHROOMLIGHT.defaultBlockState() : Blocks.OAK_PLANKS.defaultBlockState();
                    else if (Math.abs(x) <= 1 && y >= 11 && y <= 14 && !(y == 14 && x != 0)) state = Blocks.CYAN_STAINED_GLASS.defaultBlockState();
                    else state = (Math.abs(x) == 3 ? Blocks.STRIPPED_OAK_LOG : Blocks.SMOOTH_SANDSTONE).defaultBlockState();
                    if (d < 12 && y <= 14 && Math.abs(x) < 3) continue;
                    turned(c, turn, x, y, -d, state);
                }
            }
        }
        for (int d = 6; d <= 14; d++) for (int k = 0; k <= 4; k++) {
            int y = 14 + k;
            int x = 4 - k;
            if (x == 0) turned(c, turn, 0, y, -d, Blocks.OAK_PLANKS.defaultBlockState());
            else {
                turned(c, turn, x, y, -d, Canvas.stairs(d == 14 ? Blocks.OAK_STAIRS : Blocks.DARK_PRISMARINE_STAIRS, Direction.WEST, false));
                turned(c, turn, -x, y, -d, Canvas.stairs(d == 14 ? Blocks.OAK_STAIRS : Blocks.DARK_PRISMARINE_STAIRS, Direction.EAST, false));
            }
        }
        turned(c, turn, 0, 19, -14, Blocks.STRIPPED_OAK_LOG.defaultBlockState());
        turned(c, turn, 0, 20, -14, Blocks.OAK_FENCE.defaultBlockState());
        turned(c, turn, 0, 21, -14, Blocks.OAK_FENCE.defaultBlockState());
        turned(c, turn, 0, 22, -14, Blocks.LANTERN.defaultBlockState());
        turned(c, turn, 1, 19, -14, Canvas.shutter(Blocks.OAK_TRAPDOOR, Direction.EAST));
        turned(c, turn, -1, 19, -14, Canvas.shutter(Blocks.OAK_TRAPDOOR, Direction.WEST));
    }

    private static void turned(Canvas c, int turn, int x, int y, int z, BlockState state) {
        net.minecraft.world.level.block.Rotation rotation = net.minecraft.world.level.block.Rotation.values()[turn];
        net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(x, y, z).rotate(rotation);
        c.set(pos.getX(), y, pos.getZ(), state.rotate(rotation));
    }

    private TycoonBuilds() {}
}
