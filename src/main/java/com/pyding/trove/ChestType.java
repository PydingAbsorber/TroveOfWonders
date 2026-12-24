package com.pyding.trove;

import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import io.netty.buffer.ByteBuf;

public enum ChestType implements StringRepresentable {
    DESERT("desert", 0xFFE0B050, 12, 12),
    WATER("water", 0xFF3FC8E0, 30, 22),
    CASINO("casino", 0xFFE04848, 52, 24),
    MAGIC("magic", 0xFFB070FF, 40, 24),
    TYCOON("tycoon", 0xFF50C878, 52, 24),
    WEAPON("weapon", 0xFFE0703A, 48, 28);

    public static final Codec<ChestType> CODEC = StringRepresentable.fromEnum(ChestType::values);
    public static final StreamCodec<ByteBuf, ChestType> STREAM_CODEC = ByteBufCodecs.idMapper(
            ByIdMap.continuous(ChestType::ordinal, values(), ByIdMap.OutOfBoundsStrategy.CLAMP), ChestType::ordinal);

    private final String name;
    public final int color;
    public final int openTicks;
    public final int closeTicks;
    public final TagKey<Item> bulkTag;

    ChestType(String name, int color, int openTicks, int closeTicks) {
        this.name = name;
        this.color = color;
        this.openTicks = openTicks;
        this.closeTicks = closeTicks;
        this.bulkTag = TagKey.create(Registries.ITEM, TroveOfWonders.id("bulk/" + name));
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    public Component displayName() {
        return Component.translatable("block.trove_of_wonders." + name + "_chest");
    }
}
