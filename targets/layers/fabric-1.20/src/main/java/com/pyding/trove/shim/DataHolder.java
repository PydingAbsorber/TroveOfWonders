package com.pyding.trove.shim;

import net.minecraft.nbt.CompoundTag;

public interface DataHolder {
    CompoundTag trove$data();

    boolean trove$hasData();
}
