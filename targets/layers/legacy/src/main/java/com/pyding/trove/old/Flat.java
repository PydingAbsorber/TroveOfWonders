package com.pyding.trove.old;

import com.pyding.trove.mc.Block;
import com.pyding.trove.mc.ItemStack;
import net.minecraft.item.Item;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public final class Flat {
    private static final String[] COLORS = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};
    private static final Map<String, String> ITEMS = read("items"), BLOCKS = read("blocks");

    public record Target(String name, int meta) {
        static Target parse(String text) {
            int at = text.lastIndexOf(':');
            return at < 0 || !Character.isDigit(text.charAt(at + 1)) ? new Target(text, 0) : new Target(text.substring(0, at), Integer.parseInt(text.substring(at + 1)));
        }
    }

    static Map<String, String> read(String name) {
        Map<String, String> map = new HashMap<>();
        for (String file : new String[]{name, name + "_version"}) {
            try (InputStream in = Flat.class.getResourceAsStream("/trove_legacy/" + file + ".txt")) {
                if (in == null) continue;
                BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
                for (String line = reader.readLine(); line != null; line = reader.readLine()) {
                    int at = line.indexOf('=');
                    if (at < 0) continue;
                    String from = line.substring(0, at).trim(), to = line.substring(at + 1).trim();
                    if (!from.contains("{color}")) {
                        map.put(from, to);
                        continue;
                    }
                    for (int i = 0; i < COLORS.length; i++) map.put(from.replace("{color}", COLORS[i]), to.replace("{index}", String.valueOf(i)).replace("{color}", COLORS[i].equals("light_gray") ? "silver" : COLORS[i]));
                }
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
        }
        return map;
    }

    public static Target block(Block block) {
        return Target.parse(BLOCKS.getOrDefault(block.name, ITEMS.getOrDefault(block.name, block.name)));
    }

    public static Item item(String name) {
        return V.item("minecraft:" + name);
    }

    public static ItemStack stack(String id) {
        boolean vanilla = id.startsWith("minecraft:") || !id.contains(":");
        Target target;
        if (vanilla) {
            String name = id.substring(id.indexOf(':') + 1);
            String renamed = ITEMS.getOrDefault(name, name);
            if (renamed.isEmpty()) return ItemStack.EMPTY;
            target = Target.parse("minecraft:" + renamed);
        } else {
            target = Target.parse(id);
        }
        Item item = V.item(target.name);
        return item == null ? ItemStack.EMPTY : new ItemStack(item, 1, target.meta);
    }

    private Flat() {}
}
