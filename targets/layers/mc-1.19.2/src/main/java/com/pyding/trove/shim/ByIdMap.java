package com.pyding.trove.shim;

import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

public final class ByIdMap {
    public enum OutOfBoundsStrategy {
        CLAMP
    }

    public static <T> IntFunction<T> continuous(ToIntFunction<T> id, T[] values, OutOfBoundsStrategy strategy) {
        return i -> values[Math.max(0, Math.min(values.length - 1, i))];
    }

    private ByIdMap() {}
}
