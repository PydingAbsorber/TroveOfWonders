package com.pyding.trove.shim;

import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.mc.StringReader;
import com.pyding.trove.old.Flat;
import com.pyding.trove.old.V;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class ItemParser {
    private static final Pattern LEVEL = Pattern.compile("\"([a-z0-9_.:/-]+)\"\\s*:\\s*(\\d+)");
    private static final Pattern POTION = Pattern.compile("potion_contents=\\{.*?potion:\\s*\"([a-z0-9_.:/-]+)\"");

    public record ItemResult(ItemStack stack) {}

    public ItemParser(Object registries) {}

    public static String id(String text) {
        int components = text.indexOf('['), tag = text.indexOf('{');
        int end = components < 0 ? tag : tag < 0 ? components : Math.min(components, tag);
        return end < 0 ? text : text.substring(0, end);
    }

    public ItemResult parse(StringReader reader) {
        String text = reader.getString(), id = id(text);
        ItemStack stack = Flat.stack(id);
        if (stack.isEmpty() || id.length() == text.length()) return new ItemResult(stack);
        String extra = text.substring(id.length());
        if (extra.startsWith("{")) {
            stack.raw().setTagCompound(V.parseTag(extra));
            return new ItemResult(stack);
        }
        Matcher potion = POTION.matcher(extra);
        if (potion.find()) {
            V.potion(stack, potion.group(1));
            return new ItemResult(stack);
        }
        if (!extra.contains("enchantments=")) throw new IllegalArgumentException("components are not supported in this version, use {nbt} instead");
        Matcher level = LEVEL.matcher(extra);
        boolean any = false;
        while (level.find()) any |= V.enchant(stack, level.group(1), Integer.parseInt(level.group(2)));
        return new ItemResult(any ? stack : ItemStack.EMPTY);
    }
}
