package com.pyding.trove.mc;

import java.util.ArrayList;
import java.util.List;

public interface FormattedText {
    record Part(String text, Style style) {}

    void collect(Style parent, List<Part> out);

    default List<Part> parts() {
        List<Part> out = new ArrayList<>();
        collect(Style.EMPTY, out);
        return out;
    }

    default String getString() {
        StringBuilder text = new StringBuilder();
        for (Part part : parts()) text.append(part.text());
        return text.toString();
    }

    record Line(List<Part> line) implements FormattedText {
        @Override
        public void collect(Style parent, List<Part> out) {
            out.addAll(line);
        }
    }
}
