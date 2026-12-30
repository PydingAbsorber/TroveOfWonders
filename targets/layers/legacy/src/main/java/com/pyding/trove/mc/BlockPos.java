package com.pyding.trove.mc;

public class BlockPos {
    protected int x, y, z;

    public BlockPos(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZ() {
        return z;
    }

    public BlockPos offset(int dx, int dy, int dz) {
        return new BlockPos(x + dx, y + dy, z + dz);
    }

    public static long asLong(int x, int y, int z) {
        return (x & 0x3FFFFFFL) << 38 | (z & 0x3FFFFFFL) << 12 | y & 0xFFFL;
    }

    public long asLong() {
        return asLong(x, y, z);
    }

    public static BlockPos of(long v) {
        return new BlockPos((int) (v >> 38), (int) (v << 52 >> 52), (int) (v << 26 >> 38));
    }

    public BlockPos rotate(Rotation rotation) {
        return switch (rotation) {
            case NONE -> this;
            case CLOCKWISE_90 -> new BlockPos(-z, y, x);
            case CLOCKWISE_180 -> new BlockPos(-x, y, -z);
            case COUNTERCLOCKWISE_90 -> new BlockPos(z, y, -x);
        };
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof BlockPos p && p.x == x && p.y == y && p.z == z;
    }

    @Override
    public int hashCode() {
        return (y + z * 31) * 31 + x;
    }

    public String toShortString() {
        return x + ", " + y + ", " + z;
    }
}
