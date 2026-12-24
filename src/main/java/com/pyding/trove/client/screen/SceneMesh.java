package com.pyding.trove.client.screen;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.pyding.trove.TroveOfWonders;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.InventoryMenu;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

final class SceneMesh {
    static final String WHITE = "tycoon/white";

    private static final int COIN_SIDES = 16;
    private static final float[][] CORNERS = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};

    final Matrix4f pose = new Matrix4f();
    private final BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
    private final Function<ResourceLocation, TextureAtlasSprite> atlas = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS);
    private final Map<String, TextureAtlasSprite> sprites = new HashMap<>();
    private final Vector3f point = new Vector3f();
    private final Vector3f normal = new Vector3f();
    private final Vector3f right = new Vector3f(1, 0, 0);
    private final Vector3f up = new Vector3f(0, 1, 0);
    private final float whiteU = sprite(WHITE).getU(0.5F);
    private final float whiteV = sprite(WHITE).getV(0.5F);

    private TextureAtlasSprite sprite(String name) {
        return sprites.computeIfAbsent(name, n -> atlas.apply(n.startsWith("tycoon/") ? TroveOfWonders.id("block/" + n) : ResourceLocation.withDefaultNamespace("block/" + n)));
    }

    @Nullable
    MeshData build() {
        return buffer.build();
    }

    void draw() {
        MeshData mesh = buffer.build();
        if (mesh != null) BufferUploader.drawWithShader(mesh);
    }

    private void vertex(float x, float y, float z, float u, float v, int argb) {
        pose.transformPosition(x, y, z, point);
        buffer.addVertex(point.x, point.y, point.z).setUv(u, v).setColor(argb);
    }

    private void plain(float x, float y, float z, int argb) {
        vertex(x, y, z, whiteU, whiteV, argb);
    }

    private void lit(float x, float y, float z, float u, float v, int rgb, float shade) {
        pose.transformPosition(x, y, z, point);
        float light = shade * Mth.lerp(Mth.clamp(point.y / 2, 0, 1), 0.72F, 1);
        int r = (int) Math.min(255, (rgb >> 16 & 255) * light), g = (int) Math.min(255, (rgb >> 8 & 255) * light), b = (int) Math.min(255, (rgb & 255) * light);
        buffer.addVertex(point.x, point.y, point.z).setUv(u, v).setColor(0xFF000000 | r << 16 | g << 8 | b);
    }

    private float shade(float nx, float ny, float nz) {
        pose.transformDirection(nx, ny, nz, normal).normalize();
        return Mth.clamp(0.72F + 0.28F * normal.y + 0.16F * normal.z - 0.06F * Math.abs(normal.x), 0.42F, 1);
    }

    private void tiled(float x, float y, float z, float ux, float uz, float width, float vy, float vz, float height, String texture, int rgb, float shade, float texel) {
        TextureAtlasSprite sprite = sprite(texture);
        for (float a = 0; a < width - 0.001F; a += texel) {
            float a1 = Math.min(width, a + texel), u0 = sprite.getU(0), u1 = sprite.getU((a1 - a) / texel);
            for (float b = 0; b < height - 0.001F; b += texel) {
                float b1 = Math.min(height, b + texel), v0 = sprite.getV(0), v1 = sprite.getV((b1 - b) / texel);
                lit(x + ux * a, y + vy * b, z + uz * a + vz * b, u0, v0, rgb, shade);
                lit(x + ux * a, y + vy * b1, z + uz * a + vz * b1, u0, v1, rgb, shade);
                lit(x + ux * a1, y + vy * b1, z + uz * a1 + vz * b1, u1, v1, rgb, shade);
                lit(x + ux * a1, y + vy * b, z + uz * a1 + vz * b, u1, v0, rgb, shade);
            }
        }
    }

    void floor(float x0, float z0, float x1, float z1, float y, String texture, int rgb, float texel) {
        tiled(x0, y, z0, 1, 0, x1 - x0, 0, 1, z1 - z0, texture, rgb, shade(0, 1, 0), texel);
    }

    void front(float x0, float y0, float x1, float y1, float z, String texture, int rgb) {
        TextureAtlasSprite s = sprite(texture);
        lit(x0, y1, z, s.getU(0), s.getV(0), rgb, 1);
        lit(x0, y0, z, s.getU(0), s.getV(1), rgb, 1);
        lit(x1, y0, z, s.getU(1), s.getV(1), rgb, 1);
        lit(x1, y1, z, s.getU(1), s.getV(0), rgb, 1);
    }

    void box(float x0, float y0, float z0, float x1, float y1, float z1, String top, String side, int rgb, float texel) {
        float w = x1 - x0, h = y1 - y0, d = z1 - z0;
        tiled(x0, y1, z0, 1, 0, w, 0, 1, d, top, rgb, shade(0, 1, 0), texel);
        tiled(x0, y1, z1, 1, 0, w, -1, 0, h, side, rgb, shade(0, 0, 1), texel);
        tiled(x1, y1, z0, -1, 0, w, -1, 0, h, side, rgb, shade(0, 0, -1), texel);
        tiled(x1, y1, z1, 0, -1, d, -1, 0, h, side, rgb, shade(1, 0, 0), texel);
        tiled(x0, y1, z0, 0, 1, d, -1, 0, h, side, rgb, shade(-1, 0, 0), texel);
    }

    void box(float x0, float y0, float z0, float x1, float y1, float z1, String texture, float texel) {
        box(x0, y0, z0, x1, y1, z1, texture, texture, 0xFFFFFF, texel);
    }

    void solid(float x0, float y0, float z0, float x1, float y1, float z1, int rgb) {
        float[] uv = {whiteU, whiteV, whiteU, whiteV};
        faces(x0, y0, z0, x1, y1, z1, rgb, new float[][]{uv, uv, uv, uv, uv, uv});
    }

    void faces(float x0, float y0, float z0, float x1, float y1, float z1, int rgb, float[][] uv) {
        face(x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, uv[0], rgb, shade(0, 1, 0));
        face(x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, uv[1], rgb, shade(0, -1, 0));
        face(x0, y1, z1, x0, y0, z1, x1, y0, z1, x1, y1, z1, uv[2], rgb, shade(0, 0, 1));
        face(x1, y1, z0, x1, y0, z0, x0, y0, z0, x0, y1, z0, uv[3], rgb, shade(0, 0, -1));
        face(x1, y1, z1, x1, y0, z1, x1, y0, z0, x1, y1, z0, uv[4], rgb, shade(1, 0, 0));
        face(x0, y1, z0, x0, y0, z0, x0, y0, z1, x0, y1, z1, uv[5], rgb, shade(-1, 0, 0));
    }

    private void face(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz,
                      float[] uv, int rgb, float shade) {
        lit(ax, ay, az, uv[0], uv[1], rgb, shade);
        lit(bx, by, bz, uv[0], uv[3], rgb, shade);
        lit(cx, cy, cz, uv[2], uv[3], rgb, shade);
        lit(dx, dy, dz, uv[2], uv[1], rgb, shade);
    }

    void coin(float radius, float height, int rgb) {
        TextureAtlasSprite face = sprite("tycoon/coin"), edge = sprite("tycoon/coin_edge");
        float top = shade(0, 1, 0);
        for (int i = 0; i < COIN_SIDES; i++) {
            float a = Mth.TWO_PI * i / COIN_SIDES, b = Mth.TWO_PI * (i + 1) / COIN_SIDES;
            float ax = Mth.cos(a), az = Mth.sin(a), bx = Mth.cos(b), bz = Mth.sin(b);
            float u0 = edge.getU(i % 2 * 0.5F), u1 = edge.getU(i % 2 * 0.5F + 0.5F);
            lit(ax * radius, 0, az * radius, u0, edge.getV(1), rgb, shade(ax, 0, az));
            lit(ax * radius, height, az * radius, u0, edge.getV(0), rgb, shade(ax, 0, az));
            lit(bx * radius, height, bz * radius, u1, edge.getV(0), rgb, shade(bx, 0, bz));
            lit(bx * radius, 0, bz * radius, u1, edge.getV(1), rgb, shade(bx, 0, bz));
            for (float y : new float[]{height, 0}) {
                lit(0, y, 0, face.getU(0.5F), face.getV(0.5F), rgb, top);
                lit(ax * radius, y, az * radius, face.getU(0.5F + ax * 0.49F), face.getV(0.5F + az * 0.49F), rgb, top);
                lit(bx * radius, y, bz * radius, face.getU(0.5F + bx * 0.49F), face.getV(0.5F + bz * 0.49F), rgb, top);
                lit(0, y, 0, face.getU(0.5F), face.getV(0.5F), rgb, top);
            }
        }
    }

    void frame(float cx, float cz, float y, float inner, float outer, int innerColor, int outerColor) {
        for (int i = 0; i < 4; i++) {
            float[] a = CORNERS[i], b = CORNERS[(i + 1) % 4];
            plain(cx + a[0] * outer, y, cz + a[1] * outer, outerColor);
            plain(cx + a[0] * inner, y, cz + a[1] * inner, innerColor);
            plain(cx + b[0] * inner, y, cz + b[1] * inner, innerColor);
            plain(cx + b[0] * outer, y, cz + b[1] * outer, outerColor);
        }
    }

    void column(float cx, float cz, float y, float radius, float height, int argb) {
        int clear = argb & 0xFFFFFF;
        for (int i = 0; i < 4; i++) {
            float[] a = CORNERS[i], b = CORNERS[(i + 1) % 4];
            plain(cx + a[0] * radius, y, cz + a[1] * radius, argb);
            plain(cx + b[0] * radius, y, cz + b[1] * radius, argb);
            plain(cx + b[0] * radius, y + height, cz + b[1] * radius, clear);
            plain(cx + a[0] * radius, y + height, cz + a[1] * radius, clear);
        }
    }

    void disc(float cx, float y, float cz, float radius, int argb) {
        int clear = argb & 0xFFFFFF;
        for (int i = 0; i < 12; i++) {
            float a = Mth.TWO_PI * i / 12, b = Mth.TWO_PI * (i + 1) / 12;
            plain(cx, y, cz, argb);
            plain(cx + Mth.cos(a) * radius, y, cz + Mth.sin(a) * radius, clear);
            plain(cx + Mth.cos(b) * radius, y, cz + Mth.sin(b) * radius, clear);
            plain(cx, y, cz, argb);
        }
    }

    void ring(float cx, float y, float cz, float radius, float width, int argb) {
        int clear = argb & 0xFFFFFF;
        float inner = Math.max(0, radius - width);
        for (int i = 0; i < 28; i++) {
            float a = Mth.TWO_PI * i / 28, b = Mth.TWO_PI * (i + 1) / 28;
            float ca = Mth.cos(a), sa = Mth.sin(a), cb = Mth.cos(b), sb = Mth.sin(b);
            plain(cx + ca * inner, y, cz + sa * inner, clear);
            plain(cx + ca * radius, y, cz + sa * radius, argb);
            plain(cx + cb * radius, y, cz + sb * radius, argb);
            plain(cx + cb * inner, y, cz + sb * inner, clear);
        }
    }

    void sprite(float x, float y, float z, float size, float pitch, int argb) {
        float half = size / 2, up = half * Mth.cos(pitch), back = half * Mth.sin(pitch);
        vertex(x - half, y + up, z - back, 0, 0, argb);
        vertex(x - half, y - up, z + back, 0, 1, argb);
        vertex(x + half, y - up, z + back, 1, 1, argb);
        vertex(x + half, y + up, z - back, 1, 0, argb);
    }

    SceneMesh facing(Matrix4f view) {
        right.set(view.m00(), view.m10(), view.m20());
        up.set(view.m01(), view.m11(), view.m21());
        return this;
    }

    void billboard(float x, float y, float z, float size, int argb) {
        float h = size / 2, rx = right.x * h, ry = right.y * h, rz = right.z * h, ux = up.x * h, uy = up.y * h, uz = up.z * h;
        vertex(x - rx + ux, y - ry + uy, z - rz + uz, 0, 0, argb);
        vertex(x - rx - ux, y - ry - uy, z - rz - uz, 0, 1, argb);
        vertex(x + rx - ux, y + ry - uy, z + rz - uz, 1, 1, argb);
        vertex(x + rx + ux, y + ry + uy, z + rz + uz, 1, 0, argb);
    }

    void ribbon(Vector3f a, Vector3f b, int near, Vector3f c, Vector3f d, int far) {
        plain(a.x, a.y, a.z, near & 0xFFFFFF);
        plain(b.x, b.y, b.z, near);
        plain(d.x, d.y, d.z, far);
        plain(c.x, c.y, c.z, far & 0xFFFFFF);
    }

    void band(float radius, float y0, int low, float y1, int high) {
        for (int i = 0; i < 24; i++) {
            float a = Mth.TWO_PI * i / 24, b = Mth.TWO_PI * (i + 1) / 24;
            float ax = Mth.sin(a) * radius, az = Mth.cos(a) * radius, bx = Mth.sin(b) * radius, bz = Mth.cos(b) * radius;
            plain(ax, y0, az, low);
            plain(bx, y0, bz, low);
            plain(bx, y1, bz, high);
            plain(ax, y1, az, high);
        }
    }

    void wedge(float angle, float half, float inner, float outer, float y0, float y1, String top, String side, int rgb) {
        float ax = Mth.sin(angle - half), az = Mth.cos(angle - half), bx = Mth.sin(angle + half), bz = Mth.cos(angle + half);
        TextureAtlasSprite wall = sprite(side), cover = sprite(top);
        float shade = shade(-Mth.sin(angle), 0, -Mth.cos(angle));
        for (float y = y1; y > y0 + 0.001F; y -= 1) {
            float bottom = Math.max(y0, y - 1), v = wall.getV(y - bottom);
            lit(ax * inner, y, az * inner, wall.getU(0), wall.getV(0), rgb, shade);
            lit(ax * inner, bottom, az * inner, wall.getU(0), v, rgb, shade);
            lit(bx * inner, bottom, bz * inner, wall.getU(1), v, rgb, shade);
            lit(bx * inner, y, bz * inner, wall.getU(1), wall.getV(0), rgb, shade);
        }
        if (outer <= inner) return;
        float light = shade(0, 1, 0), v = cover.getV(Math.min(1, outer - inner));
        lit(ax * inner, y1, az * inner, cover.getU(0), v, rgb, light);
        lit(bx * inner, y1, bz * inner, cover.getU(1), v, rgb, light);
        lit(bx * outer, y1, bz * outer, cover.getU(1), cover.getV(0), rgb, light);
        lit(ax * outer, y1, az * outer, cover.getU(0), cover.getV(0), rgb, light);
    }
}
