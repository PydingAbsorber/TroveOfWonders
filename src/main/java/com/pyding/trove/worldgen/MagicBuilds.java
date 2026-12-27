package com.pyding.trove.worldgen;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.List;

final class MagicBuilds {
    private static final Block[] GREENS = {Blocks.AZALEA_LEAVES, Blocks.AZALEA_LEAVES, Blocks.FLOWERING_AZALEA_LEAVES, Blocks.OAK_LEAVES};

    static void shroom(Canvas c) {
        floor(c, 12.5);
        c.shell(14, 0, 24, (x, y, z) -> y >= 0 && y <= 26 && Canvas.circle(x, z, trunk(y)), (x, y, z) -> {
            double window = Math.hypot(y - 4, z);
            if (Math.abs(x) > 6 && window <= 2.3) return c.pick(Blocks.PURPLE_STAINED_GLASS, Blocks.MAGENTA_STAINED_GLASS);
            if (Math.abs(x) > 6 && window <= 3.4) return Blocks.DARK_OAK_PLANKS.defaultBlockState();
            double high = Math.hypot(y - 13, x);
            if (z < -4 && high <= 1.6) return Blocks.MAGENTA_STAINED_GLASS.defaultBlockState();
            if (z < -4 && high <= 2.6) return Blocks.DARK_OAK_PLANKS.defaultBlockState();
            double grain = Math.sin(Math.atan2(z, x) * 7 + y * 0.25) * 2.5 + c.random.nextInt(3);
            return (y + grain < 7 ? Blocks.PINK_TERRACOTTA : y + grain < 15 ? Blocks.STRIPPED_CHERRY_WOOD : Blocks.CHERRY_PLANKS).defaultBlockState();
        });
        for (int y = 9; y <= 16; y += 7) {
            int h = y;
            c.layer(y, 11, (x, l, z) -> Canvas.circle(x, z, trunk(h) - 1), (x, l, z) -> (x == 0 || z == 0 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.DARK_OAK_PLANKS).defaultBlockState());
        }

        for (int y = 7; y <= 11; y++) {
            double r = Canvas.table(y, 7, 15, 8, 14.4, 9, 13, 10, 11, 11, 9.4);
            c.layer(y, 16, (x, h, z) -> z < 5 && Canvas.circle(x, z, r - Math.max(0, z) * 0.8) && !Canvas.circle(x, z, trunk(h)) && !(h == 7 && Canvas.circle(x, z, r - 1.4)),
                    (x, h, z) -> h == 7 ? Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState() : c.pick(Blocks.AMETHYST_BLOCK, Blocks.PURPUR_BLOCK, Blocks.PURPLE_TERRACOTTA));
        }

        c.shell(17, 25, 36, (x, y, z) -> y >= 25 && y <= 35 && Canvas.circle(x, z, cap(x, y, z)), (x, y, z) -> {
            int h = y + c.random.nextInt(3) - 1;
            if (y == 25 || h <= 26) return Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState();
            if (h <= 28) return c.pick(Blocks.PRISMARINE, Blocks.PRISMARINE, Blocks.WARPED_PLANKS, Blocks.DIORITE);
            if (h <= 30) return c.pick(Blocks.PRISMARINE, Blocks.PURPUR_BLOCK, Blocks.CYAN_TERRACOTTA, Blocks.PURPLE_TERRACOTTA);
            return c.pick(Blocks.AMETHYST_BLOCK, Blocks.AMETHYST_BLOCK, Blocks.PURPUR_BLOCK, Blocks.PURPLE_CONCRETE);
        });
        c.layer(25, 17, (x, y, z) -> Canvas.circle(x, z, cap(x, 25, z) - 1), (x, y, z) -> {
            int gill = Math.floorMod((int) Math.round(Math.atan2(z, x) * 12), 3);
            return gill == 0 ? Blocks.MUSHROOM_STEM.defaultBlockState() : c.random.nextInt(14) == 0 ? Blocks.SHROOMLIGHT.defaultBlockState() : Blocks.CALCITE.defaultBlockState();
        });
        c.layer(24, 17, (x, y, z) -> Canvas.circle(x, z, cap(x, 25, z)) && !Canvas.circle(x, z, cap(x, 25, z) - 1.3), (x, y, z) -> Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState());

        for (int i = 0; i < 26; i++) {
            double a = i * Math.PI / 13 + c.random.nextDouble() * 0.12;
            double r = 12.6 + c.random.nextDouble() * 2;
            int x = (int) Math.round(Math.cos(a) * r);
            int z = (int) Math.round(Math.sin(a) * r);
            int top = c.isFree(x, 24, z) ? 24 : 23;
            int length = 1 + c.random.nextInt(4);
            if (i % 3 == 0) c.hang(x, top, z, length, i % 2 == 0 ? Blocks.LANTERN : Blocks.SOUL_LANTERN);
            else for (int k = 0; k < length + 1; k++) c.set(x, top - k, z, c.pick(Blocks.CHERRY_LEAVES, Blocks.CHERRY_LEAVES, Blocks.FLOWERING_AZALEA_LEAVES));
        }

        c.tube(List.of(new Vec3(-8, 32, -3), new Vec3(-8, 35, -3), new Vec3(-9, 38, -3)), t -> 1, (x, y, z) -> Blocks.STRIPPED_BIRCH_WOOD.defaultBlockState());
        c.shell(16, 38, 41, (x, y, z) -> y >= 38 && y <= 41 && Canvas.circle(x + 9, z + 3, Canvas.table(y, 38, 4.4, 39, 4, 40, 3, 41, 1.6)),
                (x, y, z) -> y == 38 ? Blocks.LIGHT_BLUE_TERRACOTTA.defaultBlockState() : c.pick(Blocks.AMETHYST_BLOCK, Blocks.PURPUR_BLOCK));
        c.layer(38, 16, (x, y, z) -> Canvas.circle(x + 9, z + 3, 3), (x, y, z) -> Blocks.MUSHROOM_STEM.defaultBlockState());

        c.tube(List.of(new Vec3(6, 14, 1), new Vec3(9, 18, 1), new Vec3(13, 19.5, 1), new Vec3(16, 17, 1), new Vec3(15.5, 14, 1), new Vec3(13, 14, 1), new Vec3(13, 16, 1)), t -> 1.1 - t * 0.7,
                (x, y, z) -> Blocks.DARK_OAK_WOOD.defaultBlockState());
        pendant(c, 15, 12, 1);

        c.layer(10, 16, (x, y, z) -> x < -7 && Canvas.circle(x + 9, z, 4.4) && c.isFree(x, 10, z), (x, y, z) -> Blocks.SPRUCE_PLANKS.defaultBlockState());
        c.rim(11, 16, (x, y, z) -> Canvas.circle(x + 9, z, 4.4), (x, y, z) -> x < -9 && c.isFree(x, y, z) ? (x + z & 1) == 0 ? Blocks.AMETHYST_CLUSTER.defaultBlockState() : Blocks.SPRUCE_FENCE.defaultBlockState() : null);

        c.creep(1, 22, 0.4, 14, (x, y, z) -> !(z < -6 && Math.abs(x) <= 3) && !(Math.abs(x) > 6 && Math.hypot(y - 4, z) < 3.6), GREENS);
        entrance(c, Blocks.DARK_OAK_PLANKS, Blocks.STRIPPED_DARK_OAK_LOG);
        room(c, 8);

        for (int y = 0; y <= 10; y++) {
            c.set(0, y, 6, Blocks.STRIPPED_DARK_OAK_LOG);
            c.set(0, y, 5, Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.NORTH));
        }
        c.layer(10, 9, (x, y, z) -> Canvas.circle(x, z, trunk(10) - 1.2) && !Canvas.circle(x, z, trunk(10) - 2.4) && z < 3, (x, y, z) -> Blocks.BOOKSHELF.defaultBlockState());
        c.layer(11, 9, (x, y, z) -> Canvas.circle(x, z, trunk(11) - 1.2) && !Canvas.circle(x, z, trunk(11) - 2.2) && z < 3 && Math.abs(x) > 2, (x, y, z) -> Blocks.BOOKSHELF.defaultBlockState());
        c.set(0, 10, 0, Blocks.LECTERN);
        c.hang(0, 15, 0, 1, Blocks.SOUL_LANTERN);
    }

    private static double trunk(int y) {
        return Canvas.table(y, 0, 12.4, 1, 11.7, 3, 11, 7, 10.4, 9, 9.6, 11, 8.2, 14, 6.6, 18, 5.4, 23, 5.2, 26, 6.5);
    }

    private static double cap(int x, int y, int z) {
        double wave = 0.7 * Math.sin(Math.atan2(z, x) * 3 + 0.8);
        return Canvas.table(y, 25, 15.4, 26, 16, 27, 15.6, 28, 14.8, 29, 13.8, 30, 12.6, 31, 11, 32, 9.4, 33, 7.4, 34, 5, 35, 2.6) + wave * (y < 30 ? 1 : 0.4);
    }

    static void hat(Canvas c) {
        floor(c, 12);
        c.shell(12, 0, 6, (x, y, z) -> y >= 0 && y <= 8 && Canvas.circle(x, z, 11), (x, y, z) -> {
            int sector = Math.floorMod((int) Math.round(Math.atan2(z, x) * 24 / Math.PI), 48);
            if (sector % 6 == 0) return Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
            if (y == 0) return c.pick(Blocks.MUD_BRICKS, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE);
            if (y >= 2 && y <= 4 && sector % 6 >= 2 && sector % 6 <= 4 && sector % 12 < 6) return Blocks.YELLOW_STAINED_GLASS.defaultBlockState();
            return c.pick(Blocks.SMOOTH_SANDSTONE, Blocks.STRIPPED_BIRCH_WOOD, Blocks.SMOOTH_SANDSTONE, Blocks.MUD_BRICKS);
        });
        c.layer(6, 17, (x, y, z) -> Canvas.circle(x, z, brim(x, z)) && !Canvas.circle(x, z, 10.4), (x, y, z) -> (Canvas.circle(x, z, brim(x, z) - 1.2) ? Blocks.SPRUCE_PLANKS : Blocks.DARK_OAK_PLANKS).defaultBlockState());
        c.layer(5, 17, (x, y, z) -> Canvas.circle(x, z, brim(x, z)) && !Canvas.circle(x, z, brim(x, z) - 1) && Math.abs(x) > 5, (x, y, z) -> Blocks.DARK_OAK_SLAB.defaultBlockState()
                .setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.TOP));

        c.shell(16, 7, 24, (x, y, z) -> y >= 6 && y <= 24 && Canvas.circle(x - lean(y), z, cone(y)), (x, y, z) -> felt(c, y));
        c.tube(List.of(new Vec3(lean(24), 24, 0), new Vec3(-9, 28, 0), new Vec3(-12.5, 30, 0), new Vec3(-16, 29.4, 0)), t -> 2.6 - 2 * t, (x, y, z) -> felt(c, y));
        pendant(c, -16, 27, 0);

        for (int i = -11; i <= 11; i++) {
            {
                c.set(i, 8, 0, Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, Direction.Axis.X));
                if (i != 0) c.set(0, 8, i, Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState().setValue(net.minecraft.world.level.block.RotatedPillarBlock.AXIS, Direction.Axis.Z));
            }
        }

        for (int z = -12; z <= -4; z++) for (int y = 9; y <= 13; y++) for (int x = -3; x <= 3; x++) {
            boolean front = z == -12;
            BlockState state = Math.abs(x) == 3 ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState() : y == 9 || y == 13 ? Blocks.SPRUCE_PLANKS.defaultBlockState()
                    : front ? (Math.abs(x) <= 1 && y <= 12 ? Blocks.YELLOW_STAINED_GLASS : Blocks.SMOOTH_SANDSTONE).defaultBlockState() : z == -11 ? Blocks.SHROOMLIGHT.defaultBlockState() : null;
            if (Math.abs(x) == 3 && !front && z > -11) state = Blocks.SMOOTH_SANDSTONE.defaultBlockState();
            if (front || c.isFree(x, y, z)) if (!insideHat(x, y, z)) c.set(x, y, z, state);
        }
        for (int z = -13; z <= -3; z++) for (int k = 0; k <= 4; k++) {
            if (insideHat(4 - k, 13 + k, z)) continue;
            if (k == 4) c.set(0, 17, z, Blocks.SPRUCE_PLANKS);
            else {
                c.pair(4 - k, 13 + k, z, Canvas.stairs(Blocks.SPRUCE_STAIRS, Direction.WEST, false));
                for (int x = -(3 - k); x <= 3 - k; x++) if (!insideHat(x, 13 + k, z)) c.set(x, 13 + k, z, z == -13 ? null : (k == 0 ? Blocks.SPRUCE_PLANKS : Blocks.SMOOTH_SANDSTONE).defaultBlockState());
            }
        }

        for (int y = 7; y <= 20; y++) for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            if (insideHat(8 + x, y, 6 + z)) continue;
            c.set(8 + x, y, 6 + z, x == 0 && z == 0 && y > 18 ? Canvas.AIR : c.pick(Blocks.COBBLESTONE, Blocks.ANDESITE, Blocks.STONE_BRICKS, Blocks.DIORITE));
        }
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (Math.max(Math.abs(x), Math.abs(z)) == 2 && Math.abs(x) + Math.abs(z) < 4) c.set(8 + x, 18, 6 + z, Blocks.COBBLESTONE_WALL);
        for (int i = 0; i < 12; i++) {
            int x = 8 - i * i / 24 + c.random.nextInt(2);
            int z = 6 + c.random.nextInt(2);
            Block smoke = i % 3 == 0 ? Blocks.MAGENTA_STAINED_GLASS : Blocks.PURPLE_STAINED_GLASS;
            c.set(x, 22 + i, z, smoke);
            if (i < 8) c.set(x + 1, 22 + i, z, Blocks.PURPLE_STAINED_GLASS);
            if (i > 1 && i < 7) c.set(x, 22 + i, z - 1, i % 2 == 0 ? Blocks.BLUE_STAINED_GLASS : Blocks.PURPLE_STAINED_GLASS);
        }

        entrance(c, Blocks.DARK_OAK_PLANKS, Blocks.STRIPPED_DARK_OAK_LOG);
        c.creep(7, 24, 0.36, 16, (x, y, z) -> !(z < -10 && Math.abs(x) <= 4 && y < 18), GREENS);
        c.creep(0, 2, 0.5, 15, (x, y, z) -> !(z < 0 && Math.abs(x) <= 4) && Canvas.circle(x, z, 13.4), GREENS);
        for (int i = 0; i < 40; i++) {
            double a = c.random.nextDouble() * Math.PI * 2;
            double r = 12.6 + c.random.nextDouble() * 1.8;
            int x = (int) Math.round(Math.cos(a) * r);
            int z = (int) Math.round(Math.sin(a) * r);
            if (z < -8 && Math.abs(x) <= 2 || c.isFree(x, 6, z) || !c.isFree(x, 5, z) || !c.isFree(x, 4, z)) continue;
            if (i % 4 == 0) c.hang(x, 5, z, 1 + c.random.nextInt(2), Blocks.SOUL_LANTERN);
            else c.berries(x, 5, z, 1 + c.random.nextInt(3));
        }
        room(c, 7);
    }

    private static double brim(int x, int z) {
        return 14.8 + 1.1 * Math.sin(Math.atan2(z, x) * 2 + 0.6);
    }

    private static double cone(int y) {
        return Canvas.table(y, 6, 14, 7, 13, 8, 12.2, 10, 11, 14, 8.6, 18, 6.2, 21, 4.4, 24, 2.7);
    }

    private static double lean(int y) {
        double bend = Math.max(0, y - 13);
        return -bend * bend / 20;
    }

    private static boolean insideHat(int x, int y, int z) {
        return y <= 24 && Canvas.circle(x - lean(y), z, cone(y) - 1.1);
    }

    private static BlockState felt(Canvas c, int y) {
        int h = y + c.random.nextInt(7) - 3;
        if (h <= 12) return c.pick(Blocks.CRIMSON_PLANKS, Blocks.CRIMSON_PLANKS, Blocks.MAGENTA_TERRACOTTA, Blocks.STRIPPED_CRIMSON_HYPHAE);
        if (h <= 18) return c.pick(Blocks.CRIMSON_PLANKS, Blocks.PURPLE_TERRACOTTA, Blocks.CRIMSON_HYPHAE, Blocks.RED_NETHER_BRICKS);
        return c.pick(Blocks.RED_NETHER_BRICKS, Blocks.CRIMSON_HYPHAE, Blocks.CRIMSON_HYPHAE, Blocks.PURPLE_TERRACOTTA);
    }

    private static void pendant(Canvas c, int x, int top, int z) {
        for (int i = 0; i < 4; i++) c.set(x, top - i, z, Blocks.CHAIN);
        int y = top - 4;
        c.set(x, y, z, Blocks.SPRUCE_PLANKS);
        for (int k = 1; k <= 3; k++) {
            c.set(x, y - k, z, k == 2 ? Blocks.SHROOMLIGHT : Blocks.AMETHYST_BLOCK);
            if (k == 1 || Math.abs(x) > 16) continue;
            for (Direction dir : Direction.Plane.HORIZONTAL) c.set(x + dir.getStepX(), y - k, z + dir.getStepZ(), k == 2 ? Blocks.PURPLE_STAINED_GLASS : Blocks.MAGENTA_STAINED_GLASS);
        }
    }

    private static void floor(Canvas c, double r) {
        for (int y = -3; y <= -2; y++) c.layer(y, 14, (x, h, z) -> Canvas.circle(x, z, r), (x, h, z) -> c.pick(Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.MOSSY_COBBLESTONE));
        c.layer(-1, 14, (x, y, z) -> Canvas.circle(x, z, r), (x, y, z) -> {
            double d = Math.hypot(x, z);
            double star = 3.4 + 3.6 * Math.pow(Math.abs(Math.cos(Math.atan2(z, x) * 2.5)), 3);
            if (d <= star) return (d > star - 1.1 ? Blocks.MAGENTA_TERRACOTTA : Blocks.PURPLE_TERRACOTTA).defaultBlockState();
            if (d > 7.6 && d <= 8.6) return Blocks.AMETHYST_BLOCK.defaultBlockState();
            return ((x + z & 1) == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS).defaultBlockState();
        });
    }

    private static void entrance(Canvas c, Block frame, Block post) {
        for (int z = -13; z <= -10; z++) {
            boolean arch = z == -12 || z == -11;
            for (int y = 0; y <= 5; y++) for (int x = -2; x <= 2; x++) {
                boolean open = Math.abs(x) <= 1 && y <= 3 || x == 0 && y == 4;
                if (open) c.set(x, y, z, Canvas.AIR);
                else if (arch) c.set(x, y, z, Math.abs(x) == 2 ? post : frame);
            }
        }
        for (int z = -16; z <= -12; z++) for (int x = -1; x <= 1; x++) c.set(x, -1, z, c.pick(Blocks.STONE_BRICKS, Blocks.MOSSY_COBBLESTONE, Blocks.COBBLESTONE, Blocks.SPRUCE_PLANKS));
        c.pair(3, 0, -13, Blocks.SPRUCE_FENCE);
        c.pair(3, 1, -13, Blocks.LANTERN);
    }

    private static void room(Canvas c, int ceiling) {
        TycoonBuilds.podium(c, Blocks.AMETHYST_BLOCK, Blocks.MAGENTA_GLAZED_TERRACOTTA, Blocks.PURPUR_SLAB);
        for (int x = -10; x <= 10; x++) for (int z = -10; z <= 10; z++) {
            if (!Canvas.circle(x, z, 9.4) || Canvas.circle(x, z, 8.6) || z < -5 && Math.abs(x) <= 3 || Math.abs(z) <= 3 || !c.isFree(x, 0, z)) continue;
            int kind = Math.floorMod(x * 3 + z, 5);
            if (kind == 4) {
                c.set(x, 0, z, Blocks.AMETHYST_CLUSTER);
                continue;
            }
            for (int y = 0; y <= 2; y++) c.add(x, y, z, (c.random.nextInt(4) == 0 ? Blocks.CHISELED_BOOKSHELF : Blocks.BOOKSHELF).defaultBlockState());
            if (c.random.nextInt(3) == 0) c.add(x, 3, z, c.candles(Blocks.PURPLE_CANDLE));
        }
        BlockState barrel = Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP);
        for (int x : new int[]{-6, 6}) for (int z : new int[]{-3, 3}) c.set(x, 0, z, barrel);
        c.set(5, 0, 6, Blocks.LECTERN);
        c.set(-5, 0, 6, Blocks.BREWING_STAND);
        c.set(-7, 0, 0, Blocks.CAULDRON);
        c.set(7, 0, 0, Blocks.CRAFTING_TABLE);
        c.quad(8, 4, 5, Blocks.AIR.defaultBlockState());
        c.oct(3, 0, 8, Blocks.SHROOMLIGHT);
        c.set(3, 0, -8, Blocks.AIR);
        c.set(-3, 0, -8, Blocks.AIR);
        c.quad(5, ceiling, 0, Blocks.SOUL_LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
    }

    private MagicBuilds() {}
}
