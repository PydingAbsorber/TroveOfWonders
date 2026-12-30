package com.pyding.trove.mc;

import java.util.List;

public class TextComponent extends MutableComponent {
    private final String text;

    public TextComponent(String text) {
        this.text = text;
    }

    @Override
    protected void own(Style style, List<Part> out) {
        if (!text.isEmpty()) out.add(new Part(text, style));
    }
}
