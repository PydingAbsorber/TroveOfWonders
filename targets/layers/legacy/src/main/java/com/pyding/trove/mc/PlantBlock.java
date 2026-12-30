package com.pyding.trove.mc;

public class PlantBlock extends Block {
    public PlantBlock(String name) {
        super(name);
    }

    @Override
    boolean canOcclude() {
        return false;
    }
}
