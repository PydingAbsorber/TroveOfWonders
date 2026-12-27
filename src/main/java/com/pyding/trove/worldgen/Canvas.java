package com.pyding.trove.worldgen;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

final class Canvas {
    static final BlockState AIR = Blocks.AIR.defaultBlockState();

    interface Shape {
        boolean has(int x, int y, int z);
    }

    interface Paint {
        @Nullable
        BlockState at(int x, int y, int z);
    }

    private final Long2ObjectOpenHashMap<BlockState> blocks = new Long2ObjectOpenHashMap<>();
    final RandomSource random;
    private final boolean end;

    Canvas(long seed, boolean end) {
        random = RandomSource.create(seed);
        this.end = end;
    }

    @Nullable
    BlockState get(int x, int y, int z) {
        return blocks.get(BlockPos.asLong(x, y, z));
    }

    boolean isFree(int x, int y, int z) {
        BlockState state = get(x, y, z);
        return state == null || state.isAir();
    }

    void set(int x, int y, int z, @Nullable BlockState state) {
        if (state != null && end) state = forEnd(state);
        if (state == null) return;
        if (state.hasProperty(LeavesBlock.PERSISTENT)) state = state.setValue(LeavesBlock.PERSISTENT, true);
        blocks.put(BlockPos.asLong(x, y, z), state);
    }

    void set(int x, int y, int z, Block block) {
        set(x, y, z, block.defaultBlockState());
    }

    void add(int x, int y, int z, BlockState state) {
        if (isFree(x, y, z)) set(x, y, z, state);
    }

    @Nullable
    private static BlockState forEnd(BlockState state) {
        Block block = state.getBlock();
        if (block instanceof LeavesBlock || block == Blocks.CAVE_VINES || block == Blocks.CAVE_VINES_PLANT) return null;
        if (block == Blocks.PINK_TERRACOTTA || block == Blocks.STRIPPED_BIRCH_WOOD || block == Blocks.PACKED_MUD || block == Blocks.SMOOTH_SANDSTONE) return Blocks.END_STONE_BRICKS.defaultBlockState();
        if (block == Blocks.STRIPPED_CHERRY_WOOD || block == Blocks.CHERRY_PLANKS || block == Blocks.MUD_BRICKS) return Blocks.END_STONE.defaultBlockState();
        if (block == Blocks.MOSS_BLOCK || block == Blocks.GRASS_BLOCK) return Blocks.END_STONE.defaultBlockState();
        return state;
    }

    void quad(int x, int y, int z, BlockState state) {
        for (Rotation rotation : Rotation.values()) {
            BlockPos pos = new BlockPos(x, y, z).rotate(rotation);
            set(pos.getX(), y, pos.getZ(), state.rotate(rotation));
        }
    }

    void oct(int x, int y, int z, BlockState state) {
        quad(x, y, z, state);
        quad(-x, y, z, state.mirror(Mirror.FRONT_BACK));
    }

    void oct(int x, int y, int z, Block block) {
        oct(x, y, z, block.defaultBlockState());
    }

    void pair(int x, int y, int z, BlockState state) {
        set(x, y, z, state);
        set(-x, y, z, state.mirror(Mirror.FRONT_BACK));
    }

    void pair(int x, int y, int z, Block block) {
        pair(x, y, z, block.defaultBlockState());
    }

    void box(int x0, int y0, int z0, int x1, int y1, int z1, Paint paint) {
        for (int x = x0; x <= x1; x++) for (int y = y0; y <= y1; y++) for (int z = z0; z <= z1; z++) set(x, y, z, paint.at(x, y, z));
    }

    void box(int x0, int y0, int z0, int x1, int y1, int z1, Block block) {
        box(x0, y0, z0, x1, y1, z1, (x, y, z) -> block.defaultBlockState());
    }

    void layer(int y, int size, Shape shape, Paint paint) {
        for (int x = -size; x <= size; x++) for (int z = -size; z <= size; z++) if (shape.has(x, y, z)) set(x, y, z, paint.at(x, y, z));
    }

    void rim(int y, int size, Shape shape, Paint paint) {
        layer(y, size, (x, h, z) -> shape.has(x, h, z) && !(shape.has(x + 1, h, z) && shape.has(x - 1, h, z) && shape.has(x, h, z + 1) && shape.has(x, h, z - 1)), paint);
    }

    void shell(int size, int y0, int y1, Shape shape, Paint paint) {
        for (int y = y0; y <= y1; y++) {
            layer(y, size, shape, (x, h, z) -> {
                boolean inner = shape.has(x + 1, h, z) && shape.has(x - 1, h, z) && shape.has(x, h, z + 1) && shape.has(x, h, z - 1) && shape.has(x, h + 1, z);
                return inner ? AIR : paint.at(x, h, z);
            });
        }
    }

    void tube(List<Vec3> path, DoubleUnaryOperator radius, Paint paint) {
        int steps = 24 * path.size();
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            Vec3 p = spline(path, t);
            double r = radius.applyAsDouble(t);
            int reach = Mth.ceil(r);
            for (int x = -reach; x <= reach; x++) for (int y = -reach; y <= reach; y++) for (int z = -reach; z <= reach; z++) {
                int bx = Mth.floor(p.x + 0.5) + x;
                int by = Mth.floor(p.y + 0.5) + y;
                int bz = Mth.floor(p.z + 0.5) + z;
                if (p.distanceToSqr(bx, by, bz) <= r * r + 0.2) set(bx, by, bz, paint.at(bx, by, bz));
            }
        }
    }

    private static Vec3 spline(List<Vec3> path, double t) {
        double at = t * (path.size() - 1);
        int i = Math.min((int) at, path.size() - 2);
        float f = (float) (at - i);
        Vec3 a = path.get(Math.max(0, i - 1)), b = path.get(i), c = path.get(i + 1), d = path.get(Math.min(path.size() - 1, i + 2));
        return new Vec3(Mth.catmullrom(f, (float) a.x, (float) b.x, (float) c.x, (float) d.x), Mth.catmullrom(f, (float) a.y, (float) b.y, (float) c.y, (float) d.y),
                Mth.catmullrom(f, (float) a.z, (float) b.z, (float) c.z, (float) d.z));
    }

    void creep(int y0, int y1, double density, int size, Shape allowed, Block... leaves) {
        double phase = random.nextDouble() * 50;
        List<long[]> spots = new ArrayList<>();
        for (int x = -size; x <= size; x++) for (int z = -size; z <= size; z++) for (int y = y0; y <= y1; y++) {
            if (get(x, y, z) != null || !allowed.has(x, y, z)) continue;
            boolean touches = false;
            for (Direction dir : Direction.values()) {
                if (dir == Direction.UP) continue;
                BlockState near = get(x + dir.getStepX(), y + dir.getStepY(), z + dir.getStepZ());
                touches |= near != null && !near.isAir() && near.canOcclude() | near.is(net.neoforged.neoforge.common.Tags.Blocks.GLASS_BLOCKS);
            }
            double noise = Math.sin(x * 0.55 + phase) + Math.cos(z * 0.5 - phase) + Math.sin((x - z) * 0.31 + phase * 2) + Math.cos(y * 0.22 + x * 0.2 + phase);
            if (touches && noise / 4 + random.nextDouble() * 0.45 > 1 - density) spots.add(new long[]{x, y, z});
        }
        for (long[] p : spots) set((int) p[0], (int) p[1], (int) p[2], leaves[random.nextInt(leaves.length)]);
    }

    void berries(int x, int top, int z, int length) {
        for (int i = 0; i < length; i++) {
            if (!isFree(x, top - i, z)) return;
            boolean tip = i == length - 1 || !isFree(x, top - i - 1, z);
            set(x, top - i, z, (tip ? Blocks.CAVE_VINES : Blocks.CAVE_VINES_PLANT).defaultBlockState().setValue(BlockStateProperties.BERRIES, random.nextInt(3) > 0));
        }
    }

    void hang(int x, int top, int z, int chain, Block lantern) {
        for (int i = 0; i < chain; i++) set(x, top - i, z, Blocks.CHAIN);
        set(x, top - chain, z, lantern.defaultBlockState().setValue(BlockStateProperties.HANGING, true));
    }

    BlockState pick(Block... options) {
        return options[random.nextInt(options.length)].defaultBlockState();
    }

    BlockState candles(Block block) {
        return block.defaultBlockState().setValue(CandleBlock.CANDLES, 1 + random.nextInt(4)).setValue(CandleBlock.LIT, true);
    }

    static BlockState stairs(Block block, Direction facing, boolean upsideDown) {
        return block.defaultBlockState().setValue(StairBlock.FACING, facing).setValue(StairBlock.HALF, upsideDown ? Half.TOP : Half.BOTTOM);
    }

    static BlockState shutter(Block block, Direction away) {
        return block.defaultBlockState().setValue(TrapDoorBlock.FACING, away).setValue(TrapDoorBlock.OPEN, true);
    }

    static Direction inward(int x, int z) {
        if (Math.abs(x) > Math.abs(z)) return x > 0 ? Direction.WEST : Direction.EAST;
        return z > 0 ? Direction.NORTH : Direction.SOUTH;
    }

    static boolean octagon(int x, int z, double r) {
        int ax = Math.abs(x);
        int az = Math.abs(z);
        return Math.max(ax, az) <= r + 0.4 && (ax + az) * 0.7072 <= r + 0.4;
    }

    static boolean circle(double x, double z, double r) {
        return x * x + z * z <= r * r + 0.5;
    }

    static double table(double at, double... knots) {
        for (int i = 2; i < knots.length; i += 2) {
            if (at <= knots[i]) return Mth.lerp(Mth.clamp((at - knots[i - 2]) / (knots[i] - knots[i - 2]), 0, 1), knots[i - 1], knots[i + 1]);
        }
        return knots[knots.length - 1];
    }
}
