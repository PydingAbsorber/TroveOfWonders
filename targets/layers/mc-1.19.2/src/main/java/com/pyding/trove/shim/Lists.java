package com.pyding.trove.shim;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Lists {
    public static <T> T last(List<T> list) {
        return list.get(list.size() - 1);
    }

    public static Map<String, JsonElement> map(JsonObject json) {
        Map<String, JsonElement> map = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : json.entrySet()) map.put(entry.getKey(), entry.getValue());
        return map;
    }

    public static ItemStack copy(ItemStack stack, int count) {
        ItemStack copy = stack.copy();
        copy.setCount(count);
        return copy;
    }

    private Lists() {}
}
