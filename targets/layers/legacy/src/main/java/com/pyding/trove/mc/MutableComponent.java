package com.pyding.trove.mc;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

public abstract class MutableComponent implements Component {
    private Style style = Style.EMPTY;
    private final List<Component> next = new ArrayList<>();

    protected abstract void own(Style style, List<Part> out);

    @Override
    public void collect(Style parent, List<Part> out) {
        Style mine = style.color() == null ? parent : style;
        own(mine, out);
        for (Component part : next) part.collect(mine, out);
    }

    @Override
    public MutableComponent copy() {
        return new TextComponent("").append(this);
    }

    public Style style() {
        return style;
    }

    public MutableComponent withStyle(ChatFormatting format) {
        style = style.withColor(format);
        return this;
    }

    public MutableComponent withStyle(UnaryOperator<Style> change) {
        style = change.apply(style);
        return this;
    }

    public MutableComponent append(Component part) {
        next.add(part);
        return this;
    }

    public MutableComponent append(String text) {
        return append(new TextComponent(text));
    }
}
