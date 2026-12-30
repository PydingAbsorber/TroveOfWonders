package com.pyding.trove.mc;

import com.pyding.trove.old.V;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TranslatableComponent extends MutableComponent {
    private static final Pattern ARGUMENT = Pattern.compile("%(?:(\\d+)\\$)?([s%])");
    public final String key;
    public final Object[] args;

    public TranslatableComponent(String key, Object... args) {
        this.key = key;
        this.args = args;
    }

    @Override
    protected void own(Style style, List<Part> out) {
        String text = V.translate(key);
        Matcher m = ARGUMENT.matcher(text);
        int at = 0, next = 0;
        while (m.find()) {
            if (m.start() > at) out.add(new Part(text.substring(at, m.start()), style));
            at = m.end();
            if (m.group(2).equals("%")) {
                out.add(new Part("%", style));
                continue;
            }
            int index = m.group(1) == null ? next++ : Integer.parseInt(m.group(1)) - 1;
            Object value = index < args.length ? args[index] : "";
            if (value instanceof Component part) part.collect(style, out);
            else out.add(new Part(String.valueOf(value), style));
        }
        if (at < text.length()) out.add(new Part(text.substring(at), style));
    }
}
