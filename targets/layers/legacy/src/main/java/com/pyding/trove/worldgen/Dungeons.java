package com.pyding.trove.worldgen;

import com.pyding.trove.TroveConfig;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.mc.BarrelBlock;
import com.pyding.trove.mc.BlockPos;
import com.pyding.trove.mc.BlockState;
import com.pyding.trove.mc.Blocks;
import com.pyding.trove.mc.Direction;
import com.pyding.trove.mc.Mth;
import com.pyding.trove.mc.Rotation;
import com.pyding.trove.old.Terrain;
import com.pyding.trove.old.V;
import net.minecraft.world.World;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

public final class Dungeons {
    private static final int MAX_SLOPE = 6, VILLAGE_MIN_CHUNKS = 4, SUBMERGED_DEPTH = 14, FOUNDATION_DEPTH = 24, REMEMBERED = 512;
    private static final int VILLAGE_SPACING = 32, VILLAGE_SPREAD = 24, VILLAGE_SALT = 10387312;
    private static final int[] NETHER_ROOM = {24, 15, 8};

    private record Placement(int spacing, int separation, int salt) {}

    private record Spot(World world, DungeonKind kind, int chunkX, int chunkZ) {}

    public record Dungeon(DungeonKind kind, BlockPos origin, Rotation rotation, long seed, DungeonBlueprint blueprint) {
        public Dungeon(DungeonKind kind, BlockPos origin, Rotation rotation, long seed, boolean end) {
            this(kind, origin, rotation, seed, new DungeonBlueprint(kind, seed, end));
        }
    }

    private static final Map<Spot, Optional<Dungeon>> DECIDED = new LinkedHashMap<>(64, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Spot, Optional<Dungeon>> eldest) {
            return size() > REMEMBERED;
        }
    };
    private static boolean busy;

    private static Placement placement(DungeonKind kind) {
        return switch (kind) {
            case DESERT_TOMB -> new Placement(24, 10, 719230100);
            case SUNKEN_TEMPLE -> new Placement(24, 10, 719238019);
            case INFERNAL_CASINO -> new Placement(16, 7, 719245938);
            case MAGIC_TOWER -> new Placement(20, 9, 719253857);
            case TYCOON_VILLA -> new Placement(24, 10, 719261776);
            case TYCOON_VAULT -> new Placement(18, 8, 719269695);
            case TYCOON_BANK -> new Placement(5, 2, 719277614);
            case GLADIATOR_ARENA -> new Placement(26, 11, 719284451);
        };
    }

    private static int[] candidate(World world, int cellX, int cellZ, int spacing, int spread, int salt) {
        Random random = new Random(cellX * 341873128712L + cellZ * 132897987541L + world.getSeed() + salt);
        return new int[]{cellX * spacing + random.nextInt(spread), cellZ * spacing + random.nextInt(spread)};
    }

    public static void populate(World world, int chunkX, int chunkZ) {
        if (busy || !TroveConfig.NATURAL_CHESTS.get() || !world.getWorldInfo().isMapFeaturesEnabled() || V.isFlat(world)) return;
        int x0 = chunkX * 16 + 8, z0 = chunkZ * 16 + 8;
        busy = true;
        try {
            for (DungeonKind kind : DungeonKind.values()) {
                Placement p = placement(kind);
                for (int cx = chunkX - 1; cx <= chunkX + 2; cx++) {
                    for (int cz = chunkZ - 1; cz <= chunkZ + 2; cz++) {
                        int[] at = candidate(world, Math.floorDiv(cx, p.spacing), Math.floorDiv(cz, p.spacing), p.spacing, p.spacing - p.separation, p.salt);
                        if (at[0] == cx && at[1] == cz) find(world, kind, cx, cz).ifPresent(dungeon -> build(world, dungeon, x0, z0, x0 + 15, z0 + 15));
                    }
                }
            }
        } catch (RuntimeException e) {
            TroveOfWonders.LOGGER.error("Could not place a dungeon near chunk {} {}", chunkX, chunkZ, e);
        } finally {
            busy = false;
        }
    }

    public static Optional<Dungeon> find(World world, DungeonKind kind, int chunkX, int chunkZ) {
        Spot spot = new Spot(world, kind, chunkX, chunkZ);
        Optional<Dungeon> known = DECIDED.get(spot);
        if (known == null) DECIDED.put(spot, known = Optional.ofNullable(decide(world, kind, chunkX, chunkZ)));
        return known;
    }

    public static Optional<Dungeon> nearest(World world, DungeonKind kind, int chunkX, int chunkZ, int cells) {
        Placement p = placement(kind);
        for (int r = 0; r <= cells; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) continue;
                    int[] at = candidate(world, Math.floorDiv(chunkX, p.spacing) + dx, Math.floorDiv(chunkZ, p.spacing) + dz, p.spacing, p.spacing - p.separation, p.salt);
                    Optional<Dungeon> found = find(world, kind, at[0], at[1]);
                    if (found.isPresent()) return found;
                }
            }
        }
        return Optional.empty();
    }

    public static void forget() {
        DECIDED.clear();
    }

    private static boolean fits(DungeonKind kind, Terrain.Place place) {
        return switch (kind) {
            case DESERT_TOMB -> place.is("desert");
            case SUNKEN_TEMPLE -> place.is("ocean");
            case INFERNAL_CASINO -> place.is("nether");
            case MAGIC_TOWER -> place.is("magical") || !place.is("nether");
            case TYCOON_VILLA, TYCOON_VAULT, TYCOON_BANK -> !place.is("nether") && !place.is("end");
            case GLADIATOR_ARENA -> place.is("plains") || place.is("savanna") || place.is("mesa");
        };
    }

    private static Dungeon decide(World world, DungeonKind kind, int chunkX, int chunkZ) {
        Random random = new Random(world.getSeed());
        long a = random.nextLong(), b = random.nextLong();
        random.setSeed(chunkX * a ^ chunkZ * b ^ world.getSeed() ^ kind.ordinal());
        int x = chunkX * 16 + 8, z = chunkZ * 16 + 8;
        double roll = random.nextDouble();
        Terrain.Place place = Terrain.place(world, x, z);
        if (!fits(kind, place) || roll >= chance(kind, place.is("magical") || place.is("end"))) return null;
        boolean end = place.is("end");
        if (end && (long) x * x + (long) z * z < 1000L * 1000L) return null;
        if (kind == DungeonKind.TYCOON_BANK && !nearVillage(world, chunkX, chunkZ)) return null;
        Terrain terrain = new Terrain(world);
        int y;
        if (kind == DungeonKind.INFERNAL_CASINO) {
            y = netherFloor(terrain, x, z, random);
        } else {
            int surface = terrain.surface(x, z), solid = terrain.floor(x, z);
            if (kind == DungeonKind.SUNKEN_TEMPLE) {
                if (surface - solid < SUBMERGED_DEPTH) return null;
                y = solid;
            } else if (kind == DungeonKind.TYCOON_VAULT) {
                int top = Math.min(solid - 16, 40), bottom = 14;
                if (top <= bottom) return null;
                y = bottom + random.nextInt(top - bottom);
            } else {
                int min = 256, max = 0, sum = 0, d = kind.halfSize - 4;
                for (int i = 0; i < 9; i++) {
                    int cx = x + (i % 3 - 1) * d, cz = z + (i / 3 - 1) * d, h = terrain.surface(cx, cz);
                    if (h != terrain.floor(cx, cz)) return null;
                    min = Math.min(min, h);
                    max = Math.max(max, h);
                    sum += h;
                }
                if (max - min > MAX_SLOPE || min <= 8) return null;
                y = Math.round(sum / 9F);
            }
        }
        return new Dungeon(kind, new BlockPos(x, y, z), Rotation.values()[random.nextInt(4)], random.nextLong(), end);
    }

    private static double chance(DungeonKind kind, boolean magical) {
        return switch (kind) {
            case DESERT_TOMB -> TroveConfig.DESERT_TOMB.get();
            case SUNKEN_TEMPLE -> TroveConfig.SUNKEN_TEMPLE.get();
            case INFERNAL_CASINO -> TroveConfig.INFERNAL_CASINO.get();
            case MAGIC_TOWER -> (magical ? TroveConfig.MAGIC_TOWER_MAGICAL : TroveConfig.MAGIC_TOWER_ANYWHERE).get();
            case TYCOON_VILLA -> TroveConfig.TYCOON_VILLA.get();
            case TYCOON_VAULT -> TroveConfig.TYCOON_VAULT.get();
            case TYCOON_BANK -> TroveConfig.TYCOON_BANK.get();
            case GLADIATOR_ARENA -> TroveConfig.GLADIATOR_ARENA.get();
        };
    }

    private static int netherFloor(Terrain terrain, int x, int z, Random random) {
        for (int needed : NETHER_ROOM) {
            int free = 0;
            for (int y = 110; y > 33; y--) {
                if (terrain.isAir(x, y, z)) {
                    free++;
                } else {
                    if (free >= needed && !terrain.isLiquid(x, y, z)) return y + 1;
                    free = 0;
                }
            }
        }
        return 45 + random.nextInt(35);
    }

    private static boolean nearVillage(World world, int chunkX, int chunkZ) {
        int radius = Math.max(VILLAGE_MIN_CHUNKS + 1, TroveConfig.VILLAGE_RADIUS.get());
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int[] village = candidate(world, Math.floorDiv(chunkX, VILLAGE_SPACING) + dx, Math.floorDiv(chunkZ, VILLAGE_SPACING) + dz, VILLAGE_SPACING, VILLAGE_SPREAD, VILLAGE_SALT);
                int distance = Math.max(Math.abs(village[0] - chunkX), Math.abs(village[1] - chunkZ));
                if (distance >= VILLAGE_MIN_CHUNKS && distance <= radius && Terrain.villageBiome(world, village[0] * 16 + 8, village[1] * 16 + 8)) return true;
            }
        }
        return false;
    }

    public static void build(World world, Dungeon dungeon, int fromX, int fromZ, int toX, int toZ) {
        DungeonKind kind = dungeon.kind;
        BlockPos origin = dungeon.origin;
        Rotation rotation = dungeon.rotation;
        Rotation inverse = rotation == Rotation.CLOCKWISE_90 ? Rotation.COUNTERCLOCKWISE_90 : rotation == Rotation.COUNTERCLOCKWISE_90 ? Rotation.CLOCKWISE_90 : rotation;
        Random blockRandom = new Random();
        for (int x = Math.max(fromX, origin.getX() - kind.halfSize); x <= Math.min(toX, origin.getX() + kind.halfSize); x++) {
            for (int z = Math.max(fromZ, origin.getZ() - kind.halfSize); z <= Math.min(toZ, origin.getZ() + kind.halfSize); z++) {
                BlockPos local = new BlockPos(x - origin.getX(), 0, z - origin.getZ()).rotate(inverse);
                boolean cleared = false;
                for (int dy = kind.minY; dy <= kind.maxY; dy++) {
                    BlockPos pos = new BlockPos(x, origin.getY() + dy, z);
                    long hash = Mth.getSeed(pos) ^ dungeon.seed;
                    blockRandom.setSeed(hash * 0x9E3779B97F4A7C15L);
                    BlockState state = dungeon.blueprint.at(local.getX(), dy, local.getZ(), blockRandom);
                    if (state == null) continue;
                    if (!cleared && kind.onSurface()) V.clearPlants(world, x, origin.getY(), z);
                    cleared = true;
                    if (local.getX() == 0 && local.getZ() == 0 && dy == 1) V.placeChest(world, pos, kind.chest, rotation.rotate(Direction.NORTH), kind.roomRadius);
                    else if (state.getBlock() instanceof BarrelBlock) barrel(world, pos, dungeon, local, hash);
                    else V.place(world, pos, state.rotate(rotation));
                    if (dy == kind.minY && kind.onSurface()) foundation(world, pos, state);
                }
            }
        }
    }

    private static void barrel(World world, BlockPos pos, Dungeon dungeon, BlockPos local, long hash) {
        Direction facing = Math.abs(local.getX()) > Math.abs(local.getZ()) ? local.getX() > 0 ? Direction.WEST : Direction.EAST : local.getZ() > 0 ? Direction.NORTH : Direction.SOUTH;
        V.place(world, pos, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, dungeon.rotation.rotate(facing)));
        BarrelLoot barrel = BarrelLoot.of(dungeon.kind, dungeon.seed, (local.getX() > 0 ? 1 : 0) + (local.getZ() > 0 ? 2 : 0));
        com.pyding.trove.old.ChestFiller.fill(world, pos, barrel.table(), barrel.keyStacks(), new Random(hash));
    }

    private static void foundation(World world, BlockPos base, BlockState state) {
        for (int i = 1; i <= FOUNDATION_DEPTH; i++) {
            BlockPos pos = base.offset(0, -i, 0);
            if (pos.getY() < 1 || !V.replaceable(world, pos)) return;
            V.place(world, pos, state);
        }
    }

    private Dungeons() {}
}
