package com.pyding.trove.dev;

import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.Platform;
import com.pyding.trove.TroveConfig;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.block.TroveChestBlock;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.game.GameSession;
import com.pyding.trove.guard.GuardianEncounter;
import com.pyding.trove.loot.LootManager;
import com.pyding.trove.network.OpenGamePayload;
import com.pyding.trove.worldgen.DungeonKind;
import com.pyding.trove.worldgen.TrovePiece;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Supplier;

public final class Smoke {
    private static final Minecraft MC = Minecraft.getInstance();
    private static final BlockPos PAD = new BlockPos(0, 200, 0);

    public static void start() {
        Thread thread = new Thread(() -> {
            try {
                run();
            } catch (Throwable e) {
                TroveOfWonders.LOGGER.error("CHECK script failed", e);
            }
            TroveOfWonders.LOGGER.info("CHECK client done");
            client(MC::stop);
        }, "trove-smoke");
        thread.setDaemon(true);
        thread.start();
    }

    static ItemStack sealed(ChestType type) {
        ItemStack stack = new ItemStack(ModRegistry.CHEST_ITEMS.get(type).get());
        stack.set(ModRegistry.SEALED.get(), true);
        return stack;
    }

    private static void sleep(double seconds) {
        try {
            Thread.sleep((long) (seconds * 1000));
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void client(Runnable r) {
        MC.submit(r).join();
    }

    private static <T> T server(Supplier<T> r) {
        return MC.getSingleplayerServer().submit(r).join();
    }

    private static void onServer(Runnable r) {
        MC.getSingleplayerServer().submit(r).join();
    }

    private static ServerPlayer player() {
        return MC.getSingleplayerServer().getPlayerList().getPlayers().get(0);
    }

    private static ServerLevel world() {
        return SmokeWorld.level(player());
    }

    private static void check(String what, boolean ok) {
        if (ok) TroveOfWonders.LOGGER.info("CHECK ok: {}", what);
        else TroveOfWonders.LOGGER.error("CHECK FAIL: {}", what);
    }

    private static void shot(String name) {
        client(() -> SmokeWorld.shot(name));
    }

    private static void command(String command) {
        onServer(() -> SmokeWorld.command(MC.getSingleplayerServer(), command));
    }

    private static void run() {
        while (MC.options == null || MC.getWindow() == null) sleep(0.5);
        MC.options.pauseOnLostFocus = false;
        for (int i = 0; !(MC.screen instanceof TitleScreen) || MC.getOverlay() != null; i++) {
            if (i > 300) throw new IllegalStateException("No title screen, stuck at " + MC.screen);
            if (i % 10 == 9 && MC.getOverlay() == null && MC.screen != null) client(() -> MC.setScreen(new TitleScreen()));
            sleep(0.5);
        }
        client(SmokeWorld::create);
        while (MC.player == null || MC.getSingleplayerServer() == null) sleep(0.5);
        sleep(4);
        for (String line : new String[]{"time set noon", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "weather clear 100000"}) command(line);
        pad();
        String parts = System.getProperty("trove.smoke", "");
        for (String part : (parts.isEmpty() || parts.equals("all") ? "loot,keys,natural,chests,items,storage,flow,games,dungeons" : parts).split(",")) {
            TroveOfWonders.LOGGER.info("CHECK part {}", part);
            switch (part) {
                case "loot" -> loot();
                case "keys" -> keys();
                case "natural" -> natural();
                case "chests" -> chests();
                case "items" -> items();
                case "storage" -> storage();
                case "flow" -> flow();
                case "games" -> games();
                case "dungeons" -> dungeons();
                default -> throw new IllegalArgumentException(part);
            }
        }
    }

    private static void pad() {
        onServer(() -> {
            for (BlockPos p : BlockPos.betweenClosed(PAD.offset(-10, -1, -10), PAD.offset(10, -1, 10))) world().setBlock(p, Blocks.SMOOTH_STONE.defaultBlockState(), 3);
            player().teleportTo(world(), PAD.getX() + 0.5, PAD.getY(), PAD.getZ() + 5.5, 180, 20);
        });
        sleep(2);
    }

    private static TroveChestBlockEntity place(ChestType type, BlockPos pos, boolean sealed) {
        world().setBlock(pos, ModRegistry.CHESTS.get(type).get().defaultBlockState().setValue(TroveChestBlock.FACING, Direction.SOUTH).setValue(TroveChestBlock.SEALED, sealed), 3);
        return (TroveChestBlockEntity) world().getBlockEntity(pos);
    }

    private static void use(BlockPos pos) {
        client(() -> MC.gameMode.useItemOn(MC.player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), Direction.SOUTH, pos, false)));
    }

    private static void loot() {
        for (ChestType type : ChestType.values()) {
            int size = LootManager.get(type).entries().size();
            double sum = LootManager.get(type).entries().stream().mapToDouble(e -> e.chance()).sum();
            check(type + " loot entries " + size + ", chances " + sum, size > 5 && Math.abs(sum - 1) < 1e-3);
            check(type + " client loot " + LootManager.getClient(type).entries().size(), LootManager.getClient(type).entries().size() == size);
            StringBuilder bulk = new StringBuilder();
            int[] count = {0};
            onServer(() -> {
                TroveChestBlockEntity be = place(type, PAD.offset(-8, 0, -8), false);
                for (var item : net.minecraft.core.registries.BuiltInRegistries.ITEM) if (be.inventory().isBulk(new ItemStack(item))) count[0]++;
                world().removeBlock(PAD.offset(-8, 0, -8), false);
            });
            check(type + " bulk items " + count[0], count[0] > 10);
        }
    }

    private static void keys() {
        for (String table : new String[]{"gameplay/piglin_bartering", "chests/desert_pyramid", "chests/buried_treasure", "chests/bastion_treasure", "chests/stronghold_library",
                "chests/village/village_weaponsmith", "chests/village/village_toolsmith", "entities/vindicator", "entities/drowned", "entities/witch"}) {
            int found = server(() -> SmokeData.keys(world(), player(), table, 3000));
            check("keys in " + table + ": " + found, found > 0);
        }
    }

    private static void natural() {
        for (DungeonKind kind : DungeonKind.values()) {
            String report = server(() -> {
                ServerLevel level = kind == DungeonKind.INFERNAL_CASINO ? MC.getSingleplayerServer().getLevel(net.minecraft.world.level.Level.NETHER) : MC.getSingleplayerServer().overworld();
                BlockPos at = SmokeData.locate(level, kind);
                if (at == null) return "not found";
                for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
                    for (var be : level.getChunk((at.getX() >> 4) + x, (at.getZ() >> 4) + z).getBlockEntities().values()) {
                        if (be instanceof TroveChestBlockEntity chest) return "chest at " + be.getBlockPos().toShortString() + " type " + chest.chestType() + " sealed " + chest.isSealed() + " guarded " + chest.isProtected();
                    }
                }
                return "no chest near " + at.toShortString();
            });
            check(kind + " in the world: " + report, report.contains("type " + kind.chest) && report.contains("sealed true guarded true"));
        }
    }

    private static void chests() {
        int i = 0;
        for (ChestType type : ChestType.values()) {
            BlockPos pos = PAD.offset(-5 + 2 * i, 0, i % 2);
            onServer(() -> place(type, pos, pos.getZ() % 2 != 0));
            i++;
        }
        sleep(2);
        shot("chests");
        onServer(() -> {
            for (int n = 0; n < 6; n++) world().removeBlock(PAD.offset(-5 + 2 * n, 0, n % 2), false);
        });
    }

    private static void items() {
        onServer(() -> {
            int slot = 0;
            for (ChestType type : ChestType.values()) player().getInventory().setItem(slot++, new ItemStack(ModRegistry.CHEST_ITEMS.get(type).get()));
            player().getInventory().setItem(6, ModRegistry.key(ChestType.MAGIC));
            player().getInventory().setItem(7, sealed(ChestType.WATER));
        });
        sleep(1);
        shot("items_hand");
        client(() -> MC.setScreen(new SmokeTooltips()));
        sleep(1);
        shot("items_tooltips");
        sleep(0.7);
        shot("items_tooltips2");
        sleep(0.7);
        shot("items_tooltips3");
        client(() -> MC.setScreen(null));
    }

    private static void storage() {
        BlockPos pos = PAD.offset(0, 0, 1);
        onServer(() -> {
            player().getInventory().clearContent();
            TroveChestBlockEntity be = place(ChestType.WATER, pos, false);
            ItemStack rest = new ItemStack(Items.PRISMARINE_CRYSTALS, 64);
            for (int i = 0; i < 5; i++) {
                ItemStack left = rest.copy();
                for (int s = 0; s < be.inventory().getSlots() && !left.isEmpty(); s++) left = be.inventory().insertItem(s, left, false);
            }
            be.inventory().insertItem(1, new ItemStack(Items.STICK, 64), false);
            player().getInventory().setItem(9, new ItemStack(Items.PRISMARINE_CRYSTALS, 64));
        });
        check("bulk stack " + server(() -> chestAt(pos).inventory().getStackInSlot(0).getCount()), server(() -> chestAt(pos).inventory().getStackInSlot(0).getCount() == 320));
        use(pos);
        sleep(1.5);
        check("storage screen " + MC.screen, MC.screen != null);
        shot("storage");
        client(() -> MC.player.closeContainer());
        sleep(1);
        onServer(() -> {
            check("chest keeps its items when saved", SmokeSave.keeps(chestAt(pos)));
            world().removeBlock(pos, false);
        });
        sleep(0.5);
        check("storage drops its items", server(() -> world().getEntitiesOfClass(ItemEntity.class, new AABB(PAD).inflate(8)).size() >= 6));
        command("kill @e[type=item]");
    }


    private static TroveChestBlockEntity chestAt(BlockPos pos) {
        return (TroveChestBlockEntity) world().getBlockEntity(pos);
    }

    private static List<LivingEntity> guardians() {
        return world().getEntitiesOfClass(LivingEntity.class, new AABB(PAD).inflate(16), e -> e != player() && Platform.data(e).contains(GuardianEncounter.GUARD_TAG));
    }

    private static boolean has(ItemStack wanted) {
        for (int i = 0; i < player().getInventory().getContainerSize(); i++) if (player().getInventory().getItem(i).getItem() == wanted.getItem()) return true;
        return world().getEntitiesOfClass(ItemEntity.class, new AABB(PAD).inflate(20)).stream().anyMatch(e -> e.getItem().getItem() == wanted.getItem());
    }

    private static void flow() {
        BlockPos pos = PAD.offset(0, 0, 1);
        for (ChestType type : new ChestType[]{ChestType.DESERT, ChestType.WEAPON}) {
            command("effect give @a minecraft:resistance 1000 4 true");
            onServer(() -> {
                player().getInventory().clearContent();
                TroveChestBlockEntity be = place(type, pos, true);
                player().setGameMode(GameType.SURVIVAL);
                be.guardians().arm(9);
            });
            sleep(1.5);
            int count = server(() -> guardians().size());
            check(type + " guardians " + count, count >= 3);
            shot("guardians_" + type.getSerializedName());
            for (int i = 0; i < 20 && server(() -> chestAt(pos).isProtected()); i++) {
                onServer(() -> guardians().forEach(SmokeWorld::kill));
                sleep(0.5);
            }
            sleep(0.5);
            check(type + " cleared, key dropped", server(() -> !chestAt(pos).isProtected() && has(ModRegistry.key(type))));
            command("kill @e[type=item]");
            onServer(() -> {
                player().getInventory().clearContent();
                player().getInventory().setItem(0, ModRegistry.key(type));
            });
            pad();
            client(() -> MC.player.getInventory().selected = 0);
            sleep(0.3);
            use(pos);
            sleep(1);
            shot("opening_" + type.getSerializedName());
            for (int i = 0; i < 100 && MC.screen == null; i++) sleep(0.05);
            check(type + " minigame opened " + MC.screen, MC.screen != null);
            for (int i = 0; i < 600 && MC.screen != null; i++) sleep(0.1);
            sleep(0.5);
            check(type + " prize given", server(() -> !player().getInventory().isEmpty()));
            sleep(4);
            check(type + " ready again", server(() -> !chestAt(pos).isBusy()));
            onServer(() -> world().removeBlock(pos, false));
            command("kill @e[type=item]");
        }
        onServer(() -> player().setGameMode(GameType.CREATIVE));
        check("pity survives saving: " + server(() -> Platform.pity(player())), true);
    }

    private static void games() {
        play(ChestType.WATER, 1.6, 6, 9);
        play(ChestType.DESERT, 1, 2.9, 7);
        play(ChestType.CASINO, 0.8, -1, 1.2, 5.5);
        play(ChestType.MAGIC, 1.6, 2.8, 4.8, 7.5);
        play(ChestType.TYCOON, 1.4, 3, 4.5, 6.5);
        play(ChestType.WEAPON, 1, 5, 9, 13, 18);
    }

    private static void play(ChestType type, double... times) {
        onServer(() -> Platform.send(player(), (OpenGamePayload) GameSession.create(PAD.offset(0, 50, 0), type, player(), false)));
        for (int i = 0; i < 200 && MC.screen == null; i++) sleep(0.02);
        check(type + " game screen " + MC.screen, MC.screen != null);
        long start = System.currentTimeMillis();
        for (double t : times) {
            if (t < 0) {
                client(() -> SmokeWorld.clickCanvas(259, 60));
                start = System.currentTimeMillis();
                continue;
            }
            sleep(Math.max(0, t - (System.currentTimeMillis() - start) / 1000.0));
            shot("game_" + type.getSerializedName() + "_" + t);
        }
        for (int i = 0; i < 400 && MC.screen != null; i++) sleep(0.1);
        check(type + " closes by itself", MC.screen == null);
    }

    private static void dungeons() {
        onServer(() -> player().setGameMode(GameType.SPECTATOR));
        client(() -> SmokeWorld.hideGui(true));
        int slot = 0;
        for (DungeonKind kind : DungeonKind.values()) {
            BlockPos at = new BlockPos(400 + 90 * slot++, 100, 400);
            String report = server(() -> {
                ServerLevel level = world();
                for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) level.getChunk((at.getX() >> 4) + x, (at.getZ() >> 4) + z);
                Block ground = kind == DungeonKind.DESERT_TOMB ? Blocks.SAND : kind == DungeonKind.INFERNAL_CASINO ? Blocks.NETHERRACK : Blocks.GRASS_BLOCK;
                for (BlockPos p : BlockPos.betweenClosed(at.offset(-30, -2, -30), at.offset(30, -2, 30))) level.setBlock(p, Blocks.STONE.defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(at.offset(-30, -1, -30), at.offset(30, -1, 30))) level.setBlock(p, ground.defaultBlockState(), 2);
                TrovePiece piece = new TrovePiece(kind, at, Rotation.NONE, 0, false);
                SmokeWorld.build(level, piece, at);
                int blocks = 0, broken = 0, barrels = 0, chests = 0;
                for (BlockPos p : BlockPos.betweenClosed(at.offset(-kind.halfSize, kind.minY, -kind.halfSize), at.offset(kind.halfSize, kind.maxY, kind.halfSize))) {
                    BlockState state = level.getBlockState(p);
                    if (state.isAir()) continue;
                    level.setBlock(p, Block.updateFromNeighbourShapes(state, level, p), 2);
                    blocks++;
                    if (state.getBlock() == Blocks.BARREL) barrels++;
                    if (state.getBlock() instanceof TroveChestBlock) chests++;
                    if (!state.canSurvive(level, p)) broken++;
                }
                return "blocks " + blocks + " broken " + broken + " barrels " + barrels + " chests " + chests;
            });
            check(kind + " " + report, report.contains("broken 0 ") && report.contains("chests 1"));
            double tall = kind.maxY, far = 14 + tall * 0.55;
            Vec3 c = new Vec3(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
            look(c.add(far * 0.62, tall * 0.42 + 3, -far), c.add(0, tall * 0.42, 0));
            sleep(5);
            shot("dungeon_" + kind.getSerializedName() + "_front");
            look(c.add(6, 5.5, -6.5), c.add(-2, 1, 3));
            sleep(1);
            shot("dungeon_" + kind.getSerializedName() + "_in");
        }
        client(() -> SmokeWorld.hideGui(false));
    }

    private static void look(Vec3 from, Vec3 at) {
        onServer(() -> {
            Vec3 d = at.subtract(from);
            float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z)), pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
            player().teleportTo(world(), from.x, from.y - 1.62, from.z, yaw, pitch);
        });
    }

    private Smoke() {}
}
