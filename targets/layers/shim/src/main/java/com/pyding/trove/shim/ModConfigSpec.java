package com.pyding.trove.shim;

import com.pyding.trove.Platform;
import com.pyding.trove.TroveOfWonders;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class ModConfigSpec {
    private interface Parser<T> {
        T parse(String text);
    }

    public static class Value<T> {
        private final String path;
        private final List<String> comment;
        private final Parser<T> parser;
        private T value;

        Value(String path, List<String> comment, T value, Parser<T> parser) {
            this.path = path;
            this.comment = comment;
            this.value = value;
            this.parser = parser;
        }

        public T get() {
            return value;
        }

        public void set(T value) {
            this.value = value;
        }

        private void read(String text) {
            value = parser.parse(text);
        }
    }

    public static final class BooleanValue extends Value<Boolean> {
        BooleanValue(String path, List<String> comment, boolean value) {
            super(path, comment, value, text -> {
                if (!text.equals("true") && !text.equals("false")) throw new IllegalArgumentException(text);
                return text.equals("true");
            });
        }
    }

    public static final class IntValue extends Value<Integer> {
        IntValue(String path, List<String> comment, int value, int min, int max) {
            super(path, comment, value, text -> Math.max(min, Math.min(max, Integer.parseInt(text))));
        }
    }

    public static final class DoubleValue extends Value<Double> {
        DoubleValue(String path, List<String> comment, double value, double min, double max) {
            super(path, comment, value, text -> Math.max(min, Math.min(max, Double.parseDouble(text))));
        }
    }

    public static final class Builder {
        private final List<Value<?>> values = new ArrayList<>();
        private final Map<String, List<String>> sections = new HashMap<>();
        private List<String> comment = new ArrayList<>();
        private String section = "";

        public Builder comment(String... lines) {
            comment.addAll(List.of(lines));
            return this;
        }

        private List<String> takeComment() {
            List<String> taken = comment;
            comment = new ArrayList<>();
            return taken;
        }

        public Builder push(String name) {
            section = name + ".";
            sections.put(name, takeComment());
            return this;
        }

        public Builder pop() {
            section = "";
            return this;
        }

        private <V extends Value<?>> V add(V value) {
            values.add(value);
            return value;
        }

        public BooleanValue define(String name, boolean value) {
            return add(new BooleanValue(section + name, takeComment(), value));
        }

        public IntValue defineInRange(String name, int value, int min, int max) {
            List<String> lines = takeComment();
            lines.add("Default: " + value + ", range: " + min + " ~ " + max);
            return add(new IntValue(section + name, lines, value, min, max));
        }

        public DoubleValue defineInRange(String name, double value, double min, double max) {
            List<String> lines = takeComment();
            lines.add("Default: " + value + ", range: " + min + " ~ " + max);
            return add(new DoubleValue(section + name, lines, value, min, max));
        }

        public ModConfigSpec build() {
            return new ModConfigSpec(values, sections);
        }
    }

    private final List<Value<?>> values;
    private final Map<String, List<String>> sections;

    private ModConfigSpec(List<Value<?>> values, Map<String, List<String>> sections) {
        this.values = values;
        this.sections = sections;
    }

    private static Path file() {
        return Platform.configDir().resolve(TroveOfWonders.MODID).resolve("common.toml");
    }

    public void load() {
        if (Files.exists(file())) {
            try {
                Map<String, String> found = new HashMap<>();
                String section = "";
                for (String raw : Files.readAllLines(file(), StandardCharsets.UTF_8)) {
                    String line = raw.split("#", 2)[0].trim();
                    if (line.startsWith("[") && line.endsWith("]")) section = line.substring(1, line.length() - 1).trim() + ".";
                    else if (line.contains("=")) found.put(section + line.split("=", 2)[0].trim(), line.split("=", 2)[1].trim());
                }
                for (Value<?> value : values) {
                    String text = found.get(value.path);
                    if (text == null) continue;
                    try {
                        value.read(text);
                    } catch (IllegalArgumentException e) {
                        TroveOfWonders.LOGGER.warn("Bad value {} = {} in {}, using the default", value.path, text, file());
                    }
                }
            } catch (IOException e) {
                TroveOfWonders.LOGGER.error("Cannot read {}, using the defaults", file(), e);
                return;
            }
        }
        save();
    }

    public void save() {
        StringBuilder out = new StringBuilder();
        String section = "";
        for (Value<?> value : values) {
            int dot = value.path.lastIndexOf('.');
            String at = dot < 0 ? "" : value.path.substring(0, dot);
            if (!at.equals(section)) {
                section = at;
                out.append('\n');
                for (String line : sections.get(at)) out.append("# ").append(line).append('\n');
                out.append('[').append(at).append("]\n");
            }
            for (String line : value.comment) out.append("# ").append(line).append('\n');
            out.append(value.path.substring(dot + 1)).append(" = ").append(value.value).append('\n');
        }
        try {
            Files.createDirectories(file().getParent());
            Files.write(file(), out.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            TroveOfWonders.LOGGER.error("Cannot write {}", file(), e);
        }
    }
}
