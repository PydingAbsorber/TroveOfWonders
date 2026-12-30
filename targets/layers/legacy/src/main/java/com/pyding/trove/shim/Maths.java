package com.pyding.trove.shim;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.Collections;
import java.util.List;
import java.util.Random;

public final class Maths {
    public static final float PI = (float) Math.PI, TWO_PI = PI * 2, HALF_PI = PI / 2, DEG_TO_RAD = PI / 180, RAD_TO_DEG = 180 / PI;

    public static float catmullrom(float t, float a, float b, float c, float d) {
        return 0.5F * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t * t * t);
    }

    public static int positiveCeilDiv(int a, int b) {
        return -Math.floorDiv(-a, b);
    }

    public static JsonObject copy(JsonObject json) {
        return new JsonParser().parse(json.toString()).getAsJsonObject();
    }

    public static void shuffle(List<?> list, Random random) {
        for (int i = list.size(); i > 1; i--) Collections.swap(list, random.nextInt(i), i - 1);
    }

    private Maths() {}
}
