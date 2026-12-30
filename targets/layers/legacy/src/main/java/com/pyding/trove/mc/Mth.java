package com.pyding.trove.mc;

public final class Mth {
    public static float sin(float a) {
        return (float) Math.sin(a);
    }

    public static float cos(float a) {
        return (float) Math.cos(a);
    }

    public static float sqrt(float a) {
        return (float) Math.sqrt(a);
    }

    public static double atan2(double y, double x) {
        return Math.atan2(y, x);
    }

    public static float square(float a) {
        return a * a;
    }

    public static float lerp(float t, float a, float b) {
        return a + t * (b - a);
    }

    public static double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }

    public static float clamp(float v, float min, float max) {
        return v < min ? min : Math.min(v, max);
    }

    public static double clamp(double v, double min, double max) {
        return v < min ? min : Math.min(v, max);
    }

    public static int clamp(int v, int min, int max) {
        return v < min ? min : Math.min(v, max);
    }

    public static int floor(double v) {
        return (int) Math.floor(v);
    }

    public static int ceil(double v) {
        return (int) Math.ceil(v);
    }

    public static float frac(float v) {
        return v - floor(v);
    }

    public static float positiveModulo(float a, float b) {
        return (a % b + b) % b;
    }

    public static float wrapDegrees(float a) {
        float r = a % 360;
        return r >= 180 ? r - 360 : r < -180 ? r + 360 : r;
    }

    public static int hsvToRgb(float h, float s, float v) {
        return java.awt.Color.HSBtoRGB(h, s, v) & 0xFFFFFF;
    }

    public static long getSeed(BlockPos pos) {
        long l = (long) (pos.getX() * 3129871) ^ (long) pos.getZ() * 116129781L ^ pos.getY();
        l = l * l * 42317861L + l * 11L;
        return l >> 16;
    }

    private Mth() {}
}
