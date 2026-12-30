package com.pyding.trove.dev;

import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.block.TroveChestBlock;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.item.TroveKeyItem;
import com.pyding.trove.mc.BlockPos;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.old.V;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.util.Vec3;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.FishingHooks;

import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicReference;

final class Dev {
    static final String[] TABLES = {ChestGenHooks.PYRAMID_DESERT_CHEST, "fishing", ChestGenHooks.STRONGHOLD_LIBRARY, ChestGenHooks.VILLAGE_BLACKSMITH, ChestGenHooks.DUNGEON_CHEST, ChestGenHooks.MINESHAFT_CORRIDOR};
    static final String[] MOBS = {"minecraft:squid", "minecraft:blaze", "minecraft:zombified_piglin", "minecraft:witch", "minecraft:wither_skeleton", "minecraft:zombie_villager"};
    static final Item BULK = Items.fish;
    private static final Minecraft MC = Minecraft.getMinecraft();

    static void client(Runnable task) {
        try {
            ((Future<?>) MC.func_152344_a(task)).get();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    static void server(Runnable task) {
        CountDownLatch done = new CountDownLatch(1);
        AtomicReference<Throwable> error = new AtomicReference<>();
        V.onServer(null, () -> {
            try {
                task.run();
            } catch (Throwable e) {
                error.set(e);
            }
            done.countDown();
        });
        try {
            done.await();
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
        if (error.get() != null) throw new IllegalStateException(error.get());
    }

    static void stop() {
        client(MC::shutdown);
    }

    static boolean title() {
        if (MC.gameSettings != null) MC.gameSettings.pauseOnLostFocus = false;
        return MC.currentScreen instanceof GuiMainMenu;
    }

    static void create() {
        WorldSettings settings = new WorldSettings(20241224L, WorldSettings.GameType.CREATIVE, true, false, WorldType.DEFAULT);
        settings.enableCommands();
        MC.launchIntegratedServer("smoke_" + System.currentTimeMillis(), "smoke", settings);
    }

    static void rules() {
        for (String line : new String[]{"time set 6000", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "weather clear 100000", "difficulty 2"})
            MC.getIntegratedServer().getCommandManager().executeCommand(MC.getIntegratedServer(), line);
    }

    static void shot(String name) {
        client(() -> ScreenShotHelper.saveScreenshot(MC.mcDataDir, name + ".png", MC.displayWidth, MC.displayHeight, MC.getFramebuffer()));
    }

    static void teleport(EntityPlayerMP player, double x, double y, double z, float yaw, float pitch) {
        player.capabilities.isFlying = true;
        player.sendPlayerAbilities();
        player.playerNetServerHandler.setPlayerLocation(x, y, z, yaw, pitch);
    }

    static TroveChestBlockEntity chest(World world, ChestType type, BlockPos pos, boolean sealed) {
        world.setBlock(pos.getX(), pos.getY(), pos.getZ(), ModRegistry.CHESTS.get(type).get(), sealed ? TroveChestBlock.SEALED : 0, 3);
        return (TroveChestBlockEntity) V.tile(world, pos);
    }

    static void remove(World world, BlockPos pos) {
        world.setBlockToAir(pos.getX(), pos.getY(), pos.getZ());
    }

    static boolean air(World world, BlockPos pos) {
        return world.isAirBlock(pos.getX(), pos.getY(), pos.getZ());
    }

    static int keys(World world, String table, int times) {
        int found = 0;
        Random random = new Random(1);
        for (int i = 0; i < times; i++) {
            if (table.equals("fishing")) {
                if (FishingHooks.getRandomFishable(random, 0.12F).getItem() instanceof TroveKeyItem) found++;
                continue;
            }
            InventoryBasic chest = new InventoryBasic("", false, 27);
            WeightedRandomChestContent.generateChestContents(random, ChestGenHooks.getItems(table, random), chest, ChestGenHooks.getCount(table, random));
            for (int slot = 0; slot < 27; slot++) if (chest.getStackInSlot(slot) != null && chest.getStackInSlot(slot).getItem() instanceof TroveKeyItem) found++;
        }
        return found;
    }

    static World dimension(int id) {
        return MC.getIntegratedServer().worldServerForDimension(id);
    }

    static void load(World world, int x, int z) {
        ((net.minecraft.world.WorldServer) world).theChunkProviderServer.loadChunk(x, z);
    }

    static void mode(EntityPlayerMP player, int mode) {
        player.setGameType(WorldSettings.GameType.getByID(mode == 3 ? 1 : mode));
        if (mode != 3) return;
        player.capabilities.isFlying = true;
        player.sendPlayerAbilities();
    }

    static void hideGui(boolean hide) {
        MC.gameSettings.hideGUI = hide;
        MC.gameSettings.renderDistanceChunks = 8;
        MC.gameSettings.viewBobbing = false;
    }

    private static void shift(boolean down) {
        try {
            java.lang.reflect.Field keys = org.lwjgl.input.Keyboard.class.getDeclaredField("keyDownBuffer");
            keys.setAccessible(true);
            ((java.nio.ByteBuffer) keys.get(null)).put(org.lwjgl.input.Keyboard.KEY_LSHIFT, (byte) (down ? 1 : 0));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    static void creative() {
        MC.displayGuiScreen(new GuiContainerCreative(MC.thePlayer) {
            @Override
            public void drawScreen(int mouseX, int mouseY, float partialTick) {
                super.drawScreen(mouseX, mouseY, partialTick);
                renderToolTip(ModRegistry.key(ChestType.WEAPON).raw(), -8, 40);
                shift(true);
                renderToolTip(ModRegistry.key(ChestType.DESERT).raw(), 180, 40);
                shift(false);
            }

            @Override
            public void initGui() {
                super.initGui();
                try {
                    java.lang.reflect.Method pick = GuiContainerCreative.class.getDeclaredMethod("setCurrentCreativeTab", net.minecraft.creativetab.CreativeTabs.class);
                    pick.setAccessible(true);
                    pick.invoke(this, ModRegistry.TAB);
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                }
            }
        });
    }

    static void clear(EntityPlayerMP player) {
        player.inventory.clearInventory(null, -1);
        player.inventoryContainer.detectAndSendChanges();
    }

    static void shield(EntityPlayerMP player) {
        player.addPotionEffect(new PotionEffect(Potion.resistance.id, 100000, 4));
    }

    static void kill(EntityLivingBase entity) {
        entity.attackEntityFrom(DamageSource.outOfWorld, 10000);
    }

    static ItemStack item(EntityItem item) {
        return ItemStack.of(item.getEntityItem());
    }

    static void use(BlockPos pos) {
        MC.playerController.onPlayerRightClick(MC.thePlayer, MC.theWorld, MC.thePlayer.getHeldItem(), pos.getX(), pos.getY(), pos.getZ(), 3, Vec3.createVectorHelper(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 1));
    }

    static void click(int slot, int button, int mode) {
        MC.playerController.windowClick(MC.thePlayer.openContainer.windowId, slot, button, mode, MC.thePlayer);
    }

    static int seen(int slot) {
        return ItemStack.of(MC.thePlayer.openContainer.getSlot(slot).getStack()).getCount();
    }

    static int carried() {
        return ItemStack.of(MC.thePlayer.inventory.getItemStack()).getCount();
    }

    static boolean automation(TroveChestBlockEntity chest) {
        net.minecraft.item.ItemStack more = new net.minecraft.item.ItemStack(BULK, 10);
        boolean ready = chest.getAccessibleSlotsFromSide(1).length == 55 && chest.canInsertItem(54, more, 1) && chest.canExtractItem(0, more, 0) && !chest.canInsertItem(0, more, 1);
        chest.setInventorySlotContents(54, more);
        ready &= chest.getStackInSlot(0).stackSize == 394 && chest.decrStackSize(0, 10).stackSize == 10 && chest.getStackInSlot(0).stackSize == 384;
        return ready;
    }

    private Dev() {}
}
