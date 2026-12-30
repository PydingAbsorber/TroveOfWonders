package com.pyding.trove.mc;

public enum Direction {
    DOWN(0, -1, 0), UP(0, 1, 0), NORTH(0, 0, -1), SOUTH(0, 0, 1), WEST(-1, 0, 0), EAST(1, 0, 0);

    public enum Axis {X, Y, Z}

    public enum Plane implements Iterable<Direction> {
        HORIZONTAL;

        @Override
        public java.util.Iterator<Direction> iterator() {
            return java.util.List.of(NORTH, EAST, SOUTH, WEST).iterator();
        }
    }

    private static final Direction[] FLAT = {SOUTH, WEST, NORTH, EAST};
    private final int x, y, z;

    Direction(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public int getStepX() {
        return x;
    }

    public int getStepY() {
        return y;
    }

    public int getStepZ() {
        return z;
    }

    public Axis getAxis() {
        return y != 0 ? Axis.Y : x != 0 ? Axis.X : Axis.Z;
    }

    public boolean isFlat() {
        return y == 0;
    }

    public int flatIndex() {
        return switch (this) {
            case WEST -> 1;
            case NORTH -> 2;
            case EAST -> 3;
            default -> 0;
        };
    }

    public static Direction flat(int index) {
        return FLAT[index & 3];
    }

    public float toYRot() {
        return flatIndex() * 90;
    }

    public Direction getOpposite() {
        return switch (this) {
            case DOWN -> UP;
            case UP -> DOWN;
            case NORTH -> SOUTH;
            case SOUTH -> NORTH;
            case WEST -> EAST;
            case EAST -> WEST;
        };
    }
}
