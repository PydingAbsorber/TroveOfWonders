package com.pyding.trove.mc;

public enum ChatFormatting {
    GOLD(0xFFAA00), GRAY(0xAAAAAA), DARK_GRAY(0x555555), DARK_AQUA(0x00AAAA), RED(0xFF5555), YELLOW(0xFFFF55), WHITE(0xFFFFFF);

    public final int rgb;

    ChatFormatting(int rgb) {
        this.rgb = rgb;
    }
}
