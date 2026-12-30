package com.pyding.trove.mc;

public final class Util {
    public static long getMillis() {
        return System.nanoTime() / 1000000;
    }

    private Util() {}
}
