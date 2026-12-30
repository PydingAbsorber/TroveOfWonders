package com.pyding.trove.mc;

public record Style(TextColor color) {
    public static final Style EMPTY = new Style(null);

    public Style withColor(TextColor color) {
        return new Style(color);
    }

    public Style withColor(ChatFormatting format) {
        return withColor(TextColor.fromRgb(format.rgb));
    }
}
