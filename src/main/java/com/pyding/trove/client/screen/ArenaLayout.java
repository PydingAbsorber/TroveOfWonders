package com.pyding.trove.client.screen;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;

final class ArenaLayout {
    static final float WALL = ArenaFight.RADIUS + 0.5F, STANDS = 2, TIER = 0.95F, RISE = 0.6F;
    static final float CHEST_Y = 2.75F, CHEST_Z = -9.7F, CHEST_SIZE = 2.6F;
    static final int TIERS = 5;

    private static final int SEGMENTS = 32, BOX = 2;
    private static final float HALF = Mth.PI / SEGMENTS, OUTER = WALL + 0.35F + TIERS * TIER;
    private static final int STONE = 0xF2DDBA, SHADE = 0xD8C09A, GOLD = 0xFFCC50, RED = 0xC02430, DARK_RED = 0x8A1420;

    static final float[] RAVAGERS = {angle(5), angle(13), angle(19), angle(27)};
    static final float RAVAGER_RADIUS = OUTER - 0.95F, RAVAGER_Y = STANDS + RISE * (TIERS - 1);
    static final List<float[]> TORCHES = torches();

    private static float angle(int segment) {
        return Mth.PI + Mth.TWO_PI * segment / SEGMENTS;
    }

    static boolean isSeat(int tier, float angle) {
        if (Math.abs(ArenaFight.turn(angle, Mth.PI)) < HALF * (2 * BOX + 1.8F)) return false;
        for (float ravager : RAVAGERS) if (tier >= 1 && Math.abs(ArenaFight.turn(angle, ravager)) < 0.19F) return false;
        return true;
    }

    private static List<float[]> torches() {
        List<float[]> torches = new ArrayList<>();
        for (int i = 4; i < SEGMENTS; i += 4) torches.add(new float[]{Mth.sin(angle(i)) * (WALL + 0.17F), STANDS + 0.95F, Mth.cos(angle(i)) * (WALL + 0.17F)});
        for (int side = -1; side <= 1; side += 2) torches.add(new float[]{side * 2.25F, CHEST_Y + 0.95F, -8.6F});
        return torches;
    }

    static void build(SceneMesh mesh) {
        mesh.floor(-9, -9, 9, 9, 0, "sand", 0xF4E2BE, 1);
        for (int i = 0; i < SEGMENTS; i++) {
            float angle = angle(i);
            boolean gate = i == 8 || i == 24 || i == 16;
            mesh.wedge(angle, HALF, WALL, WALL + 0.35F, 0, STANDS, "sandstone_top", i % 2 == 0 ? "cut_sandstone" : "sandstone", gate ? SHADE : STONE);
            mesh.wedge(angle, HALF, WALL - 0.06F, WALL + 0.4F, STANDS, STANDS + 0.22F, "sandstone_top", "chiseled_sandstone", STONE);
            for (int tier = 0; tier < TIERS; tier++) {
                float inner = WALL + 0.35F + TIER * tier;
                mesh.wedge(angle, HALF, inner, inner + TIER, STANDS + RISE * (tier - 1), STANDS + RISE * tier, "sandstone_top", "sandstone", tier % 2 == 0 ? STONE : SHADE);
            }
            float top = STANDS + RISE * TIERS;
            mesh.wedge(angle, HALF, OUTER, OUTER + 1, top - RISE, top, "sandstone_top", "sandstone", STONE);
            mesh.wedge(angle, HALF, OUTER + 1, OUTER + 1.2F, top, top + 2.6F, "sandstone_top", i % 2 == 0 ? "red_wool" : "sandstone", i % 2 == 0 ? 0xC8A8A0 : 0x9A8468);
            mesh.wedge(angle, HALF, OUTER + 0.2F, OUTER + 1.3F, top + 2.6F, top + 3.2F, "sandstone_top", "chiseled_sandstone", STONE);
            if (i % 2 == 0) mesh.wedge(angle, HALF * 0.55F, OUTER + 0.2F, OUTER + 1.3F, top + 3.2F, top + 3.75F, "sandstone_top", "cut_sandstone", STONE);
            mesh.pose.rotationY(angle);
            float r = OUTER + 0.45F;
            mesh.box(-0.2F, top, r - 0.2F, 0.2F, top + 2.6F, r + 0.2F, "quartz_pillar_top", "quartz_pillar", 0xFFF4E0, 1);
            mesh.box(-0.3F, top, r - 0.3F, 0.3F, top + 0.2F, r + 0.3F, "quartz_block_bottom", 1);
            if (gate) gate(mesh);
            else if (i % 4 == 2) banner(mesh);
            else spikes(mesh);
            if (i % 4 == 0 && i > 0) {
                mesh.solid(-0.06F, STANDS + 0.2F, WALL + 0.11F, 0.06F, STANDS + 0.75F, WALL + 0.23F, 0x4A3424);
                mesh.solid(-0.14F, STANDS + 0.75F, WALL + 0.03F, 0.14F, STANDS + 0.88F, WALL + 0.31F, 0x6A6660);
            }
            mesh.pose.identity();
        }
        for (float ravager : RAVAGERS) {
            mesh.pose.rotationY(ravager);
            mesh.box(-1.05F, STANDS + RISE, OUTER - TIER * 2, 1.05F, RAVAGER_Y + 0.01F, OUTER, "stripped_dark_oak_log", "dark_oak_planks", 0xFFFFFF, 1);
            mesh.solid(-1.05F, RAVAGER_Y - 0.12F, OUTER - TIER * 2 - 0.03F, 1.05F, RAVAGER_Y + 0.02F, OUTER - TIER * 2, GOLD);
        }
        mesh.pose.identity();
        imperialBox(mesh);
        props(mesh);
    }

    private static void gate(SceneMesh mesh) {
        float z = WALL - 0.03F;
        mesh.solid(-0.62F, 0, z - 0.03F, 0.62F, 1.62F, z, 0x1C140E);
        mesh.box(-0.8F, 0, z - 0.2F, -0.58F, 1.75F, z + 0.1F, "polished_andesite", 1);
        mesh.box(0.58F, 0, z - 0.2F, 0.8F, 1.75F, z + 0.1F, "polished_andesite", 1);
        mesh.box(-0.8F, 1.55F, z - 0.2F, 0.8F, 1.8F, z + 0.1F, "polished_andesite", 1);
        for (int i = -2; i <= 2; i++) mesh.solid(i * 0.24F - 0.03F, 0, z - 0.09F, i * 0.24F + 0.03F, 1.56F, z - 0.04F, 0x6A6E78);
        for (int i = 0; i < 3; i++) mesh.solid(-0.6F, 0.35F + i * 0.45F, z - 0.08F, 0.6F, 0.4F + i * 0.45F, z - 0.05F, 0x565A64);
    }

    private static void banner(SceneMesh mesh) {
        float z = WALL - 0.07F;
        mesh.solid(-0.42F, STANDS + 0.02F, z - 0.05F, 0.42F, STANDS + 0.1F, z, GOLD);
        mesh.solid(-0.36F, 0.62F, z - 0.02F, 0.36F, STANDS + 0.02F, z, RED);
        mesh.solid(-0.36F, 0.56F, z - 0.03F, 0.36F, 0.64F, z, GOLD);
        mesh.solid(-0.05F, 0.95F, z - 0.035F, 0.05F, 1.75F, z, GOLD);
        mesh.solid(-0.2F, 1.15F, z - 0.035F, 0.2F, 1.24F, z, GOLD);
    }

    private static void spikes(SceneMesh mesh) {
        for (int i = -1; i <= 1; i++) {
            float x = i * 0.42F;
            mesh.solid(x - 0.06F, 0.97F, WALL - 0.16F, x + 0.06F, 1.09F, WALL, 0x565A64);
            mesh.solid(x - 0.035F, 0.995F, WALL - 0.3F, x + 0.035F, 1.065F, WALL - 0.16F, 0x9AA2B0);
            mesh.solid(x - 0.015F, 1.015F, WALL - 0.42F, x + 0.015F, 1.045F, WALL - 0.3F, i == 0 ? 0x9A2020 : 0xE4EAF4);
        }
    }

    private static void imperialBox(SceneMesh mesh) {
        float back = -(OUTER + 0.6F), front = -(WALL + 0.1F);
        mesh.box(-2.5F, STANDS + 0.2F, back, 2.5F, CHEST_Y, front, "quartz_block_bottom", "quartz_block_side", 0xFFF4E0, 1);
        mesh.box(-0.95F, CHEST_Y, -11.4F, 0.95F, CHEST_Y + 0.02F, front, "red_wool", 1);
        mesh.box(-2.5F, CHEST_Y, front - 0.12F, 2.5F, CHEST_Y + 0.14F, front, "gold_block", 1);
        for (int side = -1; side <= 1; side += 2) {
            for (float z : new float[]{-8.6F, -12}) {
                mesh.box(side * 2.25F - 0.2F, CHEST_Y, z - 0.2F, side * 2.25F + 0.2F, CHEST_Y + (z < -10 ? 4 : 0.75F), z + 0.2F, "quartz_pillar_top", "quartz_pillar", 0xFFFFFF, 1);
            }
            mesh.box(side * 2.25F - 0.5F, CHEST_Y + 0.6F, -11.95F, side * 2.25F + 0.5F, CHEST_Y + 3.6F, -11.85F, "red_wool", 1);
            mesh.solid(side * 1.05F - 0.04F, STANDS - 1.4F, front + 0.01F, side * 1.05F + 0.04F, STANDS + 0.2F, front + 0.06F, GOLD);
        }
        mesh.solid(-1, STANDS - 1.35F, front, 1, STANDS + 0.2F, front + 0.04F, DARK_RED);
        mesh.solid(-0.5F, STANDS - 0.9F, front + 0.04F, 0.5F, STANDS - 0.82F, front + 0.07F, GOLD);
        mesh.box(-2.8F, CHEST_Y + 4, -12.6F, 2.8F, CHEST_Y + 4.35F, -11.2F, "gold_block", 1);
        mesh.box(-2.2F, CHEST_Y + 0.4F, -12.35F, 2.2F, CHEST_Y + 4, -12.25F, "red_wool", 1);
    }

    private static void props(SceneMesh mesh) {
        RandomSource random = RandomSource.create(7);
        for (int i = 0; i < 46; i++) {
            float angle = random.nextFloat() * Mth.TWO_PI, r = Mth.sqrt(random.nextFloat()) * (WALL - 0.3F), size = 0.03F + random.nextFloat() * 0.06F;
            mesh.pose.translation(Mth.sin(angle) * r, 0, Mth.cos(angle) * r).rotateY(random.nextFloat() * 3);
            mesh.solid(-size, 0, -size * 0.7F, size, size * 0.6F, size * 0.7F, random.nextInt(4) == 0 ? 0xE8E0D0 : 0xB89A6C);
        }
        for (float angle : new float[]{0.7F, 2.35F, 3.9F, 5.6F}) {
            mesh.pose.translation(Mth.sin(angle) * (WALL - 0.45F), 0, Mth.cos(angle) * (WALL - 0.45F)).rotateY(angle);
            mesh.solid(-0.3F, 0, -0.03F, 0.05F, 0.05F, 0.03F, 0xEEE6D2);
            mesh.solid(0.1F, 0, -0.1F, 0.32F, 0.18F, 0.12F, 0xEEE6D2);
            mesh.solid(0.13F, 0.07F, -0.11F, 0.18F, 0.13F, -0.09F, 0x1C140E);
            mesh.solid(0.23F, 0.07F, -0.11F, 0.28F, 0.13F, -0.09F, 0x1C140E);
        }
        mesh.pose.identity();
    }

    private ArenaLayout() {}
}
