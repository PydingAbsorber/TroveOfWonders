package com.pyding.trove;

import com.pyding.trove.block.TroveChestBlock;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.item.TroveChestItem;
import com.pyding.trove.item.TroveKeyItem;
import com.pyding.trove.loot.KeyDrops;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.worldgen.Dungeons;
import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.LootEntry;
import net.minecraft.world.storage.loot.LootEntryItem;
import net.minecraft.world.storage.loot.LootPool;
import net.minecraft.world.storage.loot.RandomValueRange;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.minecraft.world.storage.loot.functions.LootFunction;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.common.registry.VillagerRegistry;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;
import java.util.function.Supplier;

public final class ModRegistry {
    public static final Map<ChestType, Supplier<TroveChestBlock>> CHESTS = new EnumMap<>(ChestType.class);
    public static final Map<ChestType, Supplier<TroveChestItem>> CHEST_ITEMS = new EnumMap<>(ChestType.class);
    public static final Map<ChestType, Supplier<TroveKeyItem>> KEYS = new EnumMap<>(ChestType.class);
    public static final CreativeTabs TAB = new CreativeTabs("trove_of_wonders") {
        @Override
        public net.minecraft.item.ItemStack createIcon() {
            return new net.minecraft.item.ItemStack(CHEST_ITEMS.get(ChestType.WATER).get());
        }

        @Override
        public void displayAllRelevantItems(NonNullList<net.minecraft.item.ItemStack> out) {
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
            TroveChestItem item = new TroveChestItem(block);
            TroveKeyItem key = new TroveKeyItem(type);
            block.setCreativeTab(TAB);
            key.setCreativeTab(TAB);
            CHESTS.put(type, () -> block);
            CHEST_ITEMS.put(type, () -> item);
            KEYS.put(type, () -> key);
        }
        MinecraftForge.EVENT_BUS.register(new ModRegistry());
        GameRegistry.registerTileEntity(TroveChestBlockEntity.class, TroveOfWonders.id("trove_chest"));
        GameRegistry.registerWorldGenerator((random, chunkX, chunkZ, world, generator, provider) -> Dungeons.populate(world, chunkX, chunkZ), 100);
    }

    @SubscribeEvent
    public void blocks(RegistryEvent.Register<Block> event) {
        CHESTS.values().forEach(block -> event.getRegistry().register(block.get()));
    }

    @SubscribeEvent
    public void items(RegistryEvent.Register<Item> event) {
        CHEST_ITEMS.values().forEach(item -> event.getRegistry().register(item.get()));
        KEYS.values().forEach(item -> event.getRegistry().register(item.get()));
    }

    private static final class Chance implements LootCondition {
        @Override
        public boolean testCondition(Random random, LootContext context) {
            return TroveConfig.KEYS_OBTAINABLE.get() && random.nextFloat() < TroveConfig.KEY_CHEST_CHANCE.get();
        }
    }

    @SubscribeEvent
    public void loot(LootTableLoadEvent event) {
        String path = event.getName().getPath();
        if (!path.startsWith("chests/") && !path.equals("gameplay/fishing/treasure")) return;
        KeyDrops.chestType(event.getName().toString()).ifPresent(type -> event.getTable().addPool(new LootPool(
                new LootEntry[]{new LootEntryItem(KEYS.get(type).get(), 1, 0, new LootFunction[0], new LootCondition[0], "trove_of_wonders:key")},
                new LootCondition[]{new Chance()}, new RandomValueRange(1), new RandomValueRange(0), "trove_of_wonders:key")));
    }

    static void init() {
        sell("priest", 0, ChestType.MAGIC, 56);
        sell("farmer", 1, ChestType.WATER, 48);
        sell("librarian", 1, ChestType.DESERT, 48);
        sell("smith", 1, ChestType.WEAPON, 48);
        sell("butcher", 0, ChestType.TYCOON, 40);
    }

    private static void sell(String profession, int career, ChestType type, int emeralds) {
        VillagerRegistry.VillagerProfession owner = ForgeRegistries.VILLAGER_PROFESSIONS.getValue(new ResourceLocation(profession));
        if (owner != null) owner.getCareer(career).addTrade(4, (merchant, recipes, random) -> {
            if (TroveConfig.KEYS_OBTAINABLE.get() && TroveConfig.KEY_TRADES.get())
                recipes.add(new MerchantRecipe(new net.minecraft.item.ItemStack(Items.EMERALD, emeralds), net.minecraft.item.ItemStack.EMPTY, key(type).raw(), 0, 1));
        });
    }

    public static ItemStack key(ChestType type) {
        return new ItemStack(KEYS.get(type).get());
    }

    private ModRegistry() {}
}
