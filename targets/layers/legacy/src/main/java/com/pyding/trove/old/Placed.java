package com.pyding.trove.old;

import com.pyding.trove.mc.BlockState;
import com.pyding.trove.mc.Block;
import com.pyding.trove.mc.BarrelBlock;
import com.pyding.trove.mc.BlockStateProperties;
import com.pyding.trove.mc.Direction;
import com.pyding.trove.mc.Half;
import com.pyding.trove.mc.LadderBlock;
import com.pyding.trove.mc.Lantern;
import com.pyding.trove.mc.RotatedPillarBlock;
import com.pyding.trove.mc.SlabBlock;
import com.pyding.trove.mc.SlabType;
import com.pyding.trove.mc.StairBlock;
import com.pyding.trove.mc.TrapDoorBlock;

public record Placed(String name, int meta) {
    private static final int[] STAIRS = {2, 1, 3, 0}, SIDE = {3, 4, 2, 5}, TRAPDOOR = {1, 2, 0, 3};

    public static Placed of(BlockState state) {
        Block block = state.getBlock();
        Flat.Target target = block instanceof Lantern && state.get(Lantern.HANGING, false) ? Flat.block(new Block("hanging_" + block.name)) : Flat.block(block);
        int meta = target.meta();
        Direction facing = state.get(BlockStateProperties.FACING, Direction.NORTH);
        int flat = facing.flatIndex();
        if (block instanceof StairBlock) meta = STAIRS[flat] | (state.get(StairBlock.HALF, Half.BOTTOM) == Half.TOP ? 4 : 0);
        else if (block instanceof SlabBlock) meta |= state.get(SlabBlock.TYPE, SlabType.BOTTOM) == SlabType.TOP ? 8 : 0;
        else if (block instanceof TrapDoorBlock) meta = TRAPDOOR[flat] | (state.get(TrapDoorBlock.OPEN, false) ? 4 : 0);
        else if (block instanceof LadderBlock || block instanceof BarrelBlock) meta = SIDE[flat];
        else if (block.name.endsWith("_glazed_terracotta") && target.name().endsWith("_glazed_terracotta")) meta = flat;
        else if (block instanceof RotatedPillarBlock && meta < 4) meta |= switch (state.get(RotatedPillarBlock.AXIS, Direction.Axis.Y)) {
            case X -> 4;
            case Y -> 0;
            case Z -> 8;
        };
        return new Placed(target.name(), meta);
    }
}
