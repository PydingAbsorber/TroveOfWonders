package com.pyding.trove.loot;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;

public enum LootRarity {
    COMMON("common", 0xFFFFFF),
    RARE("rare", 0x4AA3FF),
    EPIC("epic", 0xB45CFF),
    LEGENDARY("legendary", 0xFFC02E);

    public static final StreamCodec<ByteBuf, LootRarity> STREAM_CODEC = ByteBufCodecs.idMapper(
            ByIdMap.continuous(LootRarity::ordinal, values(), ByIdMap.OutOfBoundsStrategy.CLAMP), LootRarity::ordinal);

    public final String key;
    public final int color;

    LootRarity(String key, int color) {
        this.key = key;
        this.color = color;
    }

    public Component displayName() {
        return Component.translatable("rarity.trove_of_wonders." + key).withColor(color);
    }
}
