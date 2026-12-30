package com.pyding.trove;

import com.mojang.serialization.Codec;
import com.pyding.trove.block.TroveChestBlock;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.item.TroveChestItem;
import com.pyding.trove.item.TroveKeyItem;
import com.pyding.trove.loot.AddKeyLoot;
import com.pyding.trove.menu.TroveChestMenu;
import com.pyding.trove.worldgen.TrovePiece;
import com.pyding.trove.worldgen.TroveStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraftforge.common.extensions.IForgeMenuType;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public final class ModRegistry {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, TroveOfWonders.MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, TroveOfWonders.MODID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, TroveOfWonders.MODID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(ForgeRegistries.MENU_TYPES, TroveOfWonders.MODID);
    private static final DeferredRegister<StructureType<?>> STRUCTURES = DeferredRegister.create(Registries.STRUCTURE_TYPE, TroveOfWonders.MODID);
    private static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, TroveOfWonders.MODID);
    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT = DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, TroveOfWonders.MODID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, TroveOfWonders.MODID);

    public static final Map<ChestType, Supplier<TroveChestBlock>> CHESTS = new EnumMap<>(ChestType.class);
    public static final Map<ChestType, Supplier<TroveChestItem>> CHEST_ITEMS = new EnumMap<>(ChestType.class);
    public static final Map<ChestType, Supplier<TroveKeyItem>> KEYS = new EnumMap<>(ChestType.class);

    static {
        for (ChestType type : ChestType.values()) {
            String name = type.getSerializedName();
            CHESTS.put(type, BLOCKS.register(name + "_chest", () -> new TroveChestBlock(type, BlockBehaviour.Properties.of()
                    .strength(3.5F, 1200F).sound(SoundType.WOOD).noOcclusion().lightLevel(s -> type == ChestType.DESERT ? 0 : 7))));
            CHEST_ITEMS.put(type, ITEMS.register(name + "_chest", () -> new TroveChestItem(CHESTS.get(type).get(), type,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant())));
            KEYS.put(type, ITEMS.register(name + "_key", () -> new TroveKeyItem(type, new Item.Properties().stacksTo(16).rarity(Rarity.RARE).fireResistant())));
        }
    }

    public static final Supplier<BlockEntityType<TroveChestBlockEntity>> CHEST_BE = BLOCK_ENTITIES.register("trove_chest",
            () -> BlockEntityType.Builder.of(TroveChestBlockEntity::new, CHESTS.values().stream().map(Supplier::get).toArray(TroveChestBlock[]::new)).build(null));

    public static final Supplier<MenuType<TroveChestMenu>> CHEST_MENU = MENUS.register("trove_chest",
            () -> IForgeMenuType.create((id, inventory, buf) -> new TroveChestMenu(id, inventory, ChestType.STREAM_CODEC.decode(buf))));

    public static final Supplier<StructureType<TroveStructure>> STRUCTURE = STRUCTURES.register("dungeon", () -> () -> TroveStructure.CODEC);
    public static final Supplier<StructurePieceType> PIECE = PIECES.register("dungeon", () -> (StructurePieceType.ContextlessType) TrovePiece::new);

    static {
        LOOT.register("add_key", () -> AddKeyLoot.CODEC);
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.trove_of_wonders"))
                .icon(() -> new ItemStack(CHEST_ITEMS.get(ChestType.WATER).get()))
                .displayItems((params, out) -> {
                    CHEST_ITEMS.values().forEach(item -> out.accept(item.get()));
                    KEYS.values().forEach(item -> out.accept(item.get()));
                    CHEST_ITEMS.values().forEach(item -> {
                        ItemStack stack = new ItemStack(item.get());
                        stack.set(SEALED.get(), true);
                        out.accept(stack);
                    });
                }).build());
    }

    static void register(IEventBus bus) {
        for (DeferredRegister<?> register : new DeferredRegister<?>[]{BLOCKS, ITEMS, BLOCK_ENTITIES, MENUS, STRUCTURES, PIECES, LOOT, TABS}) register.register(bus);
    }

    public static ItemStack key(ChestType type) {
        return new ItemStack(KEYS.get(type).get());
    }

    private ModRegistry() {}
}
