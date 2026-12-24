package com.pyding.trove.client.render;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.pyding.trove.ChestType;
import com.pyding.trove.TroveOfWonders;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class ChestAnimations extends SimpleJsonResourceReloadListener {
    private record Channel(float[] times, float[][] values, boolean[] smooth) {
        void sample(float time, float[] out) {
            int last = times.length - 1;
            int next = 0;
            while (next <= last && times[next] <= time) next++;
            if (next == 0 || next > last) {
                System.arraycopy(values[next == 0 ? 0 : last], 0, out, 0, 3);
                return;
            }
            int prev = next - 1;
            float t = (time - times[prev]) / (times[next] - times[prev]);
            float[] a = values[prev], b = values[next];
            if (smooth[prev] || smooth[next]) {
                float[] before = values[Math.max(0, prev - 1)], after = values[Math.min(last, next + 1)];
                for (int i = 0; i < 3; i++) out[i] = Mth.catmullrom(t, before[i], a[i], b[i], after[i]);
            } else {
                for (int i = 0; i < 3; i++) out[i] = Mth.lerp(t, a[i], b[i]);
            }
        }
    }

    private record Bone(String name, Channel rotation, Channel position, Channel scale) {}

    public record Clip(float length, boolean loop, List<Bone> bones) {
        public void apply(Function<String, ModelPart> parts, float seconds) {
            float time = loop ? seconds % length : Mth.clamp(seconds, 0, length);
            float[] v = new float[3];
            for (Bone bone : bones) {
                ModelPart part = parts.apply(bone.name);
                if (part == null) continue;
                if (bone.rotation != null) {
                    bone.rotation.sample(time, v);
                    part.xRot += v[0];
                    part.yRot += v[1];
                    part.zRot += v[2];
                }
                if (bone.position != null) {
                    bone.position.sample(time, v);
                    part.x += v[0];
                    part.y += v[1];
                    part.z += v[2];
                }
                if (bone.scale != null) {
                    bone.scale.sample(time, v);
                    part.xScale *= v[0];
                    part.yScale *= v[1];
                    part.zScale *= v[2];
                }
            }
        }
    }

    private static final Clip EMPTY = new Clip(1, true, List.of());
    private static Map<String, Map<String, Clip>> clips = Map.of();

    public ChestAnimations() {
        super(new Gson(), "chest_animations");
    }

    public static Clip get(ChestType type, String name) {
        return clips.getOrDefault(type.getSerializedName(), Map.of()).getOrDefault(name, EMPTY);
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> files, ResourceManager manager, ProfilerFiller profiler) {
        Map<String, Map<String, Clip>> loaded = new HashMap<>();
        files.forEach((id, json) -> {
            Map<String, Clip> chest = new HashMap<>();
            try {
                json.getAsJsonObject().asMap().forEach((name, clip) -> chest.put(name, parse(clip.getAsJsonObject())));
            } catch (RuntimeException e) {
                TroveOfWonders.LOGGER.error("Broken chest animation file {}", id, e);
            }
            loaded.put(id.getPath(), chest);
        });
        clips = loaded;
    }

    private static Clip parse(JsonObject json) {
        List<Bone> bones = new ArrayList<>();
        json.getAsJsonObject("bones").asMap().forEach((name, element) -> {
            JsonObject bone = element.getAsJsonObject();
            bones.add(new Bone(name, channel(bone, "rotation"), channel(bone, "position"), channel(bone, "scale")));
        });
        return new Clip(json.get("length").getAsFloat(), json.get("loop").getAsBoolean(), bones);
    }

    private static Channel channel(JsonObject bone, String key) {
        JsonArray keys = bone.getAsJsonArray(key);
        if (keys == null || keys.isEmpty()) return null;
        int n = keys.size();
        float[] times = new float[n];
        float[][] values = new float[n][3];
        boolean[] smooth = new boolean[n];
        for (int i = 0; i < n; i++) {
            JsonArray k = keys.get(i).getAsJsonArray();
            times[i] = k.get(0).getAsFloat();
            for (int j = 0; j < 3; j++) values[i][j] = k.get(j + 1).getAsFloat();
            smooth[i] = k.get(4).getAsInt() != 0;
        }
        return new Channel(times, values, smooth);
    }
}
