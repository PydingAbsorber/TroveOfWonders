package com.pyding.trove.mc;

public record TextColor(int rgb) {
    public static TextColor fromRgb(int rgb) {
        return new TextColor(rgb & 0xFFFFFF);
    }
}
