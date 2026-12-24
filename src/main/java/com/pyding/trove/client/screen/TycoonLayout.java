package com.pyding.trove.client.screen;

import com.pyding.trove.game.BoardData;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;

final class TycoonLayout {
    static final int BRIDGE_STEPS = 5;
    static final float CHEST_X = 2, CHEST_Z = 3.9F, CHEST_SIZE = 2.2F, CHEST_Y = 0.8F;
    static final float TRAY_X = 7.4F, TRAY_Z = 3.8F, TRAY_Y = 1;
    static final float[][] LAMPS = {{-3.4F, 8.4F}, {13.4F, 8.4F}, {-0.6F, 5.4F}, {10.6F, 5.4F}, {20.6F, 5.4F}, {20.6F, 0.6F}, {-10.6F, 5.4F}, {-10.6F, 0.6F},
            {7.7F, -8}, {2.3F, -8}, {13, -8}, {-3, -8}, {5, 9.6F}};

    private static final int GRASS = 0x86C45E;
    private static final int LEAVES = 0x6DB04A;
    private static final int WATER = 0x4A8CFF;
    private static final float WATER_LEVEL = -0.35F;
    private static final int[][] CORNERS = {{5, 6}, {6, 6}, {6, 7}, {12, 7}, {12, 0}, {10, 0}, {10, 1}, {8, 1}, {8, 0}, {2, 0}, {2, 1}, {0, 1}, {0, 0}, {-2, 0}, {-2, 7}, {4, 7}, {4, 6}, {5, 6}};
    private static final int[][] BRANCHES = {
            {18, 4}, {19, 4}, {19, 3}, {19, 2}, {18, 2},
            {6, -6}, {6, -7}, {5, -7}, {4, -7}, {4, -6},
            {-8, 2}, {-9, 2}, {-9, 3}, {-9, 4}, {-8, 4}};
    private static final int[][] CELLS = cells();

    private static int[][] cells() {
        int[][] cells = new int[BoardData.NODES][];
        int node = 0;
        for (int i = 1; i < CORNERS.length; i++) {
            int[] from = CORNERS[i - 1], to = CORNERS[i];
            int dx = Integer.signum(to[0] - from[0]), dz = Integer.signum(to[1] - from[1]);
            for (int x = from[0], z = from[1]; x != to[0] || z != to[1]; x += dx, z += dz) cells[node++] = new int[]{x, z};
        }
        System.arraycopy(BRANCHES, 0, cells, BoardData.RING, BRANCHES.length);
        return cells;
    }

    static float x(int node) {
        return CELLS[node][0];
    }

    static float z(int node) {
        return CELLS[node][1];
    }

    static float y(int node) {
        if (BoardData.isBranch(node)) return (node - BoardData.RING) / BoardData.BRANCH == 1 ? 2.6F : 3.1F;
        return 1.8F + 0.45F * (1 - Mth.cos(Mth.TWO_PI * 2 * node / BoardData.RING));
    }

    static Vector3f tile(int node) {
        return new Vector3f(x(node), y(node), z(node));
    }

    static Vector3f bridgeStep(int from, int to, int step) {
        float k = step / (BRIDGE_STEPS + 1F);
        return tile(from).lerp(tile(to), k).add(0, 0.1F + 0.7F * Mth.sin(k * Mth.PI), 0);
    }

    static boolean isBridge(int from, int to) {
        return BoardData.isBranch(from) != BoardData.isBranch(to);
    }

    static List<Vector3f> bridgeSteps() {
        List<Vector3f> steps = new ArrayList<>();
        for (int branch = 0; branch < BoardData.FORKS.length; branch++) {
            int first = BoardData.branchStart(branch), last = first + BoardData.BRANCH - 1;
            for (int i = 1; i <= BRIDGE_STEPS; i++) steps.add(bridgeStep(BoardData.FORKS[branch], first, i));
            for (int i = 1; i <= BRIDGE_STEPS; i++) steps.add(bridgeStep(last, BoardData.exit(branch), i));
        }
        return steps;
    }

    static void build(SceneMesh mesh) {
        ground(mesh);
        for (int node = 0; node < BoardData.NODES; node++) column(mesh, node);
        for (Vector3f s : bridgeSteps()) {
            mesh.box(s.x - 0.45F, s.y - 0.45F, s.z - 0.45F, s.x + 0.45F, s.y, s.z + 0.45F, "gold_block", 0.9F);
        }
        for (float[] lamp : LAMPS) lamp(mesh, lamp[0], lamp[1]);
        tray(mesh);
        mesh.box(CHEST_X - 1.4F, 0, CHEST_Z - 1.3F, CHEST_X + 1.4F, 0.5F, CHEST_Z + 1.4F, "polished_blackstone", "chiseled_polished_blackstone", 0xFFFFFF, 0.7F);
        mesh.box(CHEST_X - 1.2F, 0.5F, CHEST_Z - 1.15F, CHEST_X + 1.2F, CHEST_Y, CHEST_Z + 1.2F, "gold_block", 0.8F);
        treasures(mesh);
        town(mesh);
        nature(mesh);
    }

    private static boolean isRiver(int x, int z) {
        return x >= 13 && x < 17 || x >= -7 && x < -3 || z >= -5 && z < -1 && x >= -3 && x < 13;
    }

    private static String pavement(int x, int z) {
        if (x >= -3 && x < 13 && z >= -1 && z < 9) {
            boolean edge = x == -3 || x == 12 || z == -1 || z == 8;
            return edge ? "polished_deepslate" : z >= 1 && z < 6 && x >= -1 && x < 11 ? "green_wool" : "deepslate_tiles";
        }
        if (z >= -10 && z < -8) return "stone_bricks";
        if (x >= 17 && x < 21 && z >= 0 && z < 6 || x >= -11 && x < -7 && z >= 0 && z < 6 || x >= 2 && x < 8 && z >= -8 && z < -5) return "deepslate_tiles";
        return z >= 10 && z < 12 ? "stone_bricks" : null;
    }

    private static void ground(SceneMesh mesh) {
        for (int x = -24; x < 34; x++) {
            for (int z = -27; z < 20; z++) {
                if (isRiver(x, z)) {
                    mesh.floor(x, z, x + 1, z + 1, WATER_LEVEL, "water_still", WATER, 1);
                    if (!isRiver(x, z - 1)) mesh.box(x, WATER_LEVEL, z - 0.12F, x + 1, 0.08F, z + 0.12F, "stone_bricks", 1);
                    if (!isRiver(x, z + 1)) mesh.box(x, WATER_LEVEL, z + 0.88F, x + 1, 0.08F, z + 1.12F, "stone_bricks", 1);
                    if (!isRiver(x - 1, z)) mesh.box(x - 0.12F, WATER_LEVEL, z, x + 0.12F, 0.08F, z + 1, "stone_bricks", 1);
                    if (!isRiver(x + 1, z)) mesh.box(x + 0.88F, WATER_LEVEL, z, x + 1.12F, 0.08F, z + 1, "stone_bricks", 1);
                    continue;
                }
                String texture = pavement(x, z);
                mesh.floor(x, z, x + 1, z + 1, 0, texture == null ? "grass_block_top" : texture, texture == null ? GRASS : 0xFFFFFF, 1);
            }
        }
    }

    private static void column(SceneMesh mesh, int node) {
        float x = x(node), z = z(node), top = y(node), half = 0.485F, size = half * 2;
        boolean branch = BoardData.isBranch(node);
        mesh.box(x - half, 0, z - half, x + half, top - 0.3F, z + half, "quartz_block_top", branch ? "purpur_pillar" : "quartz_pillar", 0xFFFFFF, size);
        mesh.box(x - half - 0.01F, top - 0.3F, z - half - 0.01F, x + half + 0.01F, top - 0.14F, z + half + 0.01F, "gold_block", size);
        boolean fork = false;
        for (int f : BoardData.FORKS) fork |= f == node;
        String face = node == 0 ? "tycoon/start" : fork ? "tycoon/fork" : branch ? "tycoon/tile_rare" : "tycoon/tile";
        mesh.box(x - half, top - 0.14F, z - half, x + half, top, z + half, face, "polished_blackstone", 0xFFFFFF, size);
    }

    private static void lamp(SceneMesh mesh, float x, float z) {
        mesh.box(x - 0.18F, 0, z - 0.18F, x + 0.18F, 0.2F, z + 0.18F, "polished_blackstone", 0.5F);
        mesh.box(x - 0.07F, 0.2F, z - 0.07F, x + 0.07F, 2.1F, z + 0.07F, "dark_oak_log", 0.5F);
        mesh.box(x - 0.2F, 2.1F, z - 0.2F, x + 0.2F, 2.5F, z + 0.2F, "glowstone", 0.4F);
        mesh.box(x - 0.25F, 2.5F, z - 0.25F, x + 0.25F, 2.6F, z + 0.25F, "dark_oak_planks", 0.5F);
    }

    private static void tray(SceneMesh mesh) {
        float w = 2.1F, d = 1.35F, rim = 0.18F, x = TRAY_X, z = TRAY_Z, y = TRAY_Y;
        mesh.box(x - w, 0, z - d, x + w, y, z + d, "red_wool", "dark_oak_planks", 0xFFFFFF, 0.7F);
        mesh.box(x - w - rim, 0, z - d - rim, x + w + rim, y + 0.22F, z - d, "stripped_dark_oak_log", 0.7F);
        mesh.box(x - w - rim, 0, z + d, x + w + rim, y + 0.22F, z + d + rim, "stripped_dark_oak_log", 0.7F);
        mesh.box(x - w - rim, 0, z - d, x - w, y + 0.22F, z + d, "stripped_dark_oak_log", 0.7F);
        mesh.box(x + w, 0, z - d, x + w + rim, y + 0.22F, z + d, "stripped_dark_oak_log", 0.7F);
        for (int i = 0; i < 4; i++) {
            float cx = x + (i % 2 == 0 ? -1 : 1) * (w + rim / 2), cz = z + (i < 2 ? -1 : 1) * (d + rim / 2);
            mesh.box(cx - 0.17F, 0, cz - 0.17F, cx + 0.17F, y + 0.32F, cz + 0.17F, "gold_block", 0.4F);
        }
    }

    private static void treasures(SceneMesh mesh) {
        float[][] stacks = {{-0.4F, 2.4F, 5, 0.36F}, {0.1F, 5.5F, 4, 0.34F}, {4.4F, 2.2F, 7, 0.36F}, {10.3F, 2.4F, 6, 0.36F}, {10.4F, 4.3F, 3, 0.38F}, {1.6F, -0.4F, 4, 0.32F}, {9, -0.4F, 5, 0.32F},
                {18, 3, 6, 0.36F}, {-8, 3, 6, 0.36F}, {5, -6, 6, 0.36F}, {17.6F, 5.4F, 3, 0.4F}, {-7.6F, 5.4F, 3, 0.4F}, {3.3F, 8.6F, 4, 0.4F}, {6.8F, 8.4F, 6, 0.4F}};
        for (float[] s : stacks) {
            for (int i = 0; i < s[2]; i++) {
                mesh.pose.translation(s[0] + 0.03F * Mth.sin(i * 2.3F), i * 0.13F, s[1] + 0.03F * Mth.cos(i * 1.7F)).rotateY(i);
                mesh.coin(s[3], 0.12F, i % 2 == 0 ? 0xFFFFFF : 0xF0E0C0);
            }
        }
        float[][] cash = {{4.3F, 3.3F, 0.3F}, {0.2F, 2.3F, -0.4F}, {10.5F, 3.4F, 0.2F}, {8, 8.5F, 0.4F}, {1.8F, 8.5F, -0.3F}, {18.3F, 5.6F, 0.5F}, {-8.6F, 5.5F, -0.4F}};
        for (float[] c : cash) {
            mesh.pose.translation(c[0], 0, c[1]).rotateY(c[2]);
            for (int i = 0; i < 3; i++) mesh.box(-0.32F, i * 0.14F, -0.2F, 0.32F, i * 0.14F + 0.13F, 0.2F, "tycoon/cash", "tycoon/cash_side", 0xFFFFFF, 0.64F);
        }
        mesh.pose.identity();
        monopolyHouse(mesh, -0.4F, 3.6F, 0.3F, "lime_concrete");
        monopolyHouse(mesh, -0.4F, 4.5F, 0.3F, "lime_concrete");
        monopolyHouse(mesh, 4.35F, 4.9F, 0.34F, "red_concrete");
        monopolyHouse(mesh, 10.4F, 1.9F, 0.24F, "lime_concrete");
        monopolyHouse(mesh, 9, 5.7F, 0.26F, "red_concrete");
        monopolyHouse(mesh, 5, 0.9F, 0.34F, "red_concrete");
    }

    private static void monopolyHouse(SceneMesh mesh, float x, float z, float s, String texture) {
        mesh.box(x - s, 0, z - s, x + s, s * 1.5F, z + s, texture, s * 2);
        for (int i = 0; i < 4; i++) mesh.box(x - s * (1.2F - i * 0.3F), s * (1.5F + i * 0.28F), z - s * 1.15F, x + s * (1.2F - i * 0.3F), s * (1.78F + i * 0.28F), z + s * 1.15F, texture, s * 2);
    }

    private static void town(SceneMesh mesh) {
        String[][] styles = {{"bricks", "dark_oak_planks"}, {"white_terracotta", "red_nether_bricks"}, {"oak_planks", "warped_planks"}, {"stone_bricks", "crimson_planks"}, {"yellow_terracotta", "spruce_planks"}, {"light_blue_terracotta", "dark_prismarine"}};
        for (int i = 0; i < 10; i++) {
            String[] style = styles[i % styles.length];
            float x = -20 + i * 5;
            house(mesh, x, -12.5F + i % 3 * 0.3F, 3.4F, 3, 1.6F + i * 7 % 3 * 0.8F, style[0], style[1]);
            house(mesh, x + 2.4F, -18, 3.8F, 3, 3 + i * 5 % 3 * 0.9F, styles[(i + 2) % 6][0], styles[(i + 3) % 6][1]);
        }
        for (int i = 0; i < 4; i++) {
            house(mesh, 23.5F, -5 + i * 4.6F, 3, 2.8F, 1.7F + i % 2 * 0.8F, styles[i][0], styles[i][1]);
            house(mesh, -16.5F, -5 + i * 4.6F, 3, 2.8F, 1.7F + (i + 1) % 2 * 0.8F, styles[5 - i][0], styles[5 - i][1]);
        }
        stall(mesh, -0.6F, 10.4F, "red_wool");
        stall(mesh, 10.6F, 10.4F, "light_blue_wool");
        stall(mesh, 19, 8.4F, "yellow_wool");
        stall(mesh, -9, 8.4F, "lime_wool");
    }

    private static void house(SceneMesh mesh, float x, float z, float w, float d, float h, String wall, String roof) {
        float left = x - w / 2, right = x + w / 2, front = z + d / 2, back = z - d / 2, texel = 0.6F;
        mesh.box(left, 0, back, right, h, front, roof, wall, 0xFFFFFF, texel);
        for (int side = 0; side < 2; side++) {
            float cx = side == 0 ? left : right;
            mesh.box(cx - 0.12F, 0, front - 0.12F, cx + 0.12F, h, front + 0.1F, "stripped_dark_oak_log", texel);
        }
        for (float y = 0.75F; y < h - 0.5F; y += 0.85F) {
            for (int i = 0; i < 3; i++) {
                if (y < 1 && i == 1) continue;
                float cx = x + (i - 1) * w * 0.3F;
                mesh.front(cx - 0.28F, y, cx + 0.28F, y + 0.56F, front + 0.02F, "tycoon/window", 0xFFFFFF);
            }
        }
        mesh.front(x - 0.28F, 0, x + 0.28F, 0.56F, front + 0.03F, "spruce_door_bottom", 0xFFFFFF);
        mesh.front(x - 0.28F, 0.56F, x + 0.28F, 1.12F, front + 0.03F, "spruce_door_top", 0xFFFFFF);
        for (int i = 0; i < 5; i++) {
            float inset = i * d * 0.12F - 0.25F;
            mesh.box(left - 0.2F, h + i * 0.28F, back + inset, right + 0.2F, h + (i + 1) * 0.28F, front - inset, roof, texel);
        }
        mesh.box(right - 0.9F, h, z - 0.5F, right - 0.4F, h + 1.8F, z, "bricks", texel);
    }

    private static void stall(SceneMesh mesh, float x, float z, String cloth) {
        for (int i = 0; i < 4; i++) {
            float px = x + (i % 2 == 0 ? -1.1F : 1.1F), pz = z + (i < 2 ? -0.7F : 0.7F);
            mesh.box(px - 0.06F, 0, pz - 0.06F, px + 0.06F, 1.5F, pz + 0.06F, "oak_log", 0.5F);
        }
        mesh.box(x - 1.05F, 0, z + 0.2F, x + 1.05F, 0.6F, z + 0.65F, "oak_planks", "barrel_side", 0xFFFFFF, 0.6F);
        for (int i = 0; i < 6; i++) {
            float left = x - 1.26F + i * 0.42F;
            for (int step = 0; step < 3; step++) {
                mesh.box(left, 1.5F + step * 0.13F, z - 0.9F + step * 0.3F, left + 0.42F, 1.63F + step * 0.13F, z + 0.9F - step * 0.3F, i % 2 == 0 ? cloth : "white_wool", 0.42F);
            }
        }
    }

    private static void nature(SceneMesh mesh) {
        float[][] trees = {{18.6F, -2.5F}, {21.5F, -3.5F}, {-8.6F, -2.5F}, {-12, -4}, {10, -7}, {0, -7}, {21, 7.4F}, {-11.4F, 7.4F}, {18.4F, 11}, {-8.4F, 11.4F}, {23, 11}, {-13, 12}, {5, 13.4F}, {11, 14}, {-1, 14}};
        for (int i = 0; i < trees.length; i++) tree(mesh, trees[i][0], trees[i][1], i % 2 == 0, 0.85F + i % 3 * 0.15F);
        RandomSource random = RandomSource.create(11);
        String[] flowers = {"poppy", "dandelion", "azure_bluet", "cornflower", "short_grass", "short_grass", "pink_tulip"};
        for (int i = 0; i < 260; i++) {
            float x = -14 + random.nextFloat() * 38, z = -9 + random.nextFloat() * 24;
            int cx = Mth.floor(x), cz = Mth.floor(z);
            if (isRiver(cx, cz) || pavement(cx, cz) != null || isRiver(Mth.floor(x - 0.3F), cz) || isRiver(Mth.floor(x + 0.3F), cz)) continue;
            String flower = flowers[random.nextInt(flowers.length)];
            mesh.pose.translation(x, 0, z).rotateX(-0.5F);
            mesh.front(-0.25F, 0, 0.25F, 0.5F, 0, flower, flower.equals("short_grass") ? GRASS : 0xFFFFFF);
        }
        for (int i = 0; i < 26; i++) {
            float x = (i % 2 == 0 ? 13.5F : -6.5F) + random.nextFloat() * 3, z = -8 + random.nextFloat() * 22;
            mesh.floor(x - 0.25F, z - 0.25F, x + 0.25F, z + 0.25F, WATER_LEVEL + 0.02F, "lily_pad", 0x4FA83C, 0.5F);
        }
        mesh.pose.identity();
    }

    private static void tree(SceneMesh mesh, float x, float z, boolean cherry, float s) {
        String log = cherry ? "cherry_log" : "oak_log", leaves = cherry ? "cherry_leaves" : "oak_leaves";
        int tint = cherry ? 0xFFFFFF : LEAVES;
        mesh.box(x - 0.15F * s, 0, z - 0.15F * s, x + 0.15F * s, 1.2F * s, z + 0.15F * s, log, 0.6F);
        mesh.box(x - 0.9F * s, 1.1F * s, z - 0.9F * s, x + 0.9F * s, 1.9F * s, z + 0.9F * s, leaves, leaves, tint, 0.6F);
        mesh.box(x - 0.55F * s, 1.9F * s, z - 0.55F * s, x + 0.55F * s, 2.5F * s, z + 0.55F * s, leaves, leaves, tint, 0.6F);
    }

    private TycoonLayout() {}
}
