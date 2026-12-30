package com.pyding.trove.dev;

import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.block.TroveChestBlock;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.item.TroveKeyItem;
import com.pyding.trove.mc.BlockPos;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.old.V;
import com.pyding.trove.old.VC;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.ClickType;
import net.minecraft.item.Item;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.ScreenShotHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.GameType;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldType;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

import java.util.Random;
import java.util.concurrent.Future;

final class Dev {
    static final String[] TABLES = {"chests/desert_pyramid", "gameplay/fishing/treasure", "chests/nether_bridge", "chests/stronghold_library", "chests/village_blacksmith", "chests/simple_dungeon", "chests/end_city_treasure"};
    static final String[] MOBS = {"minecraft:husk", "minecraft:guardian", "minecraft:zombified_piglin", "minecraft:witch", "minecraft:evoker", "minecraft:vindicator", "minecraft:wither_skeleton", "minecraft:zombie_villager"};
    static final Item BULK = Items.PRISMARINE_CRYSTALS;
    private static final Minecraft MC = Minecraft.getMinecraft();

    private static void wait(Future<?> task) {
        try {
            task.get();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    static void client(Runnable task) {
        wait(MC.addScheduledTask(task));
    }

    static void server(Runnable task) {
        wait(MC.getIntegratedServer().addScheduledTask(task));
    }

    static void stop() {
        client(MC::shutdown);
    }

    static boolean title() {
        if (MC.gameSettings != null) MC.gameSettings.pauseOnLostFocus = false;
        return MC.currentScreen instanceof GuiMainMenu;
    }

    static void create() {
        WorldSettings settings = new WorldSettings(20241224L, GameType.CREATIVE, true, false, WorldType.DEFAULT);
        settings.enableCommands();
        MC.launchIntegratedServer("smoke_" + System.currentTimeMillis(), "smoke", settings);
    }

    static void rules() {
        for (String line : new String[]{"time set 6000", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "weather clear 100000", "difficulty 2"})
            MC.getIntegratedServer().getCommandManager().executeCommand(MC.getIntegratedServer(), line);
    }

    static void shot(String name) {
        client(() -> ScreenShotHelper.saveScreenshot(MC.gameDir, name + ".png", MC.displayWidth, MC.displayHeight, MC.getFramebuffer()));
    }

    static void teleport(EntityPlayerMP player, double x, double y, double z, float yaw, float pitch) {
        player.connection.setPlayerLocation(x, y, z, yaw, pitch);
    }

    static TroveChestBlockEntity chest(World world, ChestType type, BlockPos pos, boolean sealed) {
        world.setBlockState(V.pos(pos), ModRegistry.CHESTS.get(type).get().getDefaultState().withProperty(TroveChestBlock.FACING, EnumFacing.SOUTH).withProperty(TroveChestBlock.SEALED, sealed), 3);
        return (TroveChestBlockEntity) V.tile(world, pos);
    }

    static void remove(World world, BlockPos pos) {
        world.setBlockToAir(V.pos(pos));
    }

    static boolean air(World world, BlockPos pos) {
        return world.isAirBlock(V.pos(pos));
    }

    static int keys(World world, String table, int times) {
        int found = 0;
        LootContext context = new LootContext.Builder((WorldServer) world).build();
        for (int i = 0; i < times; i++) for (net.minecraft.item.ItemStack stack : world.getLootTableManager().getLootTableFromLocation(new ResourceLocation(table)).generateLootForPools(new Random(i), context)) {
            if (stack.getItem() instanceof TroveKeyItem) found++;
        }
        return found;
    }

    static World dimension(int id) {
        return MC.getIntegratedServer().getWorld(id);
    }

    static void load(World world, int x, int z) {
        world.getChunk(x, z);
    }

    static void mode(EntityPlayerMP player, int mode) {
        player.setGameType(GameType.getByID(mode));
    }

    static void hideGui(boolean hide) {
        MC.gameSettings.hideGUI = hide;
        MC.gameSettings.renderDistanceChunks = 8;
        MC.gameSettings.viewBobbing = false;
    }

    static void creative() {
        MC.displayGuiScreen(new GuiContainerCreative(MC.player) {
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
        player.inventory.clear();
        player.inventoryContainer.detectAndSendChanges();
    }

    static void shield(EntityPlayerMP player) {
        player.addPotionEffect(new PotionEffect(MobEffects.RESISTANCE, 100000, 4));
    }

    static void kill(EntityLivingBase entity) {
        entity.attackEntityFrom(DamageSource.OUT_OF_WORLD, 10000);
    }

    static ItemStack item(EntityItem item) {
        return ItemStack.of(item.getItem());
    }

    static void use(BlockPos pos) {
        MC.playerController.processRightClickBlock(MC.player, MC.world, V.pos(pos), EnumFacing.SOUTH, new Vec3d(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 1), EnumHand.MAIN_HAND);
    }

    static void click(int slot, int button, int mode) {
        MC.playerController.windowClick(MC.player.openContainer.windowId, slot, button, ClickType.values()[mode], MC.player);
    }

    static int seen(int slot) {
        return MC.player.openContainer.inventorySlots.get(slot).getStack().getCount();
    }

    static int carried() {
        return MC.player.inventory.getItemStack().getCount();
    }

    static boolean automation(TroveChestBlockEntity chest) {
        IItemHandler items = chest.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, EnumFacing.UP);
        return items != null && items.getSlots() == 54 && items.extractItem(0, 64, true).getCount() == 64;
    }

    private Dev() {}
}
