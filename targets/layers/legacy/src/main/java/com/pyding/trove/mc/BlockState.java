package com.pyding.trove.mc;

import java.util.HashMap;
import java.util.Map;

public final class BlockState {
    private final Block block;
    private final Map<Property<?>, Object> values;

    BlockState(Block block, Map<Property<?>, Object> values) {
        this.block = block;
        this.values = values;
    }

    public Block getBlock() {
        return block;
    }

    public <T> BlockState setValue(Property<T> property, T value) {
        Map<Property<?>, Object> copy = new HashMap<>(values);
        copy.put(property, value);
        return new BlockState(block, copy);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(Property<T> property, T fallback) {
        return (T) values.getOrDefault(property, fallback);
    }

    public boolean hasProperty(Property<?> property) {
        return false;
    }

    public boolean is(Block other) {
        return block == other;
    }

    public boolean isAir() {
        return block == Blocks.AIR;
    }

    public boolean canOcclude() {
        return !isAir() && block.canOcclude();
    }

    public BlockState rotate(Rotation rotation) {
        BlockState out = this;
        Direction facing = get(BlockStateProperties.FACING, null);
        if (facing != null) out = out.setValue(BlockStateProperties.FACING, rotation.rotate(facing));
        Direction.Axis axis = get(RotatedPillarBlock.AXIS, null);
        if (axis != null && axis != Direction.Axis.Y && rotation.ordinal() % 2 == 1) {
            out = out.setValue(RotatedPillarBlock.AXIS, axis == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X);
        }
        return out;
    }

    public BlockState mirror(Mirror mirror) {
        Direction facing = get(BlockStateProperties.FACING, null);
        return facing == Direction.EAST || facing == Direction.WEST ? setValue(BlockStateProperties.FACING, facing.getOpposite()) : this;
    }
}
