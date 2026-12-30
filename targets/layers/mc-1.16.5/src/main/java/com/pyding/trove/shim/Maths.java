package com.pyding.trove.shim;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

public final class Maths {
    public static final float PI = (float) Math.PI, TWO_PI = PI * 2, HALF_PI = PI / 2, DEG_TO_RAD = PI / 180, RAD_TO_DEG = 180 / PI;

    public static float catmullrom(float t, float a, float b, float c, float d) {
        return 0.5F * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t * t * t);
    }

    public static int positiveCeilDiv(int a, int b) {
        return -Math.floorDiv(-a, b);
    }

    public static double horizontal(Vec3 v) {
        return v.x * v.x + v.z * v.z;
    }

    public static JsonObject copy(JsonObject json) {
        return new JsonParser().parse(json.toString()).getAsJsonObject();
    }

    public static void unlimited(ItemEntity item) {
        CompoundTag tag = new CompoundTag();
        item.addAdditionalSaveData(tag);
        tag.putShort("Age", (short) -32768);
        item.readAdditionalSaveData(tag);
    }

    public static <E extends Enum<E> & StringRepresentable> Codec<E> codec(Supplier<E[]> values) {
        return Codec.STRING.comapFlatMap(name -> {
            for (E value : values.get()) if (value.getSerializedName().equals(name)) return DataResult.success(value);
            return DataResult.error("Unknown value " + name);
        }, StringRepresentable::getSerializedName);
    }

    public static void shuffle(List<?> list, Random random) {
        for (int i = list.size(); i > 1; i--) Collections.swap(list, random.nextInt(i), i - 1);
    }

    private Maths() {}
}
