package com.pyding.trove.mc;

import java.util.function.Supplier;

public class Block {
    public final String name;
    private final BlockState state;

    public Block(String name) {
        this.name = name;
        this.state = new BlockState(this, java.util.Map.of());
    }

    public BlockState defaultBlockState() {
        return state;
    }

    boolean canOcclude() {
        return true;
    }
}
