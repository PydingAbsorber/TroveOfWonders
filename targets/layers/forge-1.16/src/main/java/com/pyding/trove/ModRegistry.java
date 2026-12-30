package com.pyding.trove;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.pyding.trove.block.TroveChestBlock;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.item.TroveChestItem;
import com.pyding.trove.item.TroveKeyItem;
import com.pyding.trove.loot.AddKeyLoot;
import com.pyding.trove.menu.TroveChestMenu;
import com.pyding.trove.worldgen.DungeonKind;
import com.pyding.trove.worldgen.TrovePiece;
import com.pyding.trove.worldgen.TroveStructure;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.StructureSettings;
import net.minecraft.world.level.levelgen.feature.ConfiguredStructureFeature;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.levelgen.feature.StructurePieceType;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.StructureFeatureConfiguration;
import net.minecraft.world.level.material.Material;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.common.loot.GlobalLootModifierSerializer;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public final class ModRegistry {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, TroveOfWonders.MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, TroveOfWonders.MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.TILE_ENTITIES, TroveOfWonders.MODID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.CONTAINERS, TroveOfWonders.MODID);
    private static final DeferredRegister<StructureFeature<?>> FEATURES = DeferredRegister.create(ForgeRegistries.STRUCTURE_FEATURES, TroveOfWonders.MODID);
    private static final DeferredRegister<GlobalLootModifierSerializer<?>> LOOT = DeferredRegister.create(ForgeRegistries.LOOT_MODIFIER_SERIALIZERS, TroveOfWonders.MODID);

    public static final CreativeModeTab TAB = new CreativeModeTab("trove_of_wonders") {
        @Override
        public ItemStack makeIcon() {
            return new ItemStack(CHEST_ITEMS.get(ChestType.WATER).get());
        }

        @Override
        public void fillItemList(NonNullList<ItemStack> out) {
            CHEST_ITEMS.values().forEach(item -> out.add(new ItemStack(item.get())));
            KEYS.values().forEach(item -> out.add(new ItemStack(item.get())));
            CHEST_ITEMS.values().forEach(item -> {
                ItemStack stack = new ItemStack(item.get());
                stack.getOrCreateTag().putBoolean("Sealed", true);
                out.add(stack);
            });
        }
    };
    public static final Map<ChestType, Supplier<TroveChestBlock>> CHESTS = new EnumMap<>(ChestType.class);
    public static final Map<ChestType, Supplier<TroveChestItem>> CHEST_ITEMS = new EnumMap<>(ChestType.class);
    public static final Map<ChestType, Supplier<TroveKeyItem>> KEYS = new EnumMap<>(ChestType.class);
    public static final Map<DungeonKind, TroveStructure> STRUCTURES = new EnumMap<>(DungeonKind.class);
    private static final Map<DungeonKind, ConfiguredStructureFeature<?, ?>> CONFIGURED = new EnumMap<>(DungeonKind.class);

    static {
        for (ChestType type : ChestType.values()) {
            String name = type.getSerializedName();
            CHESTS.put(type, BLOCKS.register(name + "_chest", () -> new TroveChestBlock(type, BlockBehaviour.Properties.of(Material.WOOD)
                    .strength(3.5F, 1200F).sound(SoundType.WOOD).noOcclusion().lightLevel(s -> type == ChestType.DESERT ? 0 : 7))));
            CHEST_ITEMS.put(type, ITEMS.register(name + "_chest", () -> new TroveChestItem(CHESTS.get(type).get(), type,
                    new Item.Properties().tab(TAB).rarity(Rarity.EPIC).fireResistant().setISTER(() -> com.pyding.trove.client.render.TroveItemRenderer::new))));
            KEYS.put(type, ITEMS.register(name + "_key", () -> new TroveKeyItem(type, new Item.Properties().tab(TAB).stacksTo(16).rarity(Rarity.RARE).fireResistant())));
        }
        for (DungeonKind kind : DungeonKind.values()) {
            FEATURES.register(kind.getSerializedName(), () -> {
                TroveStructure structure = new TroveStructure(kind);
                STRUCTURES.put(kind, structure);
                return structure;
            });
        }
        LOOT.register("add_key", AddKeyLoot.Serializer::new);
    }

    public static final Supplier<BlockEntityType<TroveChestBlockEntity>> CHEST_BE = BLOCK_ENTITIES.register("trove_chest",
            () -> BlockEntityType.Builder.of(() -> new TroveChestBlockEntity(), CHESTS.values().stream().map(Supplier::get).toArray(TroveChestBlock[]::new)).build(null));
    public static final Supplier<MenuType<TroveChestMenu>> CHEST_MENU = MENUS.register("trove_chest",
            () -> IForgeContainerType.create((id, inventory, buf) -> new TroveChestMenu(id, inventory, ChestType.STREAM_CODEC.decode(buf))));
    private static final StructurePieceType PIECE_TYPE = Registry.register(Registry.STRUCTURE_PIECE, TroveOfWonders.id("dungeon"), (structures, tag) -> new TrovePiece(tag));
    public static final Supplier<StructurePieceType> PIECE = () -> PIECE_TYPE;

    static void register(IEventBus bus) {
        for (DeferredRegister<?> register : new DeferredRegister<?>[]{BLOCKS, ITEMS, BLOCK_ENTITIES, MENUS, FEATURES, LOOT}) register.register(bus);
        bus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(ModRegistry::structures));
        MinecraftForge.EVENT_BUS.addListener(EventPriority.HIGH, (BiomeLoadingEvent event) -> CONFIGURED.forEach((kind, configured) -> {
            if (event.getName() != null && STRUCTURES.get(kind).fits(event.getName(), event.getCategory())) event.getGeneration().addStructureStart(configured);
        }));
        MinecraftForge.EVENT_BUS.addListener((WorldEvent.Load event) -> {
            if (event.getWorld() instanceof ServerLevel level) addTo(level.getChunkSource().getGenerator().getSettings());
        });
    }

    private static void structures() {
        ImmutableMap.Builder<StructureFeature<?>, StructureFeatureConfiguration> defaults = ImmutableMap.builder();
        defaults.putAll(StructureSettings.DEFAULTS);
        ImmutableList.Builder<StructureFeature<?>> bearded = ImmutableList.builder();
        bearded.addAll(StructureFeature.NOISE_AFFECTING_FEATURES);
        STRUCTURES.forEach((kind, structure) -> {
            StructureFeature.STRUCTURES_REGISTRY.put(structure.getFeatureName(), structure);
            defaults.put(structure, structure.placement());
            if (structure.adjustsSurface()) bearded.add(structure);
            CONFIGURED.put(kind, Registry.register(BuiltinRegistries.CONFIGURED_STRUCTURE_FEATURE, TroveOfWonders.id(kind.getSerializedName()), structure.configured(FeatureConfiguration.NONE)));
        });
        StructureSettings.DEFAULTS = defaults.build();
        StructureFeature.NOISE_AFFECTING_FEATURES = bearded.build();
        BuiltinRegistries.NOISE_GENERATOR_SETTINGS.forEach(settings -> addTo(settings.structureSettings()));
    }

    private static void addTo(StructureSettings settings) {
        Map<StructureFeature<?>, StructureFeatureConfiguration> all = new HashMap<>(settings.structureConfig());
        STRUCTURES.values().forEach(structure -> all.putIfAbsent(structure, structure.placement()));
        settings.structureConfig = all;
    }

    public static ItemStack key(ChestType type) {
        return new ItemStack(KEYS.get(type).get());
    }

    private ModRegistry() {}
}
