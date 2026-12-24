package com.pyding.trove.item;

import com.pyding.trove.ChestType;
import net.minecraft.world.item.Item;

public class TroveKeyItem extends Item {
    public final ChestType type;

    public TroveKeyItem(ChestType type, Properties properties) {
        super(properties);
        this.type = type;
    }
}
