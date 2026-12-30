package com.pyding.trove.mc;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;

import java.io.Reader;

public final class GsonHelper {
    public static boolean isArrayNode(JsonObject o, String key) {
        return o.get(key) instanceof JsonArray;
    }

    public static String getAsString(JsonObject o, String key) {
        JsonElement e = o.get(key);
        if (e == null) throw new IllegalArgumentException("Missing " + key);
        return e.getAsString();
    }

    public static int getAsInt(JsonObject o, String key, int fallback) {
        return o.has(key) ? o.get(key).getAsInt() : fallback;
    }

    public static float getAsFloat(JsonObject o, String key, float fallback) {
        return o.has(key) ? o.get(key).getAsFloat() : fallback;
    }

    public static boolean getAsBoolean(JsonObject o, String key, boolean fallback) {
        return o.has(key) ? o.get(key).getAsBoolean() : fallback;
    }

    public static JsonArray getAsJsonArray(JsonObject o, String key, JsonArray fallback) {
        return o.has(key) ? o.get(key).getAsJsonArray() : fallback;
    }

    public static JsonObject getAsJsonObject(JsonObject o, String key, JsonObject fallback) {
        return o.has(key) ? o.get(key).getAsJsonObject() : fallback;
    }

    public static JsonObject parse(Reader reader, boolean lenient) {
        JsonReader json = new JsonReader(reader);
        json.setLenient(lenient);
        return new JsonParser().parse(json).getAsJsonObject();
    }

    private GsonHelper() {}
}
