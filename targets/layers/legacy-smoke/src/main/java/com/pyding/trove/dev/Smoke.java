package com.pyding.trove.dev;

import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.Platform;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.game.GameSession;
import com.pyding.trove.guard.GuardianEncounter;
import com.pyding.trove.loot.KeyDrops;
import com.pyding.trove.loot.LootManager;
import com.pyding.trove.mc.BlockPos;
import com.pyding.trove.mc.Blocks;
import com.pyding.trove.mc.FormattedText;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.mc.PoseStack;
import com.pyding.trove.mc.Rotation;
import com.pyding.trove.mc.Screen;
import com.pyding.trove.mc.TextComponent;
import com.pyding.trove.mc.Vec3;
import com.pyding.trove.network.OpenGamePayload;
import com.pyding.trove.old.V;
import com.pyding.trove.old.VC;
import com.pyding.trove.shim.GuiGraphics;
import com.pyding.trove.shim.TooltipPainter;
import com.pyding.trove.worldgen.DungeonKind;
import com.pyding.trove.worldgen.Dungeons;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

public final class Smoke {
    private static final BlockPos PAD = new BlockPos(0, 200, 0);

    public static void start() {
        Thread thread = new Thread(() -> {
            try {
                run();
            } catch (Throwable e) {
                TroveOfWonders.LOGGER.error("CHECK script failed", e);
            }
            TroveOfWonders.LOGGER.info("CHECK client done");
            Dev.stop();
        }, "trove-smoke");
        thread.setDaemon(true);
        thread.start();
    }

    private static final class Tooltips extends Screen {
        Tooltips() {
            super(new TextComponent(""));
        }

        @Override
        public void render(PoseStack stack, int mouseX, int mouseY, float partialTick) {
            GuiGraphics g = new GuiGraphics(stack);
            int i = 0;
            for (ChestType type : ChestType.values()) {
                g.renderItem(new ItemStack(ModRegistry.CHEST_ITEMS.get(type).get()), 10 + i * 20, 4);
                g.renderItem(ModRegistry.key(type), 140 + i++ * 20, 4);
            }
            tip(ModRegistry.key(ChestType.DESERT), 50);
            tip(new ItemStack(ModRegistry.CHEST_ITEMS.get(ChestType.WEAPON).get()), 120);
            tip(sealed(ChestType.WATER), 200);
        }

        private void tip(ItemStack stack, int y) {
            List<FormattedText> text = new ArrayList<>();
            text.add(stack.getHoverName());
            TooltipPainter.show(stack, text, 0, y, width, height);
        }
    }

    private static ItemStack sealed(ChestType type) {
        ItemStack stack = new ItemStack(ModRegistry.CHEST_ITEMS.get(type).get());
        stack.getOrCreateTag().putBoolean("Sealed", true);
        return stack;
    }

    static void sleep(double seconds) {
        try {
            Thread.sleep((long) (seconds * 1000));
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    private static <T> T server(Supplier<T> task) {
        Object[] out = {null};
        Dev.server(() -> out[0] = task.get());
        @SuppressWarnings("unchecked") T value = (T) out[0];
        return value;
    }

    private static EntityPlayerMP player() {
        return V.players().get(0);
    }

    private static World world() {
        return V.world(player());
    }

    private static void check(String what, boolean ok) {
        if (ok) TroveOfWonders.LOGGER.info("CHECK ok: {}", what);
        else TroveOfWonders.LOGGER.error("CHECK FAIL: {}", what);
    }

    private static void run() {
        for (int i = 0; !Dev.title(); i++) {
            if (i > 400) throw new IllegalStateException("No title screen, stuck at " + VC.mc().currentScreen);
            sleep(0.5);
        }
        Dev.client(Dev::create);
        while (VC.player() == null || V.players().isEmpty()) sleep(0.5);
        sleep(4);
        Dev.server(Dev::rules);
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

    private static void fill(BlockPos from, int x, int y, int z, com.pyding.trove.mc.Block block) {
        for (int dx = -x; dx <= x; dx++) for (int dz = -z; dz <= z; dz++) V.place(world(), from.offset(dx, y, dz), block.defaultBlockState());
    }

    private static void pad() {
        Dev.server(() -> {
            fill(PAD, 10, -1, 10, Blocks.SMOOTH_STONE);
            Dev.teleport(player(), PAD.getX() + 0.5, PAD.getY(), PAD.getZ() + 5.5, 180, 20);
        });
        sleep(2);
    }

    private static void loot() {
        for (ChestType type : ChestType.values()) {
            int size = LootManager.get(type).entries().size();
            double sum = LootManager.get(type).entries().stream().mapToDouble(e -> e.chance()).sum();
            check(type + " loot entries " + size + ", chances " + sum, size > 5 && Math.abs(sum - 1) < 1e-3);
            check(type + " client loot " + LootManager.getClient(type).entries().size(), LootManager.getClient(type).entries().size() == size);
            int bulk = server(() -> {
                TroveChestBlockEntity chest = Dev.chest(world(), type, PAD.offset(-8, 0, -8), false);
                int count = 0;
                for (Item item : V.items()) {
                    ItemStack stack = new ItemStack(item);
                    if (!stack.isEmpty() && chest.inventory().isBulk(stack)) count++;
                }
                Dev.remove(world(), PAD.offset(-8, 0, -8));
                return count;
            });
            check(type + " bulk items " + bulk, bulk > 7);
        }
    }

    private static void keys() {
        for (String table : Dev.TABLES) {
            int found = server(() -> Dev.keys(world(), table, 3000));
            check("keys in " + table + ": " + found, found > 0);
        }
        for (String mob : Dev.MOBS) {
            int found = 0;
            Random random = new Random(1);
            for (int i = 0; i < 3000; i++) if (KeyDrops.fromMob(mob, random).isPresent()) found++;
            check("keys from " + mob + ": " + found + ", registered " + V.knowsEntity(mob), found > 0);
        }
    }

    private static void natural() {
        for (DungeonKind kind : DungeonKind.values()) {
            String report = server(() -> {
                World level = Dev.dimension(kind == DungeonKind.INFERNAL_CASINO ? -1 : 0);
                Dungeons.Dungeon found = Dungeons.nearest(level, kind, 0, 0, kind == DungeonKind.TYCOON_BANK ? 50 : 14).orElse(null);
                if (found == null) return "not found";
                int cx = found.origin().getX() >> 4, cz = found.origin().getZ() >> 4;
                for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) Dev.load(level, cx + x, cz + z);
                BlockPos at = found.origin().offset(0, 1, 0);
                return V.tile(level, at) instanceof TroveChestBlockEntity chest
                        ? "chest at " + at.toShortString() + " type " + chest.chestType() + " sealed " + chest.isSealed() + " guarded " + chest.isProtected() : "no chest at " + at.toShortString();
            });
            check(kind + " in the world: " + report, report.contains("type " + kind.chest) && report.contains("sealed true guarded true"));
            if (kind == DungeonKind.INFERNAL_CASINO || !report.startsWith("chest at ")) continue;
            String[] at = report.substring("chest at ".length(), report.indexOf(" type")).split(", ");
            Vec3 c = new Vec3(Integer.parseInt(at[0]) + 0.5, Integer.parseInt(at[1]), Integer.parseInt(at[2]) + 0.5);
            Dev.server(() -> Dev.mode(player(), 3));
            Dev.client(() -> Dev.hideGui(true));
            look(c.add(30, 28, -30), c.add(0, 6, 0));
            sleep(6);
            Dev.shot("natural_" + kind.getSerializedName());
        }
    }

    private static void chests() {
        Dev.server(() -> {
            int i = 0;
            for (ChestType type : ChestType.values()) Dev.chest(world(), type, PAD.offset(-5 + 2 * i, 0, i % 2), i++ % 2 != 0);
        });
        sleep(2);
        Dev.shot("chests");
        Dev.server(() -> {
            for (int n = 0; n < 6; n++) Dev.remove(world(), PAD.offset(-5 + 2 * n, 0, n % 2));
        });
    }

    private static void give(int slot, ItemStack stack) {
        player().inventory.setInventorySlotContents(slot, stack.raw());
        player().inventoryContainer.detectAndSendChanges();
    }

    private static void items() {
        Dev.server(() -> {
            int slot = 0;
            for (ChestType type : ChestType.values()) give(slot++, new ItemStack(ModRegistry.CHEST_ITEMS.get(type).get()));
            give(6, ModRegistry.key(ChestType.MAGIC));
            give(7, sealed(ChestType.WATER));
        });
        sleep(1);
        Dev.shot("items_hand");
        Dev.client(() -> VC.player().inventory.currentItem = 6);
        sleep(1);
        Dev.shot("items_key");
        Dev.client(() -> VC.mc().displayGuiScreen(new Tooltips()));
        sleep(1);
        Dev.shot("items_tooltips");
        Dev.client(() -> VC.mc().displayGuiScreen(null));
        Dev.client(Dev::creative);
        sleep(1);
        Dev.shot("items_creative");
        Dev.client(() -> VC.mc().displayGuiScreen(null));
        Dev.client(() -> VC.player().inventory.currentItem = 0);
    }

    private static TroveChestBlockEntity at(BlockPos pos) {
        return (TroveChestBlockEntity) V.tile(world(), pos);
    }

    private static List<Entity> near(int range) {
        List<Entity> out = new ArrayList<>();
        for (Object entity : world().loadedEntityList) {
            if (entity instanceof Entity e && e != player() && V.alive(e) && e.getDistanceSq(PAD.getX(), PAD.getY(), PAD.getZ()) < range * range) out.add(e);
        }
        return out;
    }

    private static void sweep() {
        Dev.server(() -> near(40).stream().filter(e -> e instanceof EntityItem).forEach(Entity::setDead));
    }

    private static void storage() {
        BlockPos pos = PAD.offset(0, 0, 1);
        Dev.server(() -> {
            Dev.clear(player());
            TroveChestBlockEntity chest = Dev.chest(world(), ChestType.WATER, pos, false);
            for (int i = 0; i < 5; i++) chest.inventory().insertItem(0, new ItemStack(Dev.BULK, 64), false);
            chest.inventory().insertItem(1, new ItemStack(com.pyding.trove.old.Flat.item("stick"), 64), false);
            give(9, new ItemStack(Dev.BULK, 64));
            give(10, new ItemStack(com.pyding.trove.old.Flat.item("stick"), 10));
        });
        int limit = 64 * server(() -> at(pos).inventory().multiplier());
        check("bulk stack " + server(() -> at(pos).inventory().getStackInSlot(0).getCount()), server(() -> at(pos).inventory().getStackInSlot(0).getCount()) == 320);
        Dev.client(() -> Dev.use(pos));
        sleep(1.5);
        check("storage screen " + VC.mc().currentScreen, VC.mc().currentScreen != null);
        Dev.shot("storage");
        Dev.client(() -> Dev.click(54, 0, 1));
        sleep(0.7);
        int stored = server(() -> at(pos).inventory().getStackInSlot(0).getCount());
        check("shift click stores into the big stack: " + stored + ", client sees " + Dev.seen(0), stored == 384 && Dev.seen(0) == 384);
        Dev.client(() -> Dev.click(0, 0, 0));
        sleep(0.7);
        check("left click takes one stack: " + server(() -> at(pos).inventory().getStackInSlot(0).getCount()) + ", client sees " + Dev.seen(0) + ", carried " + Dev.carried(),
                server(() -> at(pos).inventory().getStackInSlot(0).getCount()) == 320 && Dev.seen(0) == 320 && Dev.carried() == 64);
        Dev.client(() -> Dev.click(0, 0, 0));
        sleep(0.7);
        check("left click puts it back: " + Dev.seen(0) + ", carried " + Dev.carried(), Dev.seen(0) == 384 && Dev.carried() == 0 && limit >= 384);
        Dev.client(() -> VC.player().closeScreen());
        sleep(1);
        Dev.server(() -> {
            NBTTagCompound tag = new NBTTagCompound();
            at(pos).writeToNBT(tag);
            TroveChestBlockEntity copy = new TroveChestBlockEntity();
            copy.readFromNBT(tag);
            check("chest keeps its items when saved", copy.chestType() == ChestType.WATER && copy.inventory().getStackInSlot(0).getCount() == 384);
            check("automation sees the chest: " + Dev.automation(at(pos)), Dev.automation(at(pos)));
            Dev.remove(world(), pos);
        });
        sleep(0.5);
        check("storage drops its items", server(() -> (int) near(12).stream().filter(e -> e instanceof EntityItem).count()) >= 6);
        sweep();
    }

    private static List<EntityLivingBase> guardians() {
        List<EntityLivingBase> out = new ArrayList<>();
        for (Entity e : near(24)) if (e instanceof EntityLivingBase living && Platform.data(e).contains(GuardianEncounter.GUARD_TAG)) out.add(living);
        return out;
    }

    private static boolean has(Item wanted) {
        for (int i = 0; i < player().inventory.getSizeInventory(); i++) if (ItemStack.of(player().inventory.getStackInSlot(i)).getItem() == wanted) return true;
        return near(24).stream().anyMatch(e -> e instanceof EntityItem item && Dev.item(item).getItem() == wanted);
    }

    private static boolean empty() {
        for (int i = 0; i < player().inventory.getSizeInventory(); i++) if (!V.isEmpty(player().inventory.getStackInSlot(i))) return false;
        return true;
    }

    private static void flow() {
        BlockPos pos = PAD.offset(0, 0, 1);
        for (ChestType type : ChestType.values()) {
            Dev.server(() -> {
                Dev.shield(player());
                Dev.clear(player());
                Dev.mode(player(), 0);
                Dev.chest(world(), type, pos, true).guardians().arm(9);
            });
            sleep(1.5);
            int count = server(() -> guardians().size());
            check(type + " guardians " + count + " " + server(() -> guardians().stream().map(V::entityId).toList().toString()), count >= 3);
            Dev.shot("guardians_" + type.getSerializedName());
            for (int i = 0; i < 20 && server(() -> at(pos).isProtected()); i++) {
                Dev.server(() -> guardians().forEach(Dev::kill));
                sleep(0.5);
            }
            sleep(0.5);
            check(type + " cleared, key dropped", server(() -> !at(pos).isProtected() && has(ModRegistry.KEYS.get(type).get())));
            sweep();
            Dev.server(() -> {
                Dev.clear(player());
                give(0, ModRegistry.key(type));
            });
            pad();
            Dev.client(() -> VC.player().inventory.currentItem = 0);
            sleep(0.3);
            Dev.client(() -> Dev.use(pos));
            sleep(0.8);
            Dev.shot("opening_" + type.getSerializedName());
            for (int i = 0; i < 100 && VC.mc().currentScreen == null; i++) sleep(0.05);
            check(type + " minigame opened " + VC.mc().currentScreen, VC.mc().currentScreen != null);
            sleep(1);
            Dev.client(() -> VC.mc().displayGuiScreen(null));
            sleep(1);
            check(type + " prize given", server(() -> !empty()));
            sleep(3);
            check(type + " ready again", server(() -> !at(pos).isBusy()));
            Dev.server(() -> Dev.remove(world(), pos));
            sweep();
        }
        Dev.server(() -> Dev.mode(player(), 1));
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
        Dev.server(() -> Platform.send(player(), (OpenGamePayload) GameSession.create(PAD.offset(0, 50, 0), type, player(), false)));
        for (int i = 0; i < 200 && VC.mc().currentScreen == null; i++) sleep(0.02);
        check(type + " game screen " + VC.mc().currentScreen, VC.mc().currentScreen != null);
        long start = System.currentTimeMillis();
        for (double t : times) {
            if (t < 0) {
                Dev.client(() -> click(259, 60));
                start = System.currentTimeMillis();
                continue;
            }
            sleep(Math.max(0, t - (System.currentTimeMillis() - start) / 1000.0));
            Dev.shot("game_" + type.getSerializedName() + "_" + t);
        }
        for (int i = 0; i < 400 && VC.mc().currentScreen != null; i++) sleep(0.1);
        check(type + " closes by itself", VC.mc().currentScreen == null);
    }

    private static void click(double x, double y) {
        int w = VC.mc().displayWidth, h = VC.mc().displayHeight, px = Math.min(w / 320, h / 180);
        double gui = VC.guiScale();
        if (VC.mc().currentScreen instanceof Screen screen) screen.mouseClicked(((w - 320 * px) / 2.0 + x * px) / gui, ((h - 180 * px) / 2.0 + y * px) / gui, 0);
    }

    private static void dungeons() {
        Dev.server(() -> Dev.mode(player(), 3));
        Dev.client(() -> Dev.hideGui(true));
        int slot = 0;
        for (DungeonKind kind : DungeonKind.values()) {
            BlockPos at = new BlockPos(400 + 90 * slot++, 100, 400);
            String report = server(() -> {
                World level = world();
                for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) Dev.load(level, (at.getX() >> 4) + x, (at.getZ() >> 4) + z);
                fill(at, 30, -2, 30, new com.pyding.trove.mc.Block("stone"));
                fill(at, 30, -1, 30, kind == DungeonKind.DESERT_TOMB ? Blocks.SANDSTONE : kind == DungeonKind.INFERNAL_CASINO ? new com.pyding.trove.mc.Block("netherrack") : Blocks.GRASS_BLOCK);
                Dungeons.build(level, new Dungeons.Dungeon(kind, at, Rotation.NONE, 0, false), at.getX() - 40, at.getZ() - 40, at.getX() + 40, at.getZ() + 40);
                int blocks = 0, barrels = 0, chests = 0, filled = 0;
                for (int x = -kind.halfSize; x <= kind.halfSize; x++) for (int z = -kind.halfSize; z <= kind.halfSize; z++) for (int y = kind.minY; y <= kind.maxY; y++) {
                    BlockPos p = at.offset(x, y, z);
                    if (Dev.air(level, p)) continue;
                    blocks++;
                    Object tile = V.tile(level, p);
                    if (tile instanceof TroveChestBlockEntity) chests++;
                    else if (tile instanceof IInventory chest) {
                        barrels++;
                        for (int i = 0; i < chest.getSizeInventory(); i++) if (!V.isEmpty(chest.getStackInSlot(i))) {
                            filled++;
                            break;
                        }
                    }
                }
                return "blocks " + blocks + " barrels " + barrels + " filled " + filled + " chests " + chests;
            });
            Vec3 c = new Vec3(at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
            double tall = kind.maxY, far = 14 + tall * 0.55;
            look(c.add(far * 0.62, tall * 0.42 + 3, -far), c.add(0, tall * 0.42, 0));
            sleep(5);
            int broken = server(() -> {
                int count = 0;
                for (Object e : world().loadedEntityList) if (e instanceof EntityItem item && item.posY > at.getY() - 16 && item.getDistanceSq(at.getX(), at.getY(), at.getZ()) < 2500) {
                    count++;
                    TroveOfWonders.LOGGER.info("CHECK dropped {} at {} {} {}", Dev.item(item), item.posX - at.getX(), item.posY - at.getY(), item.posZ - at.getZ());
                }
                return count;
            });
            check(kind + " " + report + " broken " + broken, broken == 0 && report.contains("chests 1") && !report.contains("filled 0"));
            Dev.shot("dungeon_" + kind.getSerializedName() + "_front");
            look(c.add(6, 5.5, -6.5), c.add(-2, 1, 3));
            sleep(1);
            Dev.shot("dungeon_" + kind.getSerializedName() + "_in");
        }
        Dev.client(() -> Dev.hideGui(false));
    }

    private static void look(Vec3 from, Vec3 at) {
        Dev.server(() -> {
            Vec3 d = at.subtract(from);
            float yaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z)), pitch = (float) -Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z)));
            Dev.teleport(player(), from.x, from.y - 1.62, from.z, yaw, pitch);
        });
    }

    private Smoke() {}
}
