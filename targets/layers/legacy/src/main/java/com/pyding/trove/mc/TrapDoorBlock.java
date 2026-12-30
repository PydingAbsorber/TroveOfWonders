package com.pyding.trove.mc;

public class TrapDoorBlock extends PlantBlock {
    public static final Property<Direction> FACING = BlockStateProperties.FACING;
    public static final Property<Boolean> OPEN = new Property<>("open");

    public TrapDoorBlock(String name) {
        super(name);
    }
}
