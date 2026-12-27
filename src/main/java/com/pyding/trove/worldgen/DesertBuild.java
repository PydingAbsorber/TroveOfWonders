package com.pyding.trove.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

final class DesertBuild {
    private static final int[] COLUMNS = {13, 8, 3};

    static void build(Canvas c) {
        for (int y = -4; y <= -2; y++) c.box(-15, y, -15, 15, y, 15, Blocks.SANDSTONE);
        c.box(-15, -1, -15, 15, -1, 15, (x, y, z) -> {
            int d = Math.max(Math.abs(x), Math.abs(z));
            if (d == 15) return Blocks.CUT_SANDSTONE.defaultBlockState();
            if (d > 10) return ((x + z & 1) == 0 ? Blocks.SMOOTH_SANDSTONE : Blocks.CUT_SANDSTONE).defaultBlockState();
            if (d == 8) return ((x + z & 1) == 0 ? Blocks.ORANGE_TERRACOTTA : Blocks.BLUE_CONCRETE).defaultBlockState();
            if (d == 3) return Blocks.BLUE_CONCRETE.defaultBlockState();
            if (Math.abs(x) == Math.abs(z)) return Blocks.CHISELED_SANDSTONE.defaultBlockState();
            return c.pick(Blocks.SMOOTH_SANDSTONE, Blocks.SMOOTH_SANDSTONE, Blocks.CUT_SANDSTONE);
        });
        c.box(-14, 0, -14, 14, 8, 14, Blocks.AIR);
        for (int y = 0; y <= 9; y++) for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++) {
            if (Math.max(Math.abs(x), Math.abs(z)) != 10) continue;
            c.set(x, y, z, cella(Math.abs(x) == 10 ? z : x, y, Math.abs(x) == 10 && Math.abs(z) == 10));
        }
        for (int z = -12; z <= -10; z++) {
            boolean frame = z > -12;
            for (int y = 0; y <= 6; y++) for (int x = -3; x <= 3; x++) {
                int ax = Math.abs(x);
                if (ax <= 1 && y <= 3) c.set(x, y, z, Blocks.AIR);
                else if (frame && ax == 2 && y <= 3) c.set(x, y, z, y == 1 ? Blocks.ORANGE_TERRACOTTA : Blocks.CUT_SANDSTONE);
                else if (frame && y == 4 && ax <= 3) c.set(x, y, z, ax <= 1 ? Blocks.BLUE_GLAZED_TERRACOTTA : Blocks.CHISELED_SANDSTONE);
                else if (z == -11 && y == 5 && ax <= 3) c.set(x, y, z, x == 0 ? Blocks.YELLOW_GLAZED_TERRACOTTA.defaultBlockState() : Canvas.stairs(Blocks.SMOOTH_SANDSTONE_STAIRS, x > 0 ? Direction.WEST : Direction.EAST, false));
            }
        }
        for (int a : COLUMNS) {
            column(c, a, -13);
            column(c, -a, -13);
            column(c, a, 13);
            column(c, -a, 13);
            if (a == 13) continue;
            column(c, 13, a);
            column(c, 13, -a);
            column(c, -13, a);
            column(c, -13, -a);
        }
        for (int x = -14; x <= 14; x++) for (int z = -14; z <= 14; z++) {
            int d = Math.max(Math.abs(x), Math.abs(z));
            if (d > 10) c.set(x, 9, z, d == 12 || d == 13 || d == 14 ? Blocks.SMOOTH_SANDSTONE : Blocks.CUT_SANDSTONE);
            if (d == 14) c.set(x, 10, z, (x + z & 1) == 0 ? Blocks.CYAN_CONCRETE : Blocks.CHISELED_SANDSTONE);
            else if (d <= 13) c.set(x, 10, z, d >= 10 ? Blocks.CUT_SANDSTONE : (c.random.nextInt(9) == 0 ? Blocks.YELLOW_TERRACOTTA : Blocks.BLUE_CONCRETE));
        }
        for (int x = -15; x <= 15; x++) for (int z = -15; z <= 15; z++) {
            int d = Math.max(Math.abs(x), Math.abs(z));
            if (d == 15) {
                c.set(x, 10, z, Canvas.stairs(Blocks.SMOOTH_SANDSTONE_STAIRS, Canvas.inward(x, z), true));
                c.set(x, 11, z, Blocks.SMOOTH_SANDSTONE_SLAB);
            } else c.set(x, 11, z, d >= 13 ? Blocks.SMOOTH_SANDSTONE : Blocks.CUT_SANDSTONE);
        }
        roof(c);
        inside(c);
        yard(c);
    }

    private static BlockState cella(int along, int y, boolean corner) {
        if (corner) return Blocks.CHISELED_SANDSTONE.defaultBlockState();
        if (y == 0 || y == 9) return Blocks.CUT_SANDSTONE.defaultBlockState();
        if (y == 7) return (Math.floorMod(along, 3) == 0 ? Blocks.CYAN_CONCRETE : Blocks.SMOOTH_SANDSTONE).defaultBlockState();
        if (y >= 4 && y <= 6 && Math.floorMod(along, 5) == 0 && along != 0) return Blocks.ORANGE_STAINED_GLASS.defaultBlockState();
        return ((Math.floorDiv(along, 2) + y / 2 & 1) == 0 ? Blocks.SMOOTH_SANDSTONE : Blocks.SANDSTONE).defaultBlockState();
    }

    private static void column(Canvas c, int x, int z) {
        for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) {
            c.set(x + dx, 0, z + dz, Blocks.CUT_SANDSTONE);
            boolean side = dx != 0 || dz != 0;
            if (side && dx * dz == 0) {
                Direction facing = Canvas.inward(dx, dz);
                c.set(x + dx, 1, z + dz, Canvas.stairs(Blocks.SMOOTH_SANDSTONE_STAIRS, facing, false));
                c.set(x + dx, 7, z + dz, Canvas.stairs(Blocks.SMOOTH_SANDSTONE_STAIRS, facing, true));
            }
            c.set(x + dx, 8, z + dz, side && dx * dz != 0 ? Blocks.CHISELED_SANDSTONE : Blocks.CUT_SANDSTONE);
        }
        for (int y = 1; y <= 7; y++) c.set(x, y, z, y == 6 ? Blocks.BLUE_CONCRETE : Blocks.BONE_BLOCK);
    }

    private static void roof(Canvas c) {
        for (int k = 0; k < 8; k++) {
            int y = 12 + k;
            int w = 15 - k * 2;
            for (int z = -15; z <= 15; z++) for (int x = -w; x <= w; x++) {
                int ax = Math.abs(x);
                boolean end = Math.abs(z) == 15;
                boolean front = Math.abs(z) == 14;
                if (ax == w) c.set(x, y, z, end ? Blocks.SMOOTH_SANDSTONE_SLAB : Blocks.CUT_SANDSTONE_SLAB);
                else if (ax >= w - 2) c.set(x, y, z, end ? Blocks.SMOOTH_SANDSTONE : (z & 3) == 0 ? Blocks.CUT_SANDSTONE : Blocks.ORANGE_TERRACOTTA);
                else if (front) c.set(x, y, z, pediment(x, y));
                else if (!end) c.set(x, y, z, Blocks.AIR);
            }
        }
        for (int z : new int[]{-15, 15}) {
            c.set(0, 20, z, Blocks.CHISELED_SANDSTONE);
            c.set(0, 21, z, Blocks.YELLOW_GLAZED_TERRACOTTA);
            c.set(0, 22, z, Blocks.SANDSTONE_WALL);
            for (int x : new int[]{-15, 15}) {
                c.set(x, 12, z, Blocks.CHISELED_SANDSTONE);
                c.set(x, 13, z, Blocks.SANDSTONE_WALL);
            }
        }
    }

    private static Block pediment(int x, int y) {
        double d = Math.hypot(x, (y - 14.5) * 1.1);
        if (d <= 1.3) return Blocks.YELLOW_GLAZED_TERRACOTTA;
        if (d <= 2.4) return Blocks.ORANGE_TERRACOTTA;
        if (Math.abs(x) <= 8 && Math.abs(y - 14.5) <= 0.6 && Math.abs(x) % 2 == 1) return Blocks.YELLOW_TERRACOTTA;
        if (Math.abs(x) <= 8 && Math.abs(y - 14.5) <= 1.6 - Math.abs(x) * 0.12) return Blocks.BLUE_CONCRETE;
        return (x + y & 1) == 0 ? Blocks.SMOOTH_SANDSTONE : Blocks.CUT_SANDSTONE;
    }

    private static void inside(Canvas c) {
        TycoonBuilds.podium(c, Blocks.CHISELED_SANDSTONE, Blocks.YELLOW_GLAZED_TERRACOTTA, Blocks.CUT_SANDSTONE_SLAB);
        for (int y = 0; y <= 9; y++) c.quad(6, y, 6, (y == 0 || y == 9 ? Blocks.CHISELED_SANDSTONE : y == 3 || y == 6 ? Blocks.ORANGE_TERRACOTTA : y == 4 || y == 5 ? Blocks.BLUE_CONCRETE : Blocks.CUT_SANDSTONE).defaultBlockState());
        for (int i = -5; i <= 5; i++) c.quad(i, 9, 6, Blocks.CUT_SANDSTONE.defaultBlockState());
        for (int z : new int[]{-3, 3}) {
            c.pair(8, 0, z - 1, Blocks.YELLOW_GLAZED_TERRACOTTA);
            c.pair(8, 0, z, Blocks.CHISELED_SANDSTONE);
            c.pair(8, 0, z + 1, Blocks.YELLOW_GLAZED_TERRACOTTA);
            for (int k = -1; k <= 1; k++) c.pair(8, 1, z + k, Blocks.SMOOTH_SANDSTONE_SLAB);
        }
        for (int y = 0; y <= 5; y++) for (int x = -2; x <= 2; x++) {
            boolean niche = Math.abs(x) <= 1 && y >= 1 && y <= 3;
            c.set(x, y, 9, niche ? (x == 0 ? y == 3 ? Blocks.YELLOW_GLAZED_TERRACOTTA : y == 2 ? Blocks.POLISHED_BLACKSTONE : Blocks.ORANGE_TERRACOTTA : Blocks.BLUE_CONCRETE) : Math.abs(x) == 2 ? Blocks.CHISELED_SANDSTONE : Blocks.CUT_SANDSTONE);
        }
        BlockState barrel = Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP);
        c.set(5, 0, 9, barrel);
        c.set(-5, 0, 9, barrel);
        for (int i = -9; i <= 9; i++) {
            if (c.random.nextInt(4) == 0) c.add(9, 0, i, Blocks.DECORATED_POT.defaultBlockState());
            if (c.random.nextInt(4) == 0) c.add(-9, 0, i, Blocks.DECORATED_POT.defaultBlockState());
            if (c.random.nextInt(5) == 0) c.add(i, 0, 9, Blocks.SAND.defaultBlockState());
        }
        c.quad(9, 0, 9, Blocks.CHISELED_SANDSTONE.defaultBlockState());
        c.quad(9, 1, 9, Blocks.LANTERN.defaultBlockState());
        c.quad(5, 9, 0, Blocks.CHAIN.defaultBlockState());
        c.quad(5, 8, 0, Blocks.CHAIN.defaultBlockState());
        c.quad(5, 7, 0, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
    }

    private static void yard(Canvas c) {
        for (int side : new int[]{-1, 1}) {
            c.set(side * 5, 0, -12, Blocks.TERRACOTTA);
            for (int y = 1; y <= 3; y++) c.set(side * 5, y, -12, y == 1 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.ACACIA_LEAVES);
            for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) for (int y = -3; y <= 0; y++) c.set(side * 10 + x, y, -17 + z, y == 0 ? Blocks.CHISELED_SANDSTONE : Blocks.SANDSTONE);
            for (int y = 1; y <= 9; y++) c.set(side * 10, y, -17, y == 9 ? Blocks.YELLOW_GLAZED_TERRACOTTA : y % 3 == 0 ? Blocks.BLUE_CONCRETE : Blocks.CUT_SANDSTONE);
            c.set(side * 10, 10, -17, Blocks.SANDSTONE_WALL);
            for (int z = -18; z <= -16; z++) {
                for (int y = -3; y <= 0; y++) c.set(side * 4, y, z, y == 0 ? Blocks.CUT_SANDSTONE : Blocks.SANDSTONE);
                c.set(side * 4, 1, z, Blocks.POLISHED_BLACKSTONE);
            }
            c.set(side * 4, 2, -18, Blocks.YELLOW_TERRACOTTA);
            c.set(side * 4, 3, -18, Blocks.POLISHED_BLACKSTONE);
            c.set(side * 4, 4, -18, Blocks.POLISHED_BLACKSTONE_WALL);
            c.set(side * 4, 2, -17, Canvas.stairs(Blocks.POLISHED_BLACKSTONE_STAIRS, Direction.NORTH, false));
        }
        for (int x = -2; x <= 2; x++) for (int z = -18; z <= -16; z++) {
            c.set(x, -1, z, Math.abs(x) == 2 ? Blocks.CUT_SANDSTONE : Blocks.SMOOTH_SANDSTONE);
            c.set(x, -2, z, Blocks.SANDSTONE);
        }
    }

    private DesertBuild() {}
}
