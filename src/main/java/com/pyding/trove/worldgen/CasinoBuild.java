package com.pyding.trove.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

final class CasinoBuild {
    private static final int WIDE = 13;
    private static final int DEEP = 10;
    private static final String[][] LETTERS = {
            {"XXX", "X..", "X..", "X..", "XXX"},
            {"XXX", "X.X", "XXX", "X.X", "X.X"},
            {"XXX", "X..", "XXX", "..X", "XXX"},
            {"X", "X", "X", "X", "X"},
            {"X..X", "XX.X", "X.XX", "X..X", "X..X"},
            {"XXX", "X.X", "X.X", "X.X", "XXX"}};
    private static final int[] ARC = {0, 1, 2, 2, 1, 0};

    static void build(Canvas c) {
        carve(c);
        for (int y = -6; y <= -2; y++) {
            int shrink = -2 - y;
            c.box(-WIDE - 1 + shrink, y, -DEEP - 1 + shrink, WIDE + 1 - shrink, y, DEEP + 1 - shrink, (x, h, z) -> c.pick(Blocks.BLACKSTONE, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS));
        }
        c.box(-WIDE - 1, -1, -DEEP - 1, WIDE + 1, -1, DEEP + 1, CasinoBuild::carpet);
        c.box(-WIDE + 1, 0, -DEEP + 1, WIDE - 1, 9, DEEP - 1, Blocks.AIR);
        for (int y = 0; y <= 12; y++) {
            for (int x = -WIDE; x <= WIDE; x++) {
                wall(c, x, y, -DEEP, x, Direction.NORTH);
                wall(c, x, y, DEEP, x, Direction.SOUTH);
            }
            for (int z = -DEEP + 1; z < DEEP; z++) {
                wall(c, WIDE, y, z, z, Direction.EAST);
                wall(c, -WIDE, y, z, z, Direction.WEST);
            }
        }
        c.box(-WIDE + 1, 10, -DEEP + 1, WIDE - 1, 10, DEEP - 1, (x, y, z) -> (x % 4 == 0 || z % 4 == 0 ? Blocks.POLISHED_BLACKSTONE : Blocks.RED_NETHER_BRICKS).defaultBlockState());
        c.box(-WIDE + 1, 11, -DEEP + 1, WIDE - 1, 12, DEEP - 1, Blocks.AIR);
        for (int k = 0; k <= 4; k++) {
            int w = WIDE - k;
            int d = DEEP - k;
            int y = 13 + k;
            for (int x = -w; x <= w; x++) for (int z = -d; z <= d; z++) {
                boolean edge = Math.abs(x) == w || Math.abs(z) == d;
                c.set(x, y, z, edge ? (k == 0 ? Blocks.NETHER_BRICKS : Blocks.RED_TERRACOTTA).defaultBlockState() : k == 4 ? Blocks.RED_TERRACOTTA.defaultBlockState() : Canvas.AIR);
            }
        }
        dome(c);
        bay(c);
        sign(c);
        tower(c, 14);
        tower(c, -14);
        hall(c);
    }

    private static void carve(Canvas c) {
        for (int x = -18; x <= 18; x++) for (int z = -18; z <= 13; z++) {
            double wave = Math.sin(x * 0.7) + Math.cos(z * 0.6 + x * 0.2);
            boolean front = z < -DEEP;
            double edge = Math.max(Math.abs(x) - 16.5, front ? -z - 16.5 : z - 11.5) + wave * 0.6;
            if (edge > 0.6) continue;
            int top = (int) (24 + wave * 1.5 - Math.max(0, -z - 13) * 1.5);
            for (int y = 0; y <= top; y++) c.set(x, y, z, Canvas.AIR);
        }
    }

    private static BlockState carpet(int x, int y, int z) {
        if (Math.abs(x) >= WIDE || Math.abs(z) >= DEEP) return Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        double d = Math.sqrt(x * x + z * z);
        if (d > 3 && d <= 4 || d > 7.4 && d <= 8.3) return Blocks.POLISHED_BLACKSTONE.defaultBlockState();
        if (d > 4 && d <= 7.4) {
            int pocket = Math.floorMod((int) Math.floor(Math.atan2(z, x) / (Math.PI / 8)), 16);
            return (pocket == 0 ? Blocks.LIME_CONCRETE : (pocket & 1) == 0 ? Blocks.BLACK_CONCRETE : Blocks.RED_CONCRETE).defaultBlockState();
        }
        return ((x + z & 1) == 0 ? Blocks.RED_CONCRETE : Blocks.BLACK_CONCRETE).defaultBlockState();
    }

    private static void wall(Canvas c, int x, int y, int z, int along, Direction out) {
        int step = Math.floorMod(along, 4);
        int ox = x + out.getStepX();
        int oz = z + out.getStepZ();
        boolean pilaster = step == 2;
        Block block;
        if (y <= 3) {
            block = y == 3 || step == 1 || step == 3 ? Blocks.POLISHED_BLACKSTONE_BRICKS : c.random.nextInt(3) == 0 ? Blocks.BLACKSTONE : Blocks.DEEPSLATE_TILES;
            if (pilaster) c.set(ox, y, oz, y == 0 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS);
            else if (y == 3 && step != 0) c.set(ox, y, oz, Canvas.stairs(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, step == 1 == (out == Direction.NORTH || out == Direction.SOUTH) ? alongDirection(out) : alongDirection(out).getOpposite(), true));
        } else if (y == 4) {
            block = Blocks.WARPED_PLANKS;
            c.set(ox, y, oz, pilaster ? Blocks.SHROOMLIGHT.defaultBlockState() : Canvas.stairs(Blocks.WARPED_STAIRS, out.getOpposite(), true));
        } else if (y <= 8) {
            block = pilaster ? Blocks.STRIPPED_CRIMSON_HYPHAE : step == 0 && y >= 5 && y <= 7 ? Blocks.ORANGE_STAINED_GLASS : Blocks.SMOOTH_SANDSTONE;
            if (pilaster) c.set(ox, y, oz, y == 8 ? Blocks.CUT_SANDSTONE : Blocks.BROWN_TERRACOTTA);
            else if (y == 8 || y == 5 && step == 0) c.set(ox, y, oz, Canvas.stairs(Blocks.GRANITE_STAIRS, out.getOpposite(), true));
        } else if (y == 9) {
            block = Blocks.POLISHED_GRANITE;
            c.set(ox, y, oz, Blocks.POLISHED_GRANITE);
        } else if (y <= 11) {
            block = step == 0 ? Blocks.SHROOMLIGHT : Blocks.BROWN_TERRACOTTA;
            if ((along & 1) == 0) c.set(ox, y, oz, y == 11 ? Blocks.CUT_SANDSTONE : Blocks.BONE_BLOCK);
            else if (y == 10) c.set(ox, y, oz, Blocks.SANDSTONE_WALL);
        } else {
            block = Blocks.NETHER_BRICKS;
            c.set(ox, y, oz, Canvas.stairs(Blocks.NETHER_BRICK_STAIRS, out.getOpposite(), true));
        }
        c.set(x, y, z, block);
    }

    private static Direction alongDirection(Direction out) {
        return out.getAxis() == Direction.Axis.Z ? Direction.WEST : Direction.NORTH;
    }

    private static void dome(Canvas c) {
        int z0 = 2;
        c.shell(9, 17, 23, (x, y, z) -> y >= 17 && y <= 23 && Canvas.circle(x, z - z0, Canvas.table(y, 17, 5.4, 19, 5, 21, 3.7, 22, 2.6, 23, 1.2)), (x, y, z) -> {
            boolean rib = x == 0 || z == z0 || Math.abs(x) == Math.abs(z - z0);
            return (y == 17 || rib ? Blocks.WARPED_PLANKS : y % 2 == 0 ? Blocks.YELLOW_STAINED_GLASS : Blocks.ORANGE_STAINED_GLASS).defaultBlockState();
        });
        c.box(-1, 17, z0 - 1, 1, 18, z0 + 1, Blocks.SHROOMLIGHT);
        c.set(0, 24, z0, Blocks.NETHER_BRICK_FENCE);
        c.set(0, 25, z0, Blocks.LANTERN);
    }

    private static void bay(Canvas c) {
        for (int z = -12; z <= -10; z++) for (int x = -5; x <= 5; x++) for (int y = 0; y <= 13; y++) {
            int ax = Math.abs(x);
            int arch = ax <= 1 ? 13 : ax <= 3 ? 12 : ax == 4 ? 11 : 10;
            if (y > arch) continue;
            boolean frame = ax == 5 || y == arch || ax == 4 && y >= 10 || y == 4;
            BlockState state;
            if (y <= 3) state = ax <= 1 ? Canvas.AIR : ax == 3 && y >= 1 && z == -12 ? Blocks.YELLOW_STAINED_GLASS.defaultBlockState() : ax == 3 && y >= 1 && z == -11 ? Blocks.SHROOMLIGHT.defaultBlockState() : Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
            else if (frame) state = Blocks.WARPED_PLANKS.defaultBlockState();
            else if (z == -12) state = (y == 8 ? Blocks.WARPED_PLANKS : ax == 0 || ax == 3 ? Blocks.YELLOW_STAINED_GLASS : ax == 2 ? Blocks.WHITE_STAINED_GLASS : Blocks.YELLOW_STAINED_GLASS).defaultBlockState();
            else if (z == -11) state = (x + y & 1) == 0 ? Blocks.SHROOMLIGHT.defaultBlockState() : Blocks.WHITE_CONCRETE.defaultBlockState();
            else state = Blocks.RED_NETHER_BRICKS.defaultBlockState();
            c.set(x, y, z, state);
        }
        for (int y = 5; y <= 9; y++) c.pair(5, y, -13, y == 7 ? Blocks.YELLOW_CONCRETE : Blocks.RED_CONCRETE);
        for (int x = -4; x <= 4; x++) c.set(x, 4, -13, Canvas.stairs(Blocks.WARPED_STAIRS, Direction.SOUTH, true));
        c.pair(3, 3, -13, Blocks.LANTERN.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
        for (int z = -17; z <= -11; z++) for (int x = -3; x <= 3; x++) {
            c.set(x, -1, z, Math.abs(x) <= 1 ? Blocks.RED_CONCRETE : Math.abs(x) == 2 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS);
            c.set(x, -2, z, Blocks.BLACKSTONE);
        }
        for (int z : new int[]{-17, -14}) {
            c.pair(3, 0, z, Blocks.POLISHED_BLACKSTONE_BRICK_WALL);
            c.pair(3, 1, z, Blocks.LANTERN);
        }
    }

    private static void sign(Canvas c) {
        int x = 10;
        for (int i = 0; i < LETTERS.length; i++) {
            String[] letter = LETTERS[i];
            for (int row = 0; row < letter.length; row++) for (int col = 0; col < letter[row].length(); col++) {
                int y = 15 + ARC[i] + letter.length - 1 - row;
                boolean lit = letter[row].charAt(col) == 'X';
                if (lit) c.set(x - col, y, -11, Blocks.YELLOW_CONCRETE);
                if (row == letter.length - 1 && lit) for (int h = 13; h < y; h++) c.set(x - col, h, -11, h == 13 ? Blocks.NETHER_BRICKS : Blocks.NETHER_BRICK_FENCE);
            }
            x -= letter[0].length() + 1;
        }
        c.box(-11, 13, -11, 11, 13, -11, (px, y, z) -> c.isFree(px, y, z) ? Blocks.NETHER_BRICKS.defaultBlockState() : null);
    }

    private static void tower(Canvas c, int cx) {
        int cz = -10;
        int side = cx > 0 ? 1 : -1;
        for (int y = -1; y <= 12; y++) for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            boolean corner = Math.abs(x) == 2 && Math.abs(z) == 2;
            boolean middle = x == 0 || z == 0;
            Block block = y <= 3 ? Blocks.POLISHED_BLACKSTONE_BRICKS : y == 4 ? Blocks.WARPED_PLANKS : y == 9 ? Blocks.POLISHED_GRANITE : y == 12 ? Blocks.NETHER_BRICKS
                    : corner ? Blocks.STRIPPED_CRIMSON_HYPHAE : middle && (y == 6 || y == 7 || y == 10 || y == 11) ? Blocks.ORANGE_STAINED_GLASS : Blocks.SMOOTH_SANDSTONE;
            if (Math.abs(x) < 2 && Math.abs(z) < 2 && y > 0 && y < 12) block = x == 0 && z == 0 ? Blocks.SHROOMLIGHT : Blocks.BROWN_TERRACOTTA;
            if ((cx + x) * side < WIDE && cz + z > -DEEP) continue;
            c.set(cx + x, y, cz + z, block);
        }
        for (int y : new int[]{12, 16}) for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            if (Math.max(Math.abs(x), Math.abs(z)) == 3 && c.isFree(cx + x, y, cz + z)) c.set(cx + x, y, cz + z, Canvas.stairs(Blocks.NETHER_BRICK_STAIRS, Canvas.inward(x, z), true));
        }
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            boolean edge = Math.max(Math.abs(x), Math.abs(z)) == 2;
            boolean post = edge && (x & 1) == 0 && (z & 1) == 0;
            c.set(cx + x, 13, cz + z, post ? Blocks.BONE_BLOCK : edge ? Blocks.SANDSTONE_WALL : Blocks.AIR);
            c.set(cx + x, 14, cz + z, post ? Blocks.BONE_BLOCK : Blocks.AIR);
            c.set(cx + x, 15, cz + z, edge ? Blocks.CUT_SANDSTONE : Blocks.AIR);
            c.set(cx + x, 16, cz + z, Blocks.NETHER_BRICKS);
            c.set(cx + x, 17, cz + z, Blocks.RED_TERRACOTTA);
            if (Math.abs(x) + Math.abs(z) <= 3) c.set(cx + x, 18, cz + z, Blocks.RED_TERRACOTTA);
            if (!edge) c.set(cx + x, 19, cz + z, Blocks.RED_TERRACOTTA);
        }
        c.set(cx, 13, cz, Blocks.LANTERN);
        for (int y = 20; y <= 25; y++) c.set(cx, y, cz, y == 20 ? Blocks.NETHER_BRICKS : Blocks.NETHER_BRICK_FENCE);
        Block[] flag = {Blocks.BLACK_CONCRETE, Blocks.BLACK_CONCRETE, Blocks.YELLOW_CONCRETE, Blocks.YELLOW_CONCRETE, Blocks.RED_CONCRETE, Blocks.RED_CONCRETE};
        for (int i = 0; i < flag.length; i++) {
            c.set(cx - side * (i + 1), 25 - i / 2, cz, flag[i]);
            if (i < 4) c.set(cx - side * (i + 1), 24 - i / 2, cz, flag[i]);
        }
    }

    private static void hall(Canvas c) {
        TycoonBuilds.podium(c, Blocks.SHROOMLIGHT, Blocks.POLISHED_BLACKSTONE, Blocks.POLISHED_BLACKSTONE_SLAB);
        for (int z = -9; z <= -3; z++) for (int x = -1; x <= 1; x++) c.set(x, 0, z, Blocks.RED_CARPET);
        for (int z = -6; z <= 6; z += 2) {
            c.pair(12, 0, z, Blocks.RED_CONCRETE);
            c.pair(12, 1, z, Blocks.TARGET);
            c.pair(12, 2, z, Blocks.SHROOMLIGHT);
            c.pair(12, 3, z, Blocks.YELLOW_CONCRETE);
        }
        for (int z : new int[]{-5, 5}) {
            for (int x = 8; x <= 10; x++) {
                c.pair(x, 0, z, Blocks.CRIMSON_PLANKS);
                c.pair(x, 1, z, Blocks.GREEN_CARPET);
            }
            c.pair(8, 0, z + 1, Canvas.stairs(Blocks.CRIMSON_STAIRS, Direction.SOUTH, false));
            c.pair(10, 0, z - 1, Canvas.stairs(Blocks.CRIMSON_STAIRS, Direction.NORTH, false));
        }
        BlockState barrel = Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP);
        for (int z : new int[]{-9, 9}) {
            c.set(6, 0, z, barrel);
            c.set(-6, 0, z, barrel);
        }
        c.quad(5, 9, 5, Blocks.CHAIN.defaultBlockState());
        c.quad(5, 8, 5, Blocks.SHROOMLIGHT.defaultBlockState());
        c.set(0, 9, 0, Blocks.CHAIN);
        c.set(0, 8, 0, Blocks.CHAIN);
        c.set(0, 7, 0, Blocks.SHROOMLIGHT);
        c.quad(1, 7, 0, Canvas.stairs(Blocks.WARPED_STAIRS, Direction.WEST, true));
        for (int x : new int[]{-11, 11}) for (int z : new int[]{-8, 8}) for (int y = 0; y <= 9; y++) c.set(x, y, z, y % 3 == 0 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE);
    }

    private CasinoBuild() {}
}
