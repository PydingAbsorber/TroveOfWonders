package com.pyding.trovedev;

import com.mojang.blaze3d.platform.Window;
import com.mojang.datafixers.util.Either;
import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.block.TroveChestBlock;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.game.BoardData;
import com.pyding.trove.game.GameSession;
import com.pyding.trove.guard.GuardianEncounter;
import com.pyding.trove.loot.ChestLoot;
import com.pyding.trove.loot.LootManager;
import com.pyding.trove.loot.LootRarity;
import com.pyding.trove.loot.Reward;
import com.pyding.trove.network.OpenGamePayload;
import com.pyding.trove.worldgen.DungeonKind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.network.PacketDistributor;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ClientScript {
    static final Minecraft MC = Minecraft.getInstance();
    static final BlockPos PAD = new BlockPos(0, 200, 0);

    static void start() {
        Thread thread = new Thread(() -> {
            try {
                run();
            } catch (Throwable e) {
                TroveDev.LOGGER.error("CHECK script failed", e);
            }
            TroveDev.LOGGER.info("CHECK client done");
            MC.execute(MC::stop);
        }, "trove-dev");
        thread.setDaemon(true);
        thread.start();
    }

    static void sleep(double seconds) {
        try {
            Thread.sleep((long) (seconds * 1000));
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    static void client(Runnable r) {
        MC.submit(r).join();
    }

    static <T> T server(Supplier<T> r) {
        return MC.getSingleplayerServer().submit(r).join();
    }

    static ServerPlayer player() {
        return MC.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
    }

    static void check(String what, boolean ok) {
        if (ok) TroveDev.LOGGER.info("CHECK ok: {}", what);
        else TroveDev.LOGGER.error("CHECK FAIL: {}", what);
    }

    static void shot(String name) {
        client(() -> Screenshot.grab(MC.gameDirectory, name + ".png", MC.getMainRenderTarget(), c -> {}));
    }

    static void command(String command) {
        server(() -> {
            MinecraftServer s = MC.getSingleplayerServer();
            s.getCommands().performPrefixedCommand(s.createCommandSourceStack().withSuppressedOutput(), command);
            return 0;
        });
    }

    static void run() throws Exception {
        String what = System.getProperty("trove.dev", "all");
        MC.options.pauseOnLostFocus = false;
        for (int i = 0; !(MC.screen instanceof TitleScreen) || MC.getOverlay() != null; i++) {
            if (i > 240) throw new IllegalStateException("No title screen, stuck at " + MC.screen);
            if (i % 10 == 9 && MC.getOverlay() == null && MC.screen != null && !(MC.screen instanceof TitleScreen)) {
                TroveDev.LOGGER.info("CHECK closing {}", MC.screen.getClass().getName());
                if (MC.screen.getClass().getSimpleName().contains("Error")) throw new IllegalStateException("Mod loading failed");
                client(() -> MC.setScreen(new TitleScreen()));
            }
            sleep(0.5);
        }
        client(() -> MC.createWorldOpenFlows().createFreshLevel("trove_dev_" + System.currentTimeMillis(),
                new LevelSettings("trove dev", GameType.CREATIVE, false, Difficulty.NORMAL, true, new GameRules(), WorldDataConfiguration.DEFAULT),
                new WorldOptions(20241224L, true, false), WorldPresets::createNormalWorldDimensions, MC.screen));
        while (MC.player == null || MC.getSingleplayerServer() == null) sleep(0.5);
        sleep(4);
        command("time set noon");
        command("gamerule doDaylightCycle false");
        command("gamerule doMobSpawning false");
        command("weather clear 1000000");
        pad();
        for (String part : (what.equals("all") ? "screens,tooltips,storage,flow,structures" : what).split(",")) {
            TroveDev.LOGGER.info("CHECK part {}", part);
            switch (part) {
                case "mods" -> mods();
                case "keys" -> keys();
                case "arena" -> arena();
                case "natural" -> natural();
                case "crowd" -> play(() -> create(ChestType.WEAPON), "crowd", 0.6, 2.2, 4, 7, 10, 13, 16, 18, 20);
                case "weapon" -> weapon();
                case "gear" -> gear();
                case "screens" -> screens();
                case "board" -> board();
                case "loot" -> loot();
                case "series" -> series();
                case "lid" -> lid();
                case "tooltips" -> tooltips();
                case "storage" -> storage();
                case "flow" -> flow();
                case "structures" -> structures();
                default -> throw new IllegalArgumentException(part);
            }
        }
    }

    static void mods() {
        for (ChestType type : ChestType.values()) {
            var loot = new java.util.TreeMap<String, Integer>();
            LootManager.get(type).entries().forEach(e -> loot.merge(BuiltInRegistries.ITEM.getKey(e.stack().getItem()).getNamespace(), 1, Integer::sum));
            var bulk = new java.util.TreeMap<String, Integer>();
            BuiltInRegistries.ITEM.getTag(type.bulkTag).ifPresent(set -> set.forEach(h -> bulk.merge(h.unwrapKey().orElseThrow().location().getNamespace(), 1, Integer::sum)));
            var mobs = new java.util.TreeMap<String, Integer>();
            for (var e : com.pyding.trove.guard.GuardianList.roll(type, 3000, net.minecraft.util.RandomSource.create(1))) mobs.merge(BuiltInRegistries.ENTITY_TYPE.getKey(e).toString(), 1, Integer::sum);
            TroveDev.LOGGER.info("CHECK {} loot {} | bulk {} | guardians {}", type, loot, bulk, mobs);
            check(type + " chances sum to 1", Math.abs(LootManager.get(type).entries().stream().mapToDouble(ChestLoot.Entry::chance).sum() - 1) < 1e-3);
        }
        for (ChestType type : ChestType.values()) {
            for (var e : new java.util.HashSet<>(com.pyding.trove.guard.GuardianList.roll(type, 3000, net.minecraft.util.RandomSource.create(1)))) {
                String id = BuiltInRegistries.ENTITY_TYPE.getKey(e).toString();
                check("spawn " + id, server(() -> {
                    Entity entity = e.create(player().serverLevel());
                    if (!(entity instanceof net.minecraft.world.entity.Mob mob)) return false;
                    mob.setNoAi(true);
                    mob.moveTo(PAD.getX() + 0.5, PAD.getY(), PAD.getZ() - 6.5);
                    boolean ok = player().serverLevel().addFreshEntity(mob);
                    mob.discard();
                    return ok;
                }));
            }
        }
    }

    static void keys() {
        keys(true);
        com.pyding.trove.TroveConfig.KEYS_OBTAINABLE.set(false);
        keys(false);
        com.pyding.trove.TroveConfig.KEYS_OBTAINABLE.set(true);
    }

    static void keys(boolean expected) {
        for (String table : List.of("gameplay/piglin_bartering", "chests/desert_pyramid", "chests/buried_treasure", "chests/bastion_treasure", "chests/stronghold_library", "chests/end_city_treasure", "chests/village/village_weaponsmith", "chests/village/village_toolsmith", "chests/pillager_outpost", "chests/trial_chambers/reward",
                "entities/vindicator", "entities/wither_skeleton",
                "entities/husk", "entities/drowned", "entities/piglin_brute", "entities/witch", "entities/pillager")) {
            String result = server(() -> {
                ServerLevel level = player().serverLevel();
                var loot = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, net.minecraft.resources.ResourceLocation.withDefaultNamespace(table)));
                var builder = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
                        .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, player())
                        .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, player().position())
                        .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE, level.damageSources().playerAttack(player()))
                        .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.LAST_DAMAGE_PLAYER, player());
                var params = builder.create(new net.minecraft.world.level.storage.loot.parameters.LootContextParamSet.Builder()
                        .optional(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY).optional(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN)
                        .optional(net.minecraft.world.level.storage.loot.parameters.LootContextParams.DAMAGE_SOURCE).optional(net.minecraft.world.level.storage.loot.parameters.LootContextParams.LAST_DAMAGE_PLAYER).build());
                var found = new java.util.TreeMap<String, Integer>();
                for (int i = 0; i < (expected ? 5000 : 2000); i++) loot.getRandomItems(params, s -> {
                    if (s.getItem() instanceof com.pyding.trove.item.TroveKeyItem key) found.merge(key.type.getSerializedName(), 1, Integer::sum);
                });
                return found.toString();
            });
            check(table + " keys, expected " + expected + ": " + result, !result.equals("{}") == expected);
        }
        var trades = net.minecraft.world.entity.npc.VillagerTrades.TRADES;
        for (var profession : List.of(net.minecraft.world.entity.npc.VillagerProfession.CLERIC, net.minecraft.world.entity.npc.VillagerProfession.FISHERMAN, net.minecraft.world.entity.npc.VillagerProfession.CARTOGRAPHER, net.minecraft.world.entity.npc.VillagerProfession.WEAPONSMITH)) {
            check("master " + profession + " sells a key " + expected, expected == server(() -> java.util.Arrays.stream(trades.get(profession).get(5)).map(t -> t.getOffer(player(), player().getRandom()))
                    .anyMatch(o -> o != null && o.getResult().getItem() instanceof com.pyding.trove.item.TroveKeyItem)));
        }
        check("wandering trader sells a key " + expected, expected == server(() -> java.util.Arrays.stream(net.minecraft.world.entity.npc.VillagerTrades.WANDERING_TRADER_TRADES.get(2)).map(t -> t.getOffer(player(), player().getRandom()))
                .anyMatch(o -> o != null && o.getResult().getItem() instanceof com.pyding.trove.item.TroveKeyItem)));
    }

    static void arena() {
        try {
            Class<?> fight = Class.forName("com.pyding.trove.client.screen.ArenaFight"), style = Class.forName("com.pyding.trove.client.screen.ArenaFight$Style");
            Method choose = fight.getDeclaredMethod("choose", long.class, style.arrayType(), int.class);
            choose.setAccessible(true);
            var random = net.minecraft.util.RandomSource.create(11);
            var ends = new java.util.ArrayList<Float>();
            long worst = 0, total = 0;
            int wrong = 0, games = 200;
            for (int i = 0; i < games; i++) {
                Object styles = java.lang.reflect.Array.newInstance(style, 8);
                for (int n = 0; n < 8; n++) java.lang.reflect.Array.set(styles, n, style.getEnumConstants()[random.nextInt(4) == 0 ? 1 + random.nextInt(2) : 0]);
                int winner = random.nextInt(8);
                long t = System.nanoTime();
                Object chosen = choose.invoke(null, random.nextLong(), styles, winner);
                t = (System.nanoTime() - t) / 1000000;
                worst = Math.max(worst, t);
                total += t;
                var w = fight.getDeclaredField("winner");
                w.setAccessible(true);
                var e = fight.getDeclaredField("end");
                e.setAccessible(true);
                if (w.getInt(chosen) != winner) wrong++;
                ends.add(e.getFloat(chosen));
            }
            java.util.Collections.sort(ends);
            check("arena " + games + " fights, wrong winners " + wrong + ", length min " + ends.getFirst() + " median " + ends.get(games / 2) + " max " + ends.getLast() + ", ms average " + total / games + " worst " + worst,
                    wrong == 0 && ends.getLast() < 33);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
        List<Reward> items = List.of(new Reward(new ItemStack(Items.DIAMOND_SWORD), LootRarity.RARE), new Reward(new ItemStack(Items.NETHERITE_AXE), LootRarity.EPIC), new Reward(new ItemStack(Items.BOW), LootRarity.COMMON),
                new Reward(new ItemStack(Items.SHIELD), LootRarity.COMMON), new Reward(new ItemStack(Items.DIAMOND_CHESTPLATE), LootRarity.RARE), new Reward(new ItemStack(Items.TOTEM_OF_UNDYING), LootRarity.EPIC),
                new Reward(new ItemStack(Items.GOLDEN_HELMET), LootRarity.COMMON), new Reward(new ItemStack(Items.MACE), LootRarity.LEGENDARY));
        double[] times = new double[34];
        for (int i = 0; i < times.length; i++) times[i] = 0.5 + i * 0.93;
        client(() -> MC.gameMode.setLocalMode(GameType.CREATIVE));
        play(() -> new OpenGamePayload(PAD.above(50), ChestType.WEAPON, 21, items, 0, Optional.empty(), Optional.empty(), 0), "arena", times);
        play(() -> create(ChestType.WEAPON), "arena_random", 1.0, 3.2, 4.5, 6, 8, 10, 12, 14, 16, 18, 20, 22);
        play(() -> create(ChestType.WEAPON), "arena_second", 1.0, 5, 9, 13);
    }

    static void pad() {
        server(() -> {
            ServerLevel level = MC.getSingleplayerServer().overworld();
            for (BlockPos p : BlockPos.betweenClosed(PAD.offset(-10, -1, -10), PAD.offset(10, -1, 10))) level.setBlockAndUpdate(p, net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState());
            player().teleportTo(level, PAD.getX() + 0.5, PAD.getY(), PAD.getZ() + 5.5, 180, 20);
            return 0;
        });
        sleep(2);
    }

    static void play(Supplier<OpenGamePayload> game, String name, double... times) {
        server(() -> {
            PacketDistributor.sendToPlayer(player(), game.get());
            return 0;
        });
        while (MC.screen == null) sleep(0.02);
        long start = System.currentTimeMillis();
        for (double t : times) {
            if (t < 0) {
                client(() -> {
                    Window w = MC.getWindow();
                    int px = Math.min(w.getWidth() / 320, w.getHeight() / 180);
                    double gui = w.getGuiScale();
                    MC.screen.mouseClicked(((w.getWidth() - 320 * px) / 2.0 + 259 * px) / gui, ((w.getHeight() - 180 * px) / 2.0 + 60 * px) / gui, 0);
                });
                start = System.currentTimeMillis();
                continue;
            }
            sleep(Math.max(0, t - (System.currentTimeMillis() - start) / 1000.0));
            shot(name + "_" + String.format(java.util.Locale.ROOT, "%.1f", t));
        }
        for (int i = 0; i < 400 && MC.screen != null; i++) sleep(0.1);
        check(name + " closes by itself", MC.screen == null);
    }

    static Reward reward(ChestType type, LootRarity rarity) {
        return LootManager.get(type).entries().stream().filter(e -> e.rarity() == rarity).findFirst().map(e -> new Reward(e.stack().copyWithCount(e.max()), e.rarity())).orElseThrow();
    }

    static OpenGamePayload create(ChestType type) {
        return GameSession.create(PAD.above(50), type, player());
    }

    static OpenGamePayload tycoon(int position) {
        BoardData board = player().getData(ModRegistry.BOARD);
        if (!board.isReady()) board = BoardData.create(LootManager.get(ChestType.TYCOON), player().getRandom());
        player().setData(ModRegistry.BOARD, board.at(position));
        return create(ChestType.TYCOON);
    }

    static void screens() {
        play(() -> create(ChestType.WATER), "water", 0.7, 1.6, 3.4, 6, 9);
        play(() -> create(ChestType.DESERT), "desert", 1.0, 2.3, 2.9, 7, 12);
        play(() -> {
            Reward r = reward(ChestType.CASINO, LootRarity.EPIC);
            return new OpenGamePayload(PAD.above(50), ChestType.CASINO, 5, List.of(r, r, r), 5, Optional.empty(), Optional.empty(), 0);
        }, "casino_jackpot", 0.8, -1, 0.2, 1.2, 2.6, 6);
        play(() -> create(ChestType.CASINO), "casino", 0.6, -1, 5.5);
        play(() -> new OpenGamePayload(PAD.above(50), ChestType.MAGIC, 7, List.of(reward(ChestType.MAGIC, LootRarity.LEGENDARY)), 0, Optional.empty(), Optional.empty(), 0),
                "magic", 0.8, 1.6, 2.4, 2.8, 3.8, 4.8, 5.5, 7.5);
        play(() -> create(ChestType.MAGIC), "magic_random", 2.8, 7.5);
        board();
    }

    static void board() {
        play(() -> tycoon(0), "tycoon", 0.3, 1.4, 2.4, 3.0, 4.5);
        play(() -> tycoon(BoardData.FORKS[0]), "tycoon_a", 4.6, 5.6, 6.4);
        play(() -> tycoon(BoardData.FORKS[1]), "tycoon_b", 4.4, 5.8, 6.5, 8);
        play(() -> tycoon(BoardData.FORKS[2]), "tycoon_c", 4.4, 5.6);
        play(() -> tycoon(BoardData.RING - 1), "tycoon_lap", 4.1, 5.0);
        play(() -> tycoon(17), "tycoon_side", 4.1, 7.5);
    }

    static void loot() {
        for (ChestType type : ChestType.values()) {
            ChestLoot loot = LootManager.get(type);
            var random = net.minecraft.util.RandomSource.create(7);
            int rolls = 300000;
            int[] seen = new int[LootRarity.values().length];
            for (int i = 0; i < rolls; i++) seen[loot.roll(random).rarity().ordinal()]++;
            boolean fits = true;
            StringBuilder text = new StringBuilder();
            for (LootRarity rarity : LootRarity.values()) {
                double share = seen[rarity.ordinal()] / (double) rolls;
                fits &= Math.abs(share - loot.chanceOf(rarity)) < 0.004;
                text.append(String.format(java.util.Locale.ROOT, " %s %.2f%%/%.2f%%", rarity.key, share * 100, loot.chanceOf(rarity) * 100));
            }
            check(type + " categories" + text, fits);
            String result = server(() -> {
                int dry = 0, longest = 0, legendary = 0, guaranteed = 0, opens = 6000;
                for (int i = 0; i < opens; i++) {
                    boolean won = GameSession.prizes(GameSession.create(PAD.above(50), type, player())).stream().anyMatch(r -> r.rarity() == LootRarity.LEGENDARY);
                    dry++;
                    longest = Math.max(longest, dry);
                    if (!won) continue;
                    legendary++;
                    if (dry == 64) guaranteed++;
                    dry = 0;
                }
                return longest + " longest wait, legendary openings " + legendary * 100F / opens + "%, on the 64th " + guaranteed;
            });
            check(type + " guarantee: " + result, result.startsWith("64 ") || type == ChestType.TYCOON && Integer.parseInt(result.split(" ")[0]) <= 64);
        }
    }

    static class ItemScreen extends Screen {
        ItemScreen() {
            super(Component.empty());
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            super.render(g, mouseX, mouseY, partialTick);
            int i = 0;
            for (ChestType type : ChestType.values()) {
                ItemStack sealed = new ItemStack(ModRegistry.CHEST_ITEMS.get(type).get());
                sealed.set(ModRegistry.SEALED.get(), true);
                g.renderItem(new ItemStack(ModRegistry.CHEST_ITEMS.get(type).get()), 10 + i * 20, 4);
                g.renderItem(new ItemStack(ModRegistry.KEYS.get(type).get()), 120 + i * 20, 4);
                if (i++ > 0) continue;
                g.renderTooltip(font, new ItemStack(ModRegistry.KEYS.get(type).get()), 0, 50);
                g.renderTooltip(font, new ItemStack(ModRegistry.CHEST_ITEMS.get(type).get()), 0, 110);
                g.renderTooltip(font, sealed, 0, 170);
            }
        }
    }

    static class TooltipScreen extends Screen {
        final List<Either<FormattedText, TooltipComponent>> lines = new ArrayList<>();

        TooltipScreen(ChestType type, String method, Object... args) throws Exception {
            super(Component.empty());
            Class<?> c = Class.forName("com.pyding.trove.client.tooltip.TooltipEvents");
            lines.add(Either.left(type.displayName()));
            for (Method m : c.getDeclaredMethods()) {
                if (!m.getName().equals(method)) continue;
                m.setAccessible(true);
                Object[] all = new Object[args.length + 2];
                all[0] = lines;
                all[1] = type;
                System.arraycopy(args, 0, all, 2, args.length);
                m.invoke(null, all);
            }
        }

        @Override
        public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            super.render(g, mouseX, mouseY, partialTick);
            g.renderComponentTooltipFromElements(font, lines, 4, 20, ItemStack.EMPTY);
        }
    }

    static void tooltips() throws Exception {
        for (ChestType type : ChestType.values()) {
            for (String mode : List.of("loot", "where")) {
                TooltipScreen screen = mode.equals("loot") ? new TooltipScreen(type, mode) : new TooltipScreen(type, mode, 8);
                client(() -> MC.setScreen(screen));
                sleep(0.4);
                shot("tooltip_" + type.getSerializedName() + "_" + mode);
            }
        }
        client(() -> MC.setScreen(new ItemScreen()));
        sleep(0.4);
        shot("tooltip_plain");
        client(() -> {
            MC.setScreen(null);
            CreativeModeInventoryScreen screen = new CreativeModeInventoryScreen(MC.player, MC.player.connection.enabledFeatures(), true);
            MC.setScreen(screen);
        });
        sleep(0.5);
        client(() -> {
            try {
                Method select = CreativeModeInventoryScreen.class.getDeclaredMethod("selectTab", net.minecraft.world.item.CreativeModeTab.class);
                select.setAccessible(true);
                select.invoke(MC.screen, ModRegistry.TAB.get());
                for (Method m : CreativeModeInventoryScreen.class.getDeclaredMethods()) {
                    if (m.getName().equals("setCurrentPage")) {
                        for (var page : pages((CreativeModeInventoryScreen) MC.screen)) {
                            if (page.getVisibleTabs().contains(ModRegistry.TAB.get())) m.invoke(MC.screen, page);
                        }
                    }
                }
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        });
        sleep(0.5);
        shot("creative_tab");
        client(() -> MC.setScreen(null));
    }

    @SuppressWarnings("unchecked")
    static List<net.neoforged.neoforge.client.gui.CreativeTabsScreenPage> pages(CreativeModeInventoryScreen screen) throws ReflectiveOperationException {
        var f = CreativeModeInventoryScreen.class.getDeclaredField("pages");
        f.setAccessible(true);
        return (List<net.neoforged.neoforge.client.gui.CreativeTabsScreenPage>) f.get(screen);
    }

    static TroveChestBlockEntity place(ChestType type, BlockPos pos, boolean sealed) {
        ServerLevel level = MC.getSingleplayerServer().overworld();
        level.setBlockAndUpdate(pos, ModRegistry.CHESTS.get(type).get().defaultBlockState().setValue(TroveChestBlock.FACING, Direction.SOUTH).setValue(TroveChestBlock.SEALED, sealed));
        return (TroveChestBlockEntity) level.getBlockEntity(pos);
    }

    static void use(BlockPos pos) {
        client(() -> MC.gameMode.useItemOn(MC.player, InteractionHand.MAIN_HAND, new BlockHitResult(pos.getCenter(), Direction.SOUTH, pos, false)));
    }

    static void storage() {
        pad();
        int x = -4;
        for (ChestType type : ChestType.values()) {
            BlockPos pos = PAD.offset(x, 0, 1);
            x += 2;
            server(() -> place(type, pos, false));
        }
        sleep(1);
        shot("chests_closed");
        BlockPos pos = PAD.offset(-4, 0, 1);
        server(() -> {
            player().getInventory().clearContent();
            for (int i = 0; i < 12; i++) player().getInventory().add(new ItemStack(Items.SAND, 64));
            player().getInventory().add(new ItemStack(Items.DIAMOND_SWORD));
            player().getInventory().add(new ItemStack(Items.STICK, 64));
            player().getInventory().add(new ItemStack(Items.STICK, 64));
            return 0;
        });
        sleep(0.5);
        client(() -> MC.player.getInventory().selected = 8);
        sleep(0.3);
        use(pos);
        sleep(1);
        check("storage screen opens", MC.screen != null && MC.player.containerMenu.slots.size() == 90);
        client(() -> {
            for (int slot = 54; slot < 90; slot++) MC.gameMode.handleInventoryMouseClick(MC.player.containerMenu.containerId, slot, 0, ClickType.QUICK_MOVE, MC.player);
        });
        sleep(0.7);
        shot("storage_desert");
        TroveChestBlockEntity be = server(() -> (TroveChestBlockEntity) player().level().getBlockEntity(pos));
        check("sand 512 + 256", be.inventory().getStackInSlot(0).getCount() == 512 && server(() -> count(be)) == 768);
        check("sticks do not merge above 64", java.util.stream.IntStream.range(0, 54).allMatch(i -> !be.inventory().getStackInSlot(i).is(Items.STICK) || be.inventory().getStackInSlot(i).getCount() == 64));
        client(() -> MC.gameMode.handleInventoryMouseClick(MC.player.containerMenu.containerId, 0, 0, ClickType.PICKUP, MC.player));
        sleep(0.4);
        check("left click takes one stack, " + be.inventory().getStackInSlot(0).getCount() + " left", server(() -> player().containerMenu.getCarried().getCount() == 64 && be.inventory().getStackInSlot(0).getCount() == 448));
        client(() -> MC.gameMode.handleInventoryMouseClick(MC.player.containerMenu.containerId, 0, 0, ClickType.PICKUP, MC.player));
        sleep(0.4);
        check("click puts it back", be.inventory().getStackInSlot(0).getCount() == 512);
        client(() -> MC.gameMode.handleInventoryMouseClick(MC.player.containerMenu.containerId, 0, 0, ClickType.QUICK_MOVE, MC.player));
        sleep(0.6);
        int inPlayer = server(() -> player().getInventory().countItem(Items.SAND));
        int inChest = server(() -> count(be));
        check("shift click out keeps the total: player " + inPlayer + ", chest " + inChest, inPlayer + inChest == 768 && inPlayer == 512);
        client(() -> {
            for (int slot = 54; slot < 90; slot++) MC.gameMode.handleInventoryMouseClick(MC.player.containerMenu.containerId, slot, 0, ClickType.QUICK_MOVE, MC.player);
        });
        sleep(0.6);
        check("save and load keep big stacks", server(() -> {
            var tag = be.saveWithoutMetadata(player().registryAccess());
            be.inventory().setStackInSlot(0, ItemStack.EMPTY);
            be.loadWithComponents(tag, player().registryAccess());
            return count(be) == 768;
        }));
        check("hopper style insert/extract", server(() -> {
            var handler = player().level().getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, pos, Direction.UP);
            ItemStack rest = ItemHandlerHelper.insertItem(handler, new ItemStack(Items.SAND, 64), false);
            boolean ok = rest.isEmpty() && count(be) == 832;
            for (int i = 0; i < 54; i++) if (handler.getStackInSlot(i).is(Items.SAND)) return ok && handler.extractItem(i, 64, false).getCount() == 64 && count(be) == 768;
            return false;
        }));
        shot("chest_open_desert");
        client(() -> MC.player.closeContainer());
        for (ChestType type : List.of(ChestType.WATER, ChestType.CASINO, ChestType.MAGIC, ChestType.TYCOON)) {
            use(PAD.offset(-4 + type.ordinal() * 2, 0, 1));
            sleep(0.8);
            shot("storage_" + type.getSerializedName());
            client(() -> MC.player.closeContainer());
            sleep(0.2);
        }
        server(() -> {
            for (ChestType type : ChestType.values()) ((TroveChestBlockEntity) player().level().getBlockEntity(PAD.offset(-4 + type.ordinal() * 2, 0, 1))).addViewer();
            return 0;
        });
        for (double t : new double[]{0.25, 1.5}) {
            sleep(t);
            shot("chests_opening_" + t);
        }
        server(() -> {
            player().setGameMode(GameType.SURVIVAL);
            player().level().destroyBlock(pos, true, player());
            return 0;
        });
        sleep(0.5);
        check("breaking drops everything", server(() -> {
            int sand = 0, chest = 0;
            for (ItemEntity e : player().level().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(6))) {
                if (e.getItem().is(Items.SAND)) sand += e.getItem().getCount();
                if (e.getItem().is(ModRegistry.CHEST_ITEMS.get(ChestType.DESERT).get())) chest++;
            }
            sand += player().getInventory().countItem(Items.SAND);
            chest += player().getInventory().countItem(ModRegistry.CHEST_ITEMS.get(ChestType.DESERT).get());
            TroveDev.LOGGER.info("CHECK dropped sand {} chest {}", sand, chest);
            player().setGameMode(GameType.CREATIVE);
            return sand == 768 && chest == 1;
        }));
        command("kill @e[type=item]");
        server(() -> {
            for (BlockPos p : BlockPos.betweenClosed(PAD.offset(-5, 0, 1), PAD.offset(5, 0, 1))) player().level().removeBlock(p.immutable(), false);
            player().getInventory().clearContent();
            return 0;
        });
        command("kill @e[type=item]");
    }

    static int count(TroveChestBlockEntity be) {
        int n = 0;
        for (int i = 0; i < 54; i++) if (be.inventory().getStackInSlot(i).is(Items.SAND)) n += be.inventory().getStackInSlot(i).getCount();
        return n;
    }

    static void clickCanvas(double x, double y) {
        client(() -> {
            Window w = MC.getWindow();
            int px = Math.min(w.getWidth() / 320, w.getHeight() / 180);
            MC.screen.mouseClicked(((w.getWidth() - 320 * px) / 2.0 + x * px) / w.getGuiScale(), ((w.getHeight() - 180 * px) / 2.0 + y * px) / w.getGuiScale(), 0);
        });
    }

    static void giveKeys(ChestType type, int count) {
        server(() -> {
            player().getInventory().clearContent();
            player().getInventory().setItem(0, ModRegistry.key(type).copyWithCount(count));
            return 0;
        });
        client(() -> MC.player.getInventory().selected = 0);
        sleep(0.3);
    }

    static int keysLeft(ChestType type) {
        return server(() -> player().getInventory().countItem(ModRegistry.KEYS.get(type).get()));
    }

    static int prizes(ChestType type) {
        return server(() -> (int) player().getInventory().items.stream().filter(s -> !s.isEmpty() && !s.is(ModRegistry.KEYS.get(type).get())).count());
    }

    static void series() {
        for (ChestType type : ChestType.values()) {
            if (!System.getProperty("trove.chests", "").isEmpty() && !System.getProperty("trove.chests").contains(type.getSerializedName())) continue;
            String name = type.getSerializedName();
            TroveChestBlockEntity be = server(() -> {
                player().setGameMode(GameType.SURVIVAL);
                return place(type, PAD.offset(0, 0, 1), true);
            });
            giveKeys(type, 4);
            use(be.getBlockPos());
            for (int i = 0; i < 100 && MC.screen == null; i++) sleep(0.05);
            check(name + " opened, 3 keys left", MC.screen != null && keysLeft(type) == 3);
            sleep(1);
            var first = MC.screen;
            if (type == ChestType.CASINO) clickCanvas(259, 60);
            sleep(0.6);
            shot("series_" + name + "_start");
            java.lang.reflect.Method offering;
            try {
                offering = com.pyding.trove.client.screen.MinigameScreen.class.getDeclaredMethod("isOffering");
                offering.setAccessible(true);
                for (int i = 0; i < 400 && !(boolean) offering.invoke(MC.screen); i++) sleep(0.1);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
            sleep(2.5);
            shot("series_" + name + "_offer");
            check(name + " waits for the player", MC.screen == first && keysLeft(type) == 3);
            clickCanvas(120, 170);
            for (int i = 0; i < 60 && MC.screen == first; i++) sleep(0.05);
            check(name + " second game in the same screen, prize given", MC.screen != null && MC.screen != first && keysLeft(type) == 2 && prizes(type) > 0);
            var second = MC.screen;
            clickCanvas(290, 160);
            sleep(1);
            shot("series_" + name + "_auto");
            for (int i = 0; i < 500 && MC.screen == second; i++) sleep(0.1);
            check(name + " auto started the third game", MC.screen != null && keysLeft(type) == 1);
            sleep(0.5);
            int before = prizes(type);
            int total = server(() -> player().getInventory().items.stream().mapToInt(ItemStack::getCount).sum());
            client(() -> MC.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE, 0, 0));
            sleep(0.4);
            check(name + " Esc closes and pays at once, key kept, slots " + before + " to " + prizes(type), MC.screen == null && keysLeft(type) == 1
                    && server(() -> player().getInventory().items.stream().mapToInt(ItemStack::getCount).sum()) > total);
            sleep(4.5);
            check(name + " chest is free again", server(() -> !be.isBusy()));
        }
    }

    static void lid() {
        TroveChestBlockEntity be = server(() -> {
            player().getInventory().clearContent();
            return place(ChestType.WATER, PAD.offset(0, 0, 1), false);
        });
        for (boolean shift : new boolean[]{true, true, false}) {
            server(() -> {
                be.openStorage(player(), shift);
                return 0;
            });
            sleep(1.2);
            check("storage opened", MC.screen != null);
            client(() -> MC.player.closeContainer());
            sleep(1.8);
            var seen = ((TroveChestBlockEntity) MC.level.getBlockEntity(be.getBlockPos())).anim();
            shot("lid_" + (shift ? "held" : "closed"));
            check("lid after " + (shift ? "shift" : "normal") + " close: " + seen, seen == (shift ? com.pyding.trove.block.ChestAnim.IDLE_OPEN : com.pyding.trove.block.ChestAnim.IDLE_CLOSED));
        }
    }

    static void flow() {
        for (ChestType type : ChestType.values()) {
            if (!System.getProperty("trove.chests", "").isEmpty() && !System.getProperty("trove.chests").contains(type.getSerializedName())) continue;
            command("kill @e[type=!player]");
            command("effect give @a minecraft:resistance infinite 255 true");
            TroveChestBlockEntity be = server(() -> {
                TroveChestBlockEntity b = place(type, PAD.offset(0, 0, 1), true);
                player().getInventory().clearContent();
                player().setGameMode(GameType.SURVIVAL);
                b.guardians().arm(9);
                return b;
            });
            sleep(1.5);
            List<LivingEntity> mobs = server(() -> guardians());
            TroveDev.LOGGER.info("CHECK {} guardians: {}", type, server(() -> mobs.stream().map(m -> BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).toString()).toList()));
            check(type + " guardians spawned " + mobs.size(), mobs.size() >= 5 && be.isProtected());
            shot("guardians_" + type.getSerializedName());
            for (int wave = 0; wave < 20 && be.isProtected(); wave++) {
                server(() -> {
                    guardians().forEach(m -> m.hurt(m.damageSources().genericKill(), Float.MAX_VALUE));
                    return 0;
                });
                sleep(0.5);
            }
            sleep(0.5);
            check(type + " cleared, key dropped", server(() -> !be.isProtected() && hasKey(type)));
            command("kill @e[type=!player]");
            server(() -> {
                player().getInventory().clearContent();
                player().getInventory().setItem(0, ModRegistry.key(type));
                return 0;
            });
            sleep(0.3);
            TroveDev.LOGGER.info("CHECK after the fight the player is at {}, health {}, effects {}", player().position(), player().getHealth(), player().getActiveEffects());
            pad();
            client(() -> MC.player.getInventory().selected = 0);
            sleep(0.3);
            use(be.getBlockPos());
            sleep(0.4);
            check(type + " key consumed, chest busy", server(() -> be.isBusy() && !player().getInventory().contains(ModRegistry.key(type))));
            sleep(0.6);
            shot("opening_" + type.getSerializedName());
            for (int i = 0; i < 100 && MC.screen == null; i++) sleep(0.05);
            check(type + " minigame opened " + (MC.screen == null ? null : MC.screen.getClass().getSimpleName()), MC.screen != null);
            if (type == ChestType.CASINO) {
                sleep(1);
                client(() -> {
                    Window w = MC.getWindow();
                    int px = Math.min(w.getWidth() / 320, w.getHeight() / 180);
                    MC.screen.mouseClicked(((w.getWidth() - 320 * px) / 2.0 + 259 * px) / w.getGuiScale(), ((w.getHeight() - 180 * px) / 2.0 + 60 * px) / w.getGuiScale(), 0);
                });
            }
            check(type + " no prize before the end", server(() -> player().getInventory().isEmpty()));
            for (int i = 0; i < 600 && MC.screen != null; i++) sleep(0.1);
            sleep(0.3);
            check(type + " prize: " + server(() -> player().getInventory().items.stream().filter(s -> !s.isEmpty()).toList().toString()), server(() -> !player().getInventory().isEmpty()));
            sleep(4);
            check(type + " closed again", server(() -> !be.isBusy()));
            server(() -> {
                player().level().destroyBlock(be.getBlockPos(), true, player());
                return 0;
            });
            sleep(0.3);
            check(type + " drops as storage", server(() -> {
                for (ItemEntity e : player().level().getEntitiesOfClass(ItemEntity.class, new AABB(PAD).inflate(8))) if (e.getItem().is(ModRegistry.CHEST_ITEMS.get(type).get())) return !e.getItem().has(ModRegistry.SEALED.get());
                return player().getInventory().countItem(ModRegistry.CHEST_ITEMS.get(type).get()) == 1;
            }));
        }
        server(() -> {
            player().setGameMode(GameType.CREATIVE);
            return 0;
        });
        command("kill @e[type=!player]");
    }

    static List<LivingEntity> guardians() {
        return player().serverLevel().getEntitiesOfClass(LivingEntity.class, new AABB(PAD).inflate(40), e -> e.getPersistentData().contains(GuardianEncounter.GUARD_TAG) && e.isAlive());
    }

    static boolean hasKey(ChestType type) {
        for (ItemEntity e : player().level().getEntitiesOfClass(ItemEntity.class, new AABB(PAD).inflate(40))) if (e.getItem().is(ModRegistry.KEYS.get(type).get())) return true;
        return player().getInventory().contains(ModRegistry.key(type));
    }

    static void structures() {
        command("effect give @a minecraft:night_vision infinite 0 true");
        for (DungeonKind kind : DungeonKind.values()) {
            if (!System.getProperty("trove.chests", "").isEmpty() && !System.getProperty("trove.chests").contains(kind.getSerializedName())) continue;
            for (ResourceKey<Level> dim : ServerScript.dims(kind)) {
                String name = "dungeon_" + kind.getSerializedName() + (dim == Level.END ? "_end" : "");
                ServerLevel level = server(() -> MC.getSingleplayerServer().getLevel(dim));
                BlockPos found = server(() -> ServerScript.locate(level, kind, dim == Level.END ? new BlockPos(1500, 64, 0) : BlockPos.ZERO, 80));
                check(name + " found at " + found, found != null);
                if (found == null) continue;
                BlockPos chest = server(() -> {
                    int cx = (found.getX() >> 4 << 4) + 8, cz = (found.getZ() >> 4 << 4) + 8;
                    for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) level.getChunk((cx >> 4) + dx, (cz >> 4) + dz);
                    for (BlockPos p : BlockPos.betweenClosed(cx - 24, level.getMinBuildHeight(), cz - 24, cx + 24, level.getMaxBuildHeight() - 1, cz + 24)) {
                        if (level.getBlockState(p).getBlock() instanceof TroveChestBlock) return p.immutable();
                    }
                    return null;
                });
                check(name + " chest at " + chest, chest != null);
                if (chest == null) continue;
                server(() -> {
                    player().setGameMode(GameType.SPECTATOR);
                    return 0;
                });
                Vec3 c = chest.getCenter();
                look(level, kind == DungeonKind.MAGIC_TOWER ? c.add(34, 24, 34) : c.add(24, 14, 24), c.add(0, kind == DungeonKind.MAGIC_TOWER ? 14 : -2, 0));
                sleep(kind == DungeonKind.MAGIC_TOWER || kind == DungeonKind.TYCOON_VILLA || kind == DungeonKind.TYCOON_BANK ? 12 : 4);
                shot(name + "_outside");
                if (kind == DungeonKind.TYCOON_BANK) {
                    look(level, c.add(9, 17, 13), c.add(0, 15, 0));
                    sleep(2);
                    shot(name + "_roof");
                }
                int expected = switch (kind) {
                    case DESERT_TOMB -> 12;
                    case MAGIC_TOWER -> 35;
                    case GLADIATOR_ARENA -> -1;
                    case TYCOON_VILLA -> 15;
                    case TYCOON_BANK -> 21;
                    default -> -1;
                };
                if (expected > 0) {
                    int top = server(() -> level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, chest.getX(), chest.getZ()) - 1 - chest.getY());
                    check(name + " top is " + top + " above the chest, expected " + expected, top == expected || top == expected + 1);
                }
                look(level, c.add(-7, 4, 6), c);
                sleep(1.5);
                shot(name + "_inside");
                if (kind == DungeonKind.SUNKEN_TEMPLE) {
                    long dry = server(() -> BlockPos.betweenClosedStream(chest.offset(-10, -1, -10), chest.offset(10, 10, 10)).filter(p -> p.distToCenterSqr(c.x, c.y - 1, c.z) < 100 && level.getBlockState(p).isAir()).count());
                    check(name + " air blocks inside: " + dry, dry == 0);
                }
                look(level, c.add(1.5, 1.6, 7.5), c.add(0, 1, 0));
                sleep(1);
                shot(name + "_inside2");
                String spots = server(() -> {
                    try {
                        var guard = new GuardianEncounter((TroveChestBlockEntity) level.getBlockEntity(chest));
                        guard.arm(kind.roomRadius);
                        Method find = GuardianEncounter.class.getDeclaredMethod("findSpot", ServerLevel.class, net.minecraft.world.entity.Mob.class, net.minecraft.util.RandomSource.class);
                        find.setAccessible(true);
                        int bad = 0, total = 0;
                        for (EntityType<?> type : com.pyding.trove.guard.GuardianList.roll(kind.chest, 300, level.random)) {
                            if (!(type.create(level) instanceof net.minecraft.world.entity.Mob mob)) continue;
                            mob.moveTo((Vec3) find.invoke(guard, level, mob, level.random));
                            total++;
                            if (mob.isInWall() || !level.noCollision(mob)) bad++;
                        }
                        return bad + " bad spots of " + total;
                    } catch (ReflectiveOperationException e) {
                        throw new IllegalStateException(e);
                    }
                });
                check(name + " " + spots, spots.startsWith("0 "));
                command("effect give @a minecraft:resistance infinite 255 true");
                command("effect give @a minecraft:water_breathing infinite 0 true");
                server(() -> {
                    player().setGameMode(GameType.SURVIVAL);
                    return 0;
                });
                sleep(1.5);
                shot(name + "_fight");
                String fight = server(() -> {
                    List<LivingEntity> mobs = level.getEntitiesOfClass(LivingEntity.class, new AABB(chest).inflate(30), e -> e.getPersistentData().contains(GuardianEncounter.GUARD_TAG));
                    long inside = mobs.stream().filter(m -> m.position().distanceTo(c) < 13).count();
                    mobs.stream().filter(m -> m.isInWall()).forEach(m -> TroveDev.LOGGER.info("CHECK in wall: {} noPhysics {} at {}", EntityType.getKey(m.getType()), m.noPhysics, m.position().subtract(c)));
                    long stuck = mobs.stream().filter(m -> m.isInWall() && m.getType() != EntityType.VEX).count();
                    mobs.forEach(m -> m.hurt(m.damageSources().genericKill(), Float.MAX_VALUE));
                    return mobs.size() + " guardians, " + inside + " near, " + stuck + " in walls";
                });
                check(name + " " + fight, !fight.startsWith("0") && fight.endsWith(" 0 in walls"));
                sleep(1);
                check(name + " key after the fight", server(() -> level.getEntitiesOfClass(ItemEntity.class, new AABB(chest).inflate(30)).stream().anyMatch(e -> e.getItem().is(ModRegistry.KEYS.get(kind.chest).get()))
                        || player().getInventory().contains(ModRegistry.key(kind.chest))));
            }
        }
    }

    static void weapon() {
        TroveChestBlockEntity be = server(() -> {
            player().getInventory().clearContent();
            player().teleportTo(PAD.getX() + 1.7, PAD.getY(), PAD.getZ() + 3.6);
            player().connection.teleport(PAD.getX() + 1.7, PAD.getY(), PAD.getZ() + 3.6, 152, 22);
            return place(ChestType.WEAPON, PAD.offset(0, 0, 1), false);
        });
        client(() -> MC.options.hideGui = true);
        sleep(1.5);
        shot("weapon_closed");
        server(() -> {
            be.inventory().insertItem(0, new ItemStack(Items.ARROW, 64), false);
            be.inventory().setStackInSlot(1, new ItemStack(Items.ARROW, 512));
            be.inventory().setStackInSlot(2, new ItemStack(Items.DIAMOND_SWORD));
            be.openStorage(player(), true);
            return 0;
        });
        for (int i = 0; i < 100 && MC.screen == null; i++) sleep(0.02);
        sleep(1);
        shot("weapon_storage");
        client(() -> MC.player.closeContainer());
        sleep(1);
        shot("weapon_open");
        server(() -> {
            player().level().removeBlock(PAD.offset(0, 0, 1), false);
            place(ChestType.WEAPON, PAD.offset(0, 0, 1), true);
            player().setGameMode(GameType.SURVIVAL);
            return 0;
        });
        giveKeys(ChestType.WEAPON, 1);
        sleep(1);
        use(PAD.offset(0, 0, 1));
        for (int i = 1; i <= 5; i++) {
            sleep(0.4);
            if (MC.screen == null) shot("weapon_opening" + i);
        }
        for (int i = 0; i < 400 && (MC.screen == null) == (i < 20); i++) sleep(0.1);
        for (int i = 0; i < 400 && MC.screen != null; i++) sleep(0.1);
        check("weapon prize " + server(() -> player().getInventory().items.stream().filter(x -> !x.isEmpty()).toList().toString()), server(() -> !player().getInventory().isEmpty()));
        client(() -> MC.options.hideGui = false);
    }

    static void gear() {
        for (LootRarity rarity : LootRarity.values()) {
            var ids = LootManager.get(ChestType.WEAPON).entries().stream().filter(e -> e.rarity() == rarity).map(e -> com.pyding.trove.loot.GearKind.of(e.stack()) + " " + BuiltInRegistries.ITEM.getKey(e.stack().getItem())).sorted().toList();
            for (int i = 0; i < ids.size(); i += 40) TroveDev.LOGGER.info("CHECK {} {} {}", rarity, ids.size(), ids.subList(i, Math.min(ids.size(), i + 40)));
        }
    }

    static void natural() {
        ServerLevel level = MC.getSingleplayerServer().overworld();
        for (boolean on : new boolean[]{true, false}) {
            com.pyding.trove.TroveConfig.NATURAL_CHESTS.set(on);
            for (DungeonKind kind : List.of(DungeonKind.GLADIATOR_ARENA, DungeonKind.TYCOON_BANK, DungeonKind.MAGIC_TOWER)) {
                BlockPos found = server(() -> ServerScript.locate(level, kind, new BlockPos(on ? 60000 : -60000, 64, 60000), 40));
                check("natural chests " + on + " " + kind + " " + found, on == (found != null));
            }
        }
        com.pyding.trove.TroveConfig.NATURAL_CHESTS.set(true);
    }

    static void look(ServerLevel level, Vec3 from, Vec3 at) {
        server(() -> {
            Vec3 d = at.subtract(from);
            float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z)), pitch = (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance()));
            player().teleportTo(level, from.x, from.y - 1.62, from.z, yaw, pitch);
            return 0;
        });
    }
}
