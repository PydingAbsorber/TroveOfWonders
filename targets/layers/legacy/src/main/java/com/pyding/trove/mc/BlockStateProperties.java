package com.pyding.trove.mc;

public final class BlockStateProperties {
    public static final Property<Direction> FACING = new Property<>("facing");
    public static final Property<Direction> HORIZONTAL_FACING = FACING;
    public static final Property<Boolean> HANGING = new Property<>("hanging");
    public static final Property<Boolean> WATERLOGGED = new Property<>("waterlogged");
    public static final Property<Boolean> SEALED = new Property<>("sealed");

    private BlockStateProperties() {}
}
