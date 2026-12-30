package com.pyding.trove.mc;

public enum Rotation {
    NONE, CLOCKWISE_90, CLOCKWISE_180, COUNTERCLOCKWISE_90;

    public Direction rotate(Direction d) {
        return d.isFlat() ? Direction.flat(d.flatIndex() + ordinal()) : d;
    }
}
