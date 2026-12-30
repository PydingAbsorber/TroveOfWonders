package com.pyding.trove;

import com.pyding.trove.block.TroveChestBlock;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.item.TroveChestItem;
import com.pyding.trove.item.TroveKeyItem;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.old.V;
import com.pyding.trove.worldgen.Dungeons;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.common.registry.VillagerRegistry;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.WeightedRandomFishable;
import net.minecraft.village.MerchantRecipe;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.common.FishingHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;

public final class ModRegistry {
    public static final Map<ChestType, Supplier<TroveChestBlock>> CHESTS = new EnumMap<>(ChestType.class);
    public static final Map<ChestType, Supplier<TroveChestItem>> CHEST_ITEMS = new EnumMap<>(ChestType.class);
    public static final Map<ChestType, Supplier<TroveKeyItem>> KEYS = new EnumMap<>(ChestType.class);
    private static final int KEY_WEIGHT = 20, TREASURES = 7;
    private static final float TRADE_CHANCE = 0.3F;

    public static final CreativeTabs TAB = new CreativeTabs("trove_of_wonders") {
        @Override
        public Item getTabIconItem() {
            return CHEST_ITEMS.get(ChestType.WATER).get();
        }

        @Override
        @SuppressWarnings("unchecked")
        public void displayAllReleventItems(List out) {
            CHEST_ITEMS.values().forEach(item -> out.add(new net.minecraft.item.ItemStack(item.get())));
            KEYS.values().forEach(item -> out.add(new net.minecraft.item.ItemStack(item.get())));
            CHEST_ITEMS.values().forEach(item -> {
                ItemStack stack = new ItemStack(item.get());
                stack.getOrCreateTag().putBoolean("Sealed", true);
                out.add(stack.raw());
            });
        }
    };

    static void register() {
        for (ChestType type : ChestType.values()) {
            TroveChestBlock block = new TroveChestBlock(type);
            TroveKeyItem key = new TroveKeyItem(type);
            block.setCreativeTab(TAB);
            key.setCreativeTab(TAB);
            GameRegistry.registerBlock(block, TroveChestItem.class, type.getSerializedName() + "_chest");
            GameRegistry.registerItem(key, type.getSerializedName() + "_key");
            TroveChestItem item = (TroveChestItem) Item.getItemFromBlock(block);
            CHESTS.put(type, () -> block);
            CHEST_ITEMS.put(type, () -> item);
            KEYS.put(type, () -> key);
        }
        MinecraftForge.EVENT_BUS.register(new ModRegistry());
        FMLCommonHandler.instance().bus().register(new ModRegistry());
        GameRegistry.registerTileEntity(TroveChestBlockEntity.class, "trove_of_wonders:trove_chest");
        GameRegistry.registerWorldGenerator((random, chunkX, chunkZ, world, generator, provider) -> Dungeons.populate(world, chunkX, chunkZ), 100);
    }

    @SubscribeEvent
    public void serverTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) V.runTasks();
    }

    @SubscribeEvent
    public void sparkle(LivingEvent.LivingUpdateEvent event) {
        V.sparkle(event.entityLiving);
    }

    private static final class KeyLoot extends WeightedRandomChestContent {
        private final String hook;
        private float expected;

        KeyLoot(String hook, ChestType type) {
            super(key(type).raw(), 1, 1, KEY_WEIGHT);
            this.hook = hook;
        }

        @Override
        protected net.minecraft.item.ItemStack[] generateChestContent(Random random, IInventory chest) {
            ChestGenHooks info = ChestGenHooks.getInfo(hook);
            WeightedRandomChestContent[] all = info.getItems(random);
            if (expected == 0) {
                int total = 0;
                for (WeightedRandomChestContent entry : all) total += entry.itemWeight;
                expected = (info.getMin() + info.getMax()) / 2F * KEY_WEIGHT / total;
            }
            if (TroveConfig.KEYS_OBTAINABLE.get() && random.nextFloat() < TroveConfig.KEY_CHEST_CHANCE.get() / expected) return new net.minecraft.item.ItemStack[]{theItemId.copy()};
            WeightedRandomChestContent other = this;
            for (int i = 0; i < 20 && other instanceof KeyLoot; i++) other = all[random.nextInt(all.length)];
            return other instanceof KeyLoot ? new net.minecraft.item.ItemStack[0] : ChestGenHooks.generateStacks(random, other.theItemId, other.theMinimumChanceToGenerateItem, other.theMaximumChanceToGenerateItem);
        }
    }

    private static final class KeyCatch extends WeightedRandomFishable {
        KeyCatch() {
            super(key(ChestType.WATER).raw(), 1);
        }

        @Override
        public net.minecraft.item.ItemStack func_150708_a(Random random) {
            boolean lucky = TroveConfig.KEYS_OBTAINABLE.get() && random.nextFloat() < TroveConfig.KEY_CHEST_CHANCE.get() * TREASURES;
            return lucky ? key(ChestType.WATER).raw() : new net.minecraft.item.ItemStack(Items.name_tag);
        }
    }

    static void init() {
        loot(ChestGenHooks.VILLAGE_BLACKSMITH, ChestType.WEAPON);
        loot(ChestGenHooks.PYRAMID_DESERT_CHEST, ChestType.DESERT);
        loot(ChestGenHooks.PYRAMID_JUNGLE_CHEST, ChestType.DESERT);
        loot(ChestGenHooks.STRONGHOLD_LIBRARY, ChestType.MAGIC);
        loot(ChestGenHooks.MINESHAFT_CORRIDOR, ChestType.TYCOON);
        loot(ChestGenHooks.DUNGEON_CHEST, ChestType.TYCOON);
        FishingHooks.addTreasure(new KeyCatch());
        sell(0, ChestType.WATER, 48);
        sell(1, ChestType.DESERT, 48);
        sell(2, ChestType.MAGIC, 56);
        sell(3, ChestType.WEAPON, 48);
        sell(4, ChestType.TYCOON, 40);
    }

    private static void loot(String hook, ChestType type) {
        ChestGenHooks.addItem(hook, new KeyLoot(hook, type));
    }

    @SuppressWarnings("unchecked")
    private static void sell(int profession, ChestType type, int emeralds) {
        VillagerRegistry.instance().registerVillageTradeHandler(profession, (villager, recipes, random) -> {
            if (!TroveConfig.KEYS_OBTAINABLE.get() || !TroveConfig.KEY_TRADES.get() || random.nextFloat() >= TRADE_CHANCE) return;
            MerchantRecipe recipe = new MerchantRecipe(new net.minecraft.item.ItemStack(Items.emerald, emeralds), key(type).raw());
            recipe.func_82783_a(-6);
            recipes.add(recipe);
        });
    }

    public static ItemStack key(ChestType type) {
        return new ItemStack(KEYS.get(type).get());
    }

    private ModRegistry() {}
}
