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
                case "facade" -> facade();
                case "home" -> home();
                case "weak" -> weak();
                case "toms" -> toms();
                case "delirium" -> delirium();
                case "looks" -> looks();
                case "recall" -> recall();
                case "balance" -> balance();
                case "barrels" -> barrels();
                case "promogui" -> promoGui();
                case "promodungeons" -> promoDungeons();
                case "film" -> PromoFilm.run();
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
        return GameSession.create(PAD.above(50), type, player(), false);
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
                    boolean won = GameSession.prizes(GameSession.create(PAD.above(50), type, player(), false)).stream().anyMatch(r -> r.rarity() == LootRarity.LEGENDARY);
                    dry++;
                    longest = Math.max(longest, dry);
                    if (!won) continue;
                    legendary++;
                    if (dry == 12) guaranteed++;
                    dry = 0;
                }
                return longest + " longest wait, legendary openings " + legendary * 100F / opens + "%, on the 12th " + guaranteed;
            });
            check(type + " guarantee: " + result, result.startsWith("12 ") || type == ChestType.TYCOON && Integer.parseInt(result.split(" ")[0]) <= 12);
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
                    case DESERT_TOMB -> 18;
                    case MAGIC_TOWER -> 34;
                    case GLADIATOR_ARENA -> -1;
                    case TYCOON_VILLA -> 46;
                    case TYCOON_BANK -> 20;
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
            var ids = LootManager.get(ChestType.WEAPON).entries().stream().filter(e -> e.rarity() == rarity).map(e -> BuiltInRegistries.ITEM.getKey(e.stack().getItem()).toString()).sorted().toList();
            for (int i = 0; i < ids.size(); i += 60) TroveDev.LOGGER.info("CHECK {} {} {}", rarity, ids.size(), ids.subList(i, Math.min(ids.size(), i + 60)));
        }
        StringBuilder out = new StringBuilder();
        for (var item : BuiltInRegistries.ITEM) {
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            if (id.startsWith("minecraft:")) continue;
            ItemStack stack = new ItemStack(item);
            var kind = com.pyding.trove.loot.GearKind.of(stack);
            if (kind == null) continue;
            out.append(id).append(' ').append(kind).append(' ').append(stack.getRarity()).append(" dur").append(stack.getMaxDamage());
            for (var m : stack.getAttributeModifiers().modifiers()) out.append(' ').append(m.attribute().unwrapKey().orElseThrow().location().getPath().replace("generic.", "").replace("player.", "")).append('=').append(Math.round(m.modifier().amount() * 100) / 100.0);
            try {
                String tip = stack.getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(MC.level), MC.player, net.minecraft.world.item.TooltipFlag.NORMAL).stream().skip(1).map(net.minecraft.network.chat.Component::getString).filter(t -> !t.isBlank()).collect(java.util.stream.Collectors.joining(" / "));
                out.append(" ## ").append(tip.replace('\n', ' '));
            } catch (RuntimeException e) {
                out.append(" ## ?");
            }
            out.append('\n');
        }
        try {
            java.nio.file.Files.writeString(MC.gameDirectory.toPath().resolve("gear.txt"), out);
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
    }

    static void fullscreen() {
        client(() -> {
            MC.options.guiScale().set(0);
            MC.options.renderDistance().set(16);
            MC.options.fov().set(70);
            if (!MC.getWindow().isFullscreen()) MC.getWindow().toggleFullScreen();
            MC.resizeDisplay();
        });
        sleep(3);
        TroveDev.LOGGER.info("CHECK window {}x{} fullscreen {}", MC.getWindow().getWidth(), MC.getWindow().getHeight(), MC.getWindow().isFullscreen());
    }

    static float duration() {
        try {
            Method method = com.pyding.trove.client.screen.MinigameScreen.class.getDeclaredMethod("duration");
            method.setAccessible(true);
            return (float) method.invoke(MC.screen);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static Reward prize(net.minecraft.world.item.Item item, int count, LootRarity rarity) {
        return new Reward(new ItemStack(item, count), rarity);
    }

    static void promo(String name, Supplier<OpenGamePayload> game) {
        client(() -> MC.player.getInventory().clearContent());
        server(() -> {
            player().getInventory().clearContent();
            PacketDistributor.sendToPlayer(player(), game.get());
            return 0;
        });
        while (MC.screen == null) sleep(0.02);
        long start = System.currentTimeMillis();
        if (name.equals("casino")) {
            sleep(1);
            clickCanvas(259, 60);
            sleep(0.3);
        }
        float end = duration();
        for (double before : new double[]{5, 4, 3.4, 3, 2.6, 2.2, 1.8, 1.4, 1, 0.6}) {
            double wait = end - before - (System.currentTimeMillis() - start) / 1000.0;
            if (wait < 0) continue;
            sleep(wait);
            shot("promo_gui_" + name + "_" + before);
        }
        for (int i = 0; i < 400 && MC.screen != null; i++) sleep(0.1);
    }

    static void promoGui() {
        fullscreen();
        BlockPos at = PAD.above(50);
        promo("desert", () -> new OpenGamePayload(at, ChestType.DESERT, 3, List.of(prize(Items.GOLD_INGOT, 16, LootRarity.COMMON), prize(Items.ENCHANTED_GOLDEN_APPLE, 1, LootRarity.LEGENDARY), prize(Items.DIAMOND, 4, LootRarity.RARE),
                prize(Items.TOTEM_OF_UNDYING, 1, LootRarity.EPIC), prize(Items.EMERALD, 12, LootRarity.COMMON), prize(Items.BONE, 20, LootRarity.COMMON)), 1, Optional.empty(), Optional.empty(), 0));
        promo("water", () -> {
            List<Reward> items = new java.util.ArrayList<>();
            for (int i = 0; i < 11; i++) items.add(LootManager.get(ChestType.WATER).roll(player().getRandom()));
            items.add(prize(Items.TRIDENT, 1, LootRarity.LEGENDARY));
            return new OpenGamePayload(at, ChestType.WATER, 5, items, 11, Optional.empty(), Optional.empty(), 0);
        });
        promo("casino", () -> {
            Reward r = prize(Items.NETHERITE_INGOT, 2, LootRarity.LEGENDARY);
            return new OpenGamePayload(at, ChestType.CASINO, 5, List.of(r, r, r), 5, Optional.empty(), Optional.empty(), 0);
        });
        promo("magic", () -> new OpenGamePayload(at, ChestType.MAGIC, 7, List.of(prize(Items.NETHER_STAR, 1, LootRarity.LEGENDARY)), 0, Optional.empty(), Optional.empty(), 0));
        promo("tycoon", () -> {
            player().setData(ModRegistry.BOARD, BoardData.create(LootManager.get(ChestType.TYCOON), player().getRandom()));
            BoardData board = player().getData(ModRegistry.BOARD);
            int node = 0;
            for (int i = 0; i < 4; i++) node = BoardData.next(node, i == 0);
            board.setCell(node, prize(Items.BEACON, 1, LootRarity.LEGENDARY));
            return new OpenGamePayload(at, ChestType.TYCOON, 9, List.of(board.cell(node)), 0, Optional.of(board.at(0)), Optional.empty(), 4);
        });
        promo("weapon", () -> new OpenGamePayload(at, ChestType.WEAPON, 33, List.of(prize(Items.DIAMOND_SWORD, 1, LootRarity.RARE), prize(Items.BOW, 1, LootRarity.COMMON), prize(Items.MACE, 1, LootRarity.LEGENDARY),
                prize(Items.NETHERITE_CHESTPLATE, 1, LootRarity.EPIC), prize(Items.SHIELD, 1, LootRarity.COMMON), prize(Items.GOLDEN_HELMET, 1, LootRarity.COMMON), prize(Items.NETHERITE_AXE, 1, LootRarity.EPIC),
                prize(Items.TOTEM_OF_UNDYING, 1, LootRarity.EPIC)), 2, Optional.empty(), Optional.empty(), 0));
    }

    static void promoDungeons() {
        fullscreen();
        client(() -> MC.options.hideGui = true);
        command("effect give @a minecraft:water_breathing infinite 0 true");
        server(() -> {
            player().setGameMode(GameType.SPECTATOR);
            return 0;
        });
        for (DungeonKind kind : List.of(DungeonKind.DESERT_TOMB, DungeonKind.SUNKEN_TEMPLE, DungeonKind.INFERNAL_CASINO, DungeonKind.MAGIC_TOWER, DungeonKind.TYCOON_BANK, DungeonKind.GLADIATOR_ARENA)) {
            String name = "promo_" + kind.getSerializedName();
            ServerLevel level = server(() -> MC.getSingleplayerServer().getLevel(ServerScript.dims(kind).getFirst()));
            BlockPos found = server(() -> ServerScript.locate(level, kind, BlockPos.ZERO, 80));
            BlockPos chest = server(() -> {
                int cx = (found.getX() >> 4 << 4) + 8, cz = (found.getZ() >> 4 << 4) + 8;
                for (BlockPos p : BlockPos.betweenClosed(cx - 24, level.getMinBuildHeight(), cz - 24, cx + 24, level.getMaxBuildHeight() - 1, cz + 24)) {
                    if (level.getBlockState(p).getBlock() instanceof TroveChestBlock) return p.immutable();
                }
                return null;
            });
            if (chest == null) {
                check(name + " found", false);
                continue;
            }
            Vec3 c = chest.getCenter();
            boolean tower = kind == DungeonKind.MAGIC_TOWER;
            command(kind == DungeonKind.SUNKEN_TEMPLE ? "effect give @a minecraft:night_vision infinite 0 true" : "effect clear @a minecraft:night_vision");
            look(level, c.add(26, tower ? 26 : 13, 26), c);
            sleep(tower || kind == DungeonKind.TYCOON_BANK ? 14 : 10);
            for (int side = 0; side < 4; side++) {
                double a = Math.PI / 4 + side * Math.PI / 2, far = tower ? 34 : 31, up = tower ? 20 : kind == DungeonKind.TYCOON_BANK ? 15 : 13;
                look(level, c.add(Math.sin(a) * far, up, Math.cos(a) * far), c.add(0, tower ? 15 : kind == DungeonKind.TYCOON_BANK ? 7 : 2, 0));
                sleep(2.5);
                shot(name + "_out" + side);
            }
            look(level, c.add(0.5, 2.2, 8), c.add(0, 1, 0));
            sleep(2);
            shot(name + "_in0");
            look(level, c.add(-6.5, 3.6, 6), c.add(0.5, 0.3, 0));
            sleep(1.2);
            shot(name + "_in1");
            look(level, c.add(5, 2.8, 6), c.add(-0.5, 0.6, -0.5));
            sleep(1.2);
            shot(name + "_in2");
            look(level, c.add(3, 1.3, 4.5), c.add(-0.7, 0.9, 0));
            sleep(1.2);
            shot(name + "_in3");
        }
    }

    static void balance() {
        check("guarantee migrated to 12: " + com.pyding.trove.TroveConfig.PITY_OPENINGS.get(), com.pyding.trove.TroveConfig.PITY_OPENINGS.get() == 12);
        for (ChestType type : ChestType.values()) {
            String text = server(() -> {
                int[] seen = new int[4];
                int opens = 8000;
                for (int i = 0; i < opens; i++) {
                    player().setData(ModRegistry.PITY, com.pyding.trove.game.Pity.NONE);
                    var prizes = GameSession.prizes(GameSession.create(PAD.above(50), type, player(), true));
                    seen[prizes.stream().mapToInt(r -> r.rarity().ordinal()).max().orElseThrow()]++;
                }
                return String.format(java.util.Locale.ROOT, "%.1f / %.1f / %.1f / %.1f", seen[0] * 100.0 / opens, seen[1] * 100.0 / opens, seen[2] * 100.0 / opens, seen[3] * 100.0 / opens);
            });
            check(type + " first opening, best prize common/rare/epic/legendary: " + text, text.startsWith("0.0 "));
        }
        var random = net.minecraft.util.RandomSource.create(3);
        for (LootRarity rarity : LootRarity.values()) {
            int gear = 0, enchanted = 0, above = 0, curses = 0;
            var samples = new java.util.TreeSet<String>();
            for (int i = 0; i < 20000; i++) {
                ItemStack stack = LootManager.get(ChestType.WEAPON).rollItem(random, rarity).stack();
                var kind = com.pyding.trove.loot.GearKind.of(stack);
                if (kind == null || kind == com.pyding.trove.loot.GearKind.ACCESSORY) continue;
                gear++;
                var all = stack.getEnchantments();
                if (!all.isEmpty()) enchanted++;
                boolean over = false;
                for (var e : all.entrySet()) {
                    over |= e.getIntValue() > e.getKey().value().getMaxLevel();
                    if (e.getKey().is(net.minecraft.tags.EnchantmentTags.CURSE)) curses++;
                }
                if (over) above++;
                if (i % 2500 == 0) samples.add(BuiltInRegistries.ITEM.getKey(stack.getItem()) + "{" + all.entrySet().stream().map(e -> e.getKey().unwrapKey().orElseThrow().location().getPath() + " " + e.getIntValue()).collect(java.util.stream.Collectors.joining(", ")) + "}");
            }
            boolean expected = rarity.ordinal() >= 2;
            check(rarity + " gear " + gear + " enchanted " + enchanted + " above max " + above + " " + samples, curses == 0 && enchanted > gear * 0.5 && (expected ? above > gear * 0.7 : above == 0));
        }
    }

    static void barrels() {
        for (DungeonKind kind : List.of(DungeonKind.INFERNAL_CASINO, DungeonKind.MAGIC_TOWER, DungeonKind.DESERT_TOMB)) {
            ServerLevel level = server(() -> MC.getSingleplayerServer().getLevel(ServerScript.dims(kind).getFirst()));
            for (int at : new int[]{0, 9000, -9000}) {
                String text = server(() -> {
                    BlockPos found = ServerScript.locate(level, kind, new BlockPos(at, 0, at), 60);
                    if (found == null) return "not found";
                    int cx = (found.getX() >> 4 << 4) + 8, cz = (found.getZ() >> 4 << 4) + 8, keys = 0;
                    var tables = new java.util.TreeMap<String, Integer>();
                    var content = new java.util.TreeMap<String, Integer>();
                    for (int x = (cx >> 4) - 1; x <= (cx >> 4) + 1; x++) for (int z = (cz >> 4) - 1; z <= (cz >> 4) + 1; z++) {
                        for (var be : List.copyOf(level.getChunk(x, z).getBlockEntities().values())) {
                            if (!(be instanceof net.minecraft.world.level.block.entity.BarrelBlockEntity barrel) || barrel.getLootTable() == null) continue;
                            tables.merge(barrel.getLootTable().location().toString(), 1, Integer::sum);
                            for (int i = 0; i < barrel.getContainerSize(); i++) {
                                ItemStack stack = barrel.getItem(i);
                                if (stack.isEmpty()) continue;
                                String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
                                if (id.startsWith("trove_of_wonders:")) keys += stack.getCount();
                                content.merge(id, stack.getCount(), Integer::sum);
                            }
                        }
                    }
                    return "keys " + keys + " " + tables + " " + content;
                });
                check(kind + " barrels: " + text, !text.equals("not found"));
            }
        }
    }

    static void recall() {
        command("kill @e[type=!player]");
        command("effect give @a minecraft:resistance infinite 255 true");
        TroveChestBlockEntity be = server(() -> {
            TroveChestBlockEntity b = place(ChestType.WEAPON, PAD.offset(0, 0, 1), true);
            player().setGameMode(GameType.SURVIVAL);
            b.guardians().arm(9);
            return b;
        });
        sleep(1.5);
        Vec3 chest = be.getBlockPos().getCenter();
        java.util.function.Supplier<String> where = () -> guardians().stream().map(m -> String.format(java.util.Locale.ROOT, "%.1f", m.position().distanceTo(chest))).toList().toString();
        List<LivingEntity> mobs = server(() -> guardians());
        check("glowing " + mobs.size(), server(() -> !mobs.isEmpty() && mobs.stream().allMatch(Entity::isCurrentlyGlowing)));
        shot("recall_glow");
        server(() -> {
            for (int i = 0; i < mobs.size(); i++) {
                ((net.minecraft.world.entity.Mob) mobs.get(i)).setNoAi(true);
                mobs.get(i).setNoGravity(true);
                if (i > 0) mobs.get(i).teleportTo(chest.x + 18 + i, chest.y + 3, chest.z);
            }
            mobs.get(1).setGlowingTag(false);
            return 0;
        });
        Vec3 stays = mobs.getFirst().position();
        command("tick rate 100");
        sleep(4);
        check("before a minute " + server(where), server(() -> mobs.stream().skip(1).allMatch(m -> m.position().distanceTo(chest) > 15)));
        check("glow restored", server(() -> mobs.get(1).hasGlowingTag()));
        sleep(10);
        command("tick rate 20");
        check("after a minute " + server(where), server(() -> mobs.stream().allMatch(m -> m.isAlive() && m.position().distanceTo(chest) < 10)));
        check("the one inside was not moved", mobs.getFirst().position().distanceTo(stays) < 0.5);
        sleep(0.5);
        shot("recall_after");
        server(() -> {
            guardians().forEach(m -> m.hurt(m.damageSources().genericKill(), Float.MAX_VALUE));
            return 0;
        });
        sleep(1);
        check("cleared after recall", server(() -> !be.isProtected()));
    }

    static void looks() {
        command("time set 3000");
        command("weather clear");
        server(() -> {
            player().setGameMode(GameType.SPECTATOR);
            return 0;
        });
        client(() -> {
            MC.options.hideGui = true;
            MC.options.renderDistance().set(10);
            MC.options.bobView().set(false);
        });
        int slot = 0;
        String only = System.getProperty("trove.chests", "");
        for (String name : List.of("tycoon_bank", "tycoon_villa", "magic_tower", "magic_tower2", "infernal_casino", "desert_tomb", "magic_end")) {
            BlockPos at = new BlockPos(400 + 90 * slot++, 100, 400);
            if (!only.isEmpty() && !java.util.Arrays.asList(only.split("\\+")).contains(name)) continue;
            DungeonKind kind = name.startsWith("magic") ? DungeonKind.MAGIC_TOWER : java.util.Arrays.stream(DungeonKind.values()).filter(k -> k.getSerializedName().equals(name)).findFirst().orElseThrow();
            long seed = name.equals("magic_tower") ? 0 : 128;
            ServerLevel level = server(() -> MC.getSingleplayerServer().overworld());
            long took = server(() -> {
                for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) level.getChunk((at.getX() >> 4) + x, (at.getZ() >> 4) + z);
                for (BlockPos p : BlockPos.betweenClosed(at.offset(-30, -1, -30), at.offset(30, -1, 30))) level.setBlock(p, (kind == DungeonKind.DESERT_TOMB ? net.minecraft.world.level.block.Blocks.SAND : kind == DungeonKind.INFERNAL_CASINO ? net.minecraft.world.level.block.Blocks.NETHERRACK : net.minecraft.world.level.block.Blocks.GRASS_BLOCK).defaultBlockState(), 2);
                for (BlockPos p : BlockPos.betweenClosed(at.offset(-30, -2, -30), at.offset(30, -2, 30))) level.setBlock(p, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
                var piece = new com.pyding.trove.worldgen.TrovePiece(kind, at, net.minecraft.world.level.block.Rotation.NONE, seed, name.equals("magic_end"));
                long start = System.nanoTime();
                piece.postProcess(level, level.structureManager(), level.getChunkSource().getGenerator(), level.random, piece.getBoundingBox(), new net.minecraft.world.level.ChunkPos(at), at);
                long time = (System.nanoTime() - start) / 1000000;
                var box = piece.getBoundingBox();
                for (BlockPos p : BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
                    var state = level.getBlockState(p);
                    if (!state.isAir()) level.setBlock(p, net.minecraft.world.level.block.Block.updateFromNeighbourShapes(state, level, p), 2);
                }
                return time;
            });
            Vec3 c = Vec3.atBottomCenterOf(at);
            int tall = kind.maxY;
            String report = server(() -> {
                int blocked = 0, total = 0, unsupported = 0;
                try {
                    var guard = new GuardianEncounter((TroveChestBlockEntity) level.getBlockEntity(at.above()));
                    guard.arm(kind.roomRadius);
                    Method find = GuardianEncounter.class.getDeclaredMethod("findSpot", ServerLevel.class, net.minecraft.world.entity.Mob.class, net.minecraft.util.RandomSource.class);
                    find.setAccessible(true);
                    for (EntityType<?> type : com.pyding.trove.guard.GuardianList.roll(kind.chest, 200, level.random)) {
                        if (!(type.create(level) instanceof net.minecraft.world.entity.Mob mob)) continue;
                        Vec3 spot = (Vec3) find.invoke(guard, level, mob, level.random);
                        mob.moveTo(spot);
                        total++;
                        if (mob.isInWall() || !level.noCollision(mob) || spot.y > at.getY() + 4) blocked++;
                    }
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                }
                var forbidden = new java.util.TreeSet<String>();
                var broken = new java.util.TreeMap<String, Integer>();
                int barrels = 0;
                for (BlockPos p : BlockPos.betweenClosed(at.offset(-kind.halfSize, kind.minY, -kind.halfSize), at.offset(kind.halfSize, kind.maxY, kind.halfSize))) {
                    var state = level.getBlockState(p);
                    String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
                    if (id.matches("(iron|gold|diamond|emerald|netherite|lapis|redstone)_block|end_rod|dragon_head|beacon")) forbidden.add(id);
                    if (state.is(net.minecraft.world.level.block.Blocks.BARREL)) barrels++;
                    if (!state.isAir() && !state.canSurvive(level, p)) broken.merge(id, 1, Integer::sum);
                }
                return "bad spots " + blocked + "/" + total + " forbidden " + forbidden + " unsupported " + broken + " barrels " + barrels;
            });
            check(name + " built in " + took + " ms, " + report, report.contains("bad spots 0/") && report.contains("forbidden []") && report.contains("unsupported {}"));
            double far = 14 + tall * 0.55;
            look(level, c.add(far, tall * 0.5, -far), c);
            sleep(4);
            look(level, c.add(far * 0.62, tall * 0.42 + 3, -far), c.add(0, tall * 0.42, 0));
            sleep(2.5);
            shot("look_" + name + "_front");
            look(level, c.add(-far * 0.95, tall * 0.7, far * 0.75), c.add(0, tall * 0.42, 0));
            sleep(1.2);
            shot("look_" + name + "_back");
            look(level, c.add(1, 1.7, -14), c.add(0, 3, 0));
            sleep(0.7);
            shot("look_" + name + "_door");
            look(level, c.add(6, 5.5, -6.5), c.add(-2, 1, 3));
            sleep(0.7);
            shot("look_" + name + "_in");
        }
        client(() -> MC.options.hideGui = false);
    }

    static void delirium() {
        int listed = 0, loaded = 0;
        for (ChestType type : ChestType.values()) {
            String name = "loot/" + type.getSerializedName() + ".json";
            for (LootRarity rarity : LootRarity.values()) {
                for (var e : LootManager.readConfig(name).getAsJsonArray(rarity.name().toLowerCase(java.util.Locale.ROOT))) {
                    if (e.getAsJsonObject().get("item").getAsString().contains("magicdelirium:")) listed++;
                }
            }
            for (var e : LootManager.get(type).entries()) {
                if (!BuiltInRegistries.ITEM.getKey(e.stack().getItem()).getNamespace().equals("magicdelirium")) continue;
                loaded++;
                TroveDev.LOGGER.info("CHECK {} {} {}% {}-{} {} {}", type, e.rarity(), String.format("%.2f", e.chance() * 100), e.min(), e.max(), e.stack().getItem(), e.stack().getComponentsPatch());
            }
        }
        check("magic delirium entries " + loaded + " of " + listed, loaded == listed && listed > 0);
        server(() -> {
            player().getInventory().clearContent();
            player().setGameMode(GameType.SURVIVAL);
            int slot = 0;
            for (var e : LootManager.get(ChestType.MAGIC).entries()) {
                if (BuiltInRegistries.ITEM.getKey(e.stack().getItem()).getNamespace().equals("magicdelirium")) player().getInventory().add(e.stack().copyWithCount(Math.min(e.max(), e.stack().getMaxStackSize())));
            }
            return slot;
        });
        sleep(1);
        client(() -> MC.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(MC.player)));
        sleep(0.6);
        shot("delirium_inventory");
        client(() -> MC.setScreen(null));
    }

    static net.minecraft.world.level.block.state.BlockState toms(String name) {
        return BuiltInRegistries.BLOCK.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("toms_storage", name)).defaultBlockState();
    }

    static int stored(BlockPos pos, net.minecraft.world.item.Item item) {
        var handler = MC.getSingleplayerServer().overworld().getCapability(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK, pos, null);
        int count = 0;
        for (int i = 0; i < handler.getSlots(); i++) if (handler.getStackInSlot(i).is(item)) count += handler.getStackInSlot(i).getCount();
        return count;
    }

    static void toms() {
        pad();
        var sand = net.minecraft.world.item.Items.SAND;
        var bread = net.minecraft.world.item.Items.BREAD;
        int[] elsewhere = new int[2];
        for (int run = 0; run < 12; run++) {
            boolean control = run >= 8, filtered = run % 4 == 3, partial = run % 2 == 1;
            BlockPos connector = PAD.offset(run * 7 % 5 - 2, 0, -run % 3);
            BlockPos terminal = connector.south();
            List<BlockPos> spots = new ArrayList<>(List.of(connector.north(), connector.east(), connector.west(), connector.above()));
            BlockPos trove = spots.remove(run % 4);
            server(() -> {
                com.pyding.trove.TroveConfig.BULK_MULTIPLIER.set(control ? 1 : 8);
                ServerLevel level = MC.getSingleplayerServer().overworld();
                for (BlockPos p : spots) {
                    level.setBlockAndUpdate(p, net.minecraft.world.level.block.Blocks.BARREL.defaultBlockState());
                    var barrel = (net.minecraft.world.level.block.entity.BarrelBlockEntity) level.getBlockEntity(p);
                    barrel.setItem(3, new ItemStack(sand, 10));
                }
                var be = place(ChestType.DESERT, trove, false);
                if (partial) be.inventory().setStackInSlot(20, new ItemStack(sand, 30));
                if (filtered) com.tom.storagemod.inventory.PlatformInventoryAccess.getBlockFilterAt(level, trove, true);
                level.setBlockAndUpdate(connector, toms("inventory_connector"));
                level.setBlockAndUpdate(terminal, toms("storage_terminal").setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
                player().setGameMode(GameType.SURVIVAL);
                player().getInventory().clearContent();
                for (int i = 9; i < 21; i++) player().getInventory().setItem(i, new ItemStack(i == 20 ? bread : sand, 64));
                player().teleportTo(level, terminal.getX() + 0.5, terminal.getY(), terminal.getZ() + 2.5, 180, 20);
                return 0;
            });
            sleep(1.6);
            client(() -> MC.gameMode.useItemOn(MC.player, InteractionHand.MAIN_HAND, new BlockHitResult(terminal.getCenter(), Direction.SOUTH, terminal, false)));
            for (int i = 0; i < 40 && MC.player.containerMenu == MC.player.inventoryMenu; i++) sleep(0.05);
            sleep(0.3);
            if (run == 0) check("terminal menu " + MC.player.containerMenu.getClass().getSimpleName(), MC.player.containerMenu.getClass().getName().startsWith("com.tom"));
            client(() -> {
                for (var slot : List.copyOf(MC.player.containerMenu.slots)) {
                    if (slot.container == MC.player.getInventory() && slot.hasItem()) MC.gameMode.handleInventoryMouseClick(MC.player.containerMenu.containerId, slot.index, 0, net.minecraft.world.inventory.ClickType.QUICK_MOVE, MC.player);
                }
            });
            sleep(0.5);
            if (run == 1) shot("toms_terminal");
            int inTrove = server(() -> stored(trove, sand)), inBarrels = server(() -> spots.stream().mapToInt(p -> stored(p, sand)).sum());
            int breads = server(() -> stored(trove, bread) + spots.stream().mapToInt(p -> stored(p, bread)).sum());
            int left = server(() -> player().getInventory().items.stream().mapToInt(ItemStack::getCount).sum());
            int slots = server(() -> {
                var h = ((TroveChestBlockEntity) MC.getSingleplayerServer().overworld().getBlockEntity(trove)).inventory();
                int n = 0;
                for (int i = 0; i < h.getSlots(); i++) if (h.getStackInSlot(i).is(sand)) n++;
                return n;
            });
            String what = "run " + run + (control ? " multiplier 1" : "") + (filtered ? " filtered" : "") + (partial ? " partial" : "") + ": trove " + inTrove + " in " + slots + " slots, barrels " + inBarrels + ", bread " + breads + ", left " + left;
            boolean kept = left == 0 && breads == 64 && inTrove + inBarrels == 704 + 30 + (partial ? 30 : 0);
            if (control) {
                if (inBarrels > 30) elsewhere[0]++;
                check(what, kept);
            } else {
                check(what, kept && inBarrels == 30 && slots == 2);
            }
            client(() -> MC.player.closeContainer());
            server(() -> {
                ServerLevel level = MC.getSingleplayerServer().overworld();
                for (BlockPos p : List.of(terminal, connector, connector.north(), connector.east(), connector.west(), connector.above())) {
                    if (level.getBlockEntity(p) instanceof net.minecraft.world.Container c) c.clearContent();
                    if (level.getBlockEntity(p) instanceof TroveChestBlockEntity b) for (int i = 0; i < b.inventory().getSlots(); i++) b.inventory().setStackInSlot(i, ItemStack.EMPTY);
                    level.setBlockAndUpdate(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
                }
                return 0;
            });
            sleep(0.2);
        }
        server(() -> {
            com.pyding.trove.TroveConfig.BULK_MULTIPLIER.set(8);
            return 0;
        });
        check("without the priority sand went elsewhere in " + elsewhere[0] + " of 4 runs", elsewhere[0] > 0);
    }

    static void weak() {
        var loaded = new java.util.HashSet<String>();
        LootManager.get(ChestType.WEAPON).entries().forEach(e -> loaded.add(BuiltInRegistries.ITEM.getKey(e.stack().getItem()).toString()));
        for (LootRarity rarity : LootRarity.values()) {
            var out = new java.util.TreeSet<String>();
            LootManager.readConfig("loot/weapon.json").getAsJsonArray(rarity.name().toLowerCase(java.util.Locale.ROOT)).forEach(e -> {
                String id = e.getAsJsonObject().get("item").getAsString();
                if (!id.contains("[") && BuiltInRegistries.ITEM.containsKey(net.minecraft.resources.ResourceLocation.parse(id)) && !loaded.contains(id)) out.add(id);
            });
            TroveDev.LOGGER.info("CHECK rejected as weak from {}: {}", rarity, out);
        }
        check("the dagger and the glass sword are gone", !loaded.contains("cataclysm:athame") && !loaded.contains("twilightforest:glass_sword"));
        for (ChestType type : ChestType.values()) {
            var templates = LootManager.get(type).entries().stream().map(e -> BuiltInRegistries.ITEM.getKey(e.stack().getItem()).toString()).filter(id -> id.contains("armor_trim")).toList();
            check(type + " entries " + LootManager.get(type).entries().size() + " armor trims " + templates, templates.isEmpty());
        }
    }

    static void home() {
        for (ChestType type : ChestType.values()) {
            command("kill @e[type=!player]");
            TroveChestBlockEntity be = server(() -> {
                TroveChestBlockEntity b = place(type, PAD.offset(0, 0, 1), false);
                b.inventory().setStackInSlot(0, new ItemStack(net.minecraft.world.item.Items.DIAMOND, 5));
                player().getInventory().clearContent();
                player().setGameMode(GameType.SURVIVAL);
                player().getInventory().setItem(0, ModRegistry.key(type == ChestType.WATER ? ChestType.DESERT : ChestType.WATER));
                return b;
            });
            pad();
            client(() -> MC.player.getInventory().selected = 0);
            sleep(0.3);
            use(be.getBlockPos());
            sleep(0.4);
            check(type + " refuses a wrong key", server(() -> !be.isPlaying() && player().getInventory().getItem(0).getCount() == 1));
            server(() -> {
                player().getInventory().setItem(0, ModRegistry.key(type));
                return 0;
            });
            sleep(0.4);
            use(be.getBlockPos());
            sleep(0.4);
            check(type + " key works at home", server(() -> be.isPlaying() && player().getInventory().getItem(0).isEmpty()));
            for (int i = 0; i < 100 && MC.screen == null; i++) sleep(0.05);
            check(type + " minigame " + (MC.screen == null ? null : MC.screen.getClass().getSimpleName()), MC.screen instanceof com.pyding.trove.client.screen.MinigameScreen);
            client(() -> MC.screen.onClose());
            sleep(3);
            String got = server(() -> {
                var items = new ArrayList<String>();
                for (ItemStack s : player().getInventory().items) if (!s.isEmpty()) items.add(s.toString());
                return items.toString();
            });
            check(type + " prize " + got, !got.equals("[]"));
            check(type + " storage is intact and unlocked", server(() -> !be.isPlaying() && !be.isSealed() && be.inventory().getStackInSlot(0).getCount() == 5));
            use(be.getBlockPos());
            sleep(0.6);
            check(type + " still opens as storage " + (MC.screen == null ? null : MC.screen.getClass().getSimpleName()), MC.screen != null && !(MC.screen instanceof com.pyding.trove.client.screen.MinigameScreen));
            client(() -> MC.player.closeContainer());
            sleep(0.4);
        }
    }

    static void facade() {
        command("effect give @a minecraft:night_vision infinite 0 true");
        client(() -> MC.options.hideGui = true);
        ServerLevel level = server(() -> MC.getSingleplayerServer().getLevel(Level.NETHER));
        int n = 0;
        for (int at : new int[]{0, 5000, -5000, 11000}) {
            BlockPos chest = server(() -> {
                player().setGameMode(GameType.SPECTATOR);
                BlockPos found = ServerScript.locate(level, DungeonKind.INFERNAL_CASINO, new BlockPos(at, 0, at), 60);
                int cx = (found.getX() >> 4 << 4) + 8, cz = (found.getZ() >> 4 << 4) + 8;
                for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) level.getChunk((cx >> 4) + dx, (cz >> 4) + dz);
                for (int y = 30; y < 115; y++) if (level.getBlockState(new BlockPos(cx, y, cz)).getBlock() instanceof TroveChestBlock) return new BlockPos(cx, y, cz);
                return null;
            });
            check("casino chest " + chest, chest != null);
            var facing = server(() -> level.getBlockState(chest).getValue(TroveChestBlock.FACING));
            Vec3 c = chest.getCenter();
            look(level, c.add(facing.getStepX() * 17.0 + facing.getStepZ() * 3, 5, facing.getStepZ() * 17.0 + facing.getStepX() * 3), c.add(0, 8, 0));
            sleep(6);
            shot("facade_" + n++);
        }
        client(() -> MC.options.hideGui = false);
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
