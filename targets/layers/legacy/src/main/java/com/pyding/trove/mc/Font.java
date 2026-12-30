package com.pyding.trove.mc;

import com.pyding.trove.old.VC;

import java.util.ArrayList;
import java.util.List;

public final class Font {
    public final class Splitter {
        public List<FormattedText> splitLines(FormattedText text, int width, Style style) {
            List<FormattedText> lines = new ArrayList<>();
            List<FormattedText.Part> line = new ArrayList<>();
            int used = 0;
            for (FormattedText.Part part : text.parts()) {
                StringBuilder run = new StringBuilder();
                for (String word : part.text().split("(?<= )|(?<=\\p{IsHan})|(?<=\\p{InHiragana})|(?<=\\p{InKatakana})")) {
                    int size = width(word), solid = width(word.stripTrailing());
                    if (used + solid > width && used > 0) {
                        if (!run.isEmpty()) line.add(new FormattedText.Part(run.toString(), part.style()));
                        lines.add(new FormattedText.Line(line));
                        line = new ArrayList<>();
                        run.setLength(0);
                        used = 0;
                    }
                    run.append(word);
                    used += size;
                }
                if (!run.isEmpty()) line.add(new FormattedText.Part(run.toString(), part.style()));
            }
            if (!line.isEmpty()) lines.add(new FormattedText.Line(line));
            return lines;
        }
    }

    private final Splitter splitter = new Splitter();

    public Splitter getSplitter() {
        return splitter;
    }

    public int width(String text) {
        return VC.font().getStringWidth(text);
    }

    public int width(FormattedText text) {
        int width = 0;
        for (FormattedText.Part part : text.parts()) width += width(part.text());
        return width;
    }

    public String plainSubstrByWidth(String text, int width) {
        return VC.font().trimStringToWidth(text, width);
    }

    public void draw(FormattedText text, float x, float y, int argb, boolean shadow) {
        for (FormattedText.Part part : text.parts()) {
            TextColor color = part.style().color();
            VC.text(part.text(), x, y, color == null ? argb : argb & 0xFF000000 | color.rgb(), shadow);
            x += width(part.text());
        }
    }
}
