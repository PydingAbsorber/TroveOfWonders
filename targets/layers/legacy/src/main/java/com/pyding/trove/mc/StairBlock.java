package com.pyding.trove.mc;

public class StairBlock extends PlantBlock {
    public static final Property<Direction> FACING = BlockStateProperties.FACING;
    public static final Property<Half> HALF = new Property<>("half");

    public StairBlock(String name) {
        super(name);
    }
}
