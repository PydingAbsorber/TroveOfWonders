package com.pyding.trove;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.pyding.trove.block.TroveChestBlock;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.game.BoardData;
import com.pyding.trove.game.Pity;
import com.pyding.trove.item.TroveKeyItem;
import com.pyding.trove.item.TroveChestItem;
import com.pyding.trove.loot.AddKeyModifier;
import com.pyding.trove.menu.TroveChestMenu;
import com.pyding.trove.worldgen.TrovePiece;
import com.pyding.trove.worldgen.TroveStructure;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.EnumMap;
import java.util.Map;

public final class ModRegistry {
    private static final String ID = TroveOfWonders.MODID;

    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);
    private static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, ID);
    private static final DeferredRegister<StructureType<?>> STRUCTURES = DeferredRegister.create(Registries.STRUCTURE_TYPE, ID);
    private static final DeferredRegister<StructurePieceType> PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, ID);
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, ID);
    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ID);

    public static final Map<ChestType, DeferredBlock<TroveChestBlock>> CHESTS = new EnumMap<>(ChestType.class);
    public static final Map<ChestType, DeferredItem<TroveChestItem>> CHEST_ITEMS = new EnumMap<>(ChestType.class);
    public static final Map<ChestType, DeferredItem<TroveKeyItem>> KEYS = new EnumMap<>(ChestType.class);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Boolean>> SEALED =
            COMPONENTS.registerComponentType("sealed", b -> b.persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL));

    static {
        for (ChestType type : ChestType.values()) {
            String name = type.getSerializedName();
            CHESTS.put(type, BLOCKS.register(name + "_chest", () -> new TroveChestBlock(type, BlockBehaviour.Properties.of()
                    .strength(3.5F, 1200F).sound(SoundType.WOOD).noOcclusion()
                    .lightLevel(s -> type == ChestType.DESERT ? 0 : 7))));
            CHEST_ITEMS.put(type, ITEMS.register(name + "_chest", () -> new TroveChestItem(CHESTS.get(type).get(), type,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant())));
            KEYS.put(type, ITEMS.register(name + "_key", () -> new TroveKeyItem(type, new Item.Properties().stacksTo(16).rarity(Rarity.RARE).fireResistant())));
        }
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TroveChestBlockEntity>> CHEST_BE = BLOCK_ENTITIES.register("trove_chest",
            () -> BlockEntityType.Builder.of(TroveChestBlockEntity::new, CHESTS.values().stream().map(DeferredBlock::get).toArray(TroveChestBlock[]::new)).build(null));

    public static final DeferredHolder<MenuType<?>, MenuType<TroveChestMenu>> CHEST_MENU = MENUS.register("trove_chest",
            () -> IMenuTypeExtension.create(TroveChestMenu::new));

    public static final DeferredHolder<StructureType<?>, StructureType<TroveStructure>> STRUCTURE = STRUCTURES.register("dungeon", () -> () -> TroveStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> PIECE = PIECES.register("dungeon", () -> (StructurePieceType.ContextlessType) TrovePiece::new);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<BoardData>> BOARD = ATTACHMENTS.register("tycoon_board",
            () -> AttachmentType.serializable(BoardData::new).copyOnDeath().build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<Pity>> PITY = ATTACHMENTS.register("pity",
            () -> AttachmentType.builder(() -> Pity.NONE).serialize(Pity.CODEC).copyOnDeath().build());

    public static final DeferredHolder<MapCodec<? extends IGlobalLootModifier>, MapCodec<AddKeyModifier>> ADD_KEY = LOOT_MODIFIERS.register("add_key", () -> AddKeyModifier.CODEC);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.trove_of_wonders"))
            .withTabsBefore(CreativeModeTabs.SPAWN_EGGS)
            .icon(() -> new ItemStack(CHEST_ITEMS.get(ChestType.WATER).get()))
            .displayItems((params, out) -> {
                CHEST_ITEMS.values().forEach(out::accept);
                KEYS.values().forEach(out::accept);
                CHEST_ITEMS.values().forEach(item -> {
                    ItemStack stack = new ItemStack(item.get());
                    stack.set(SEALED.get(), true);
                    out.accept(stack);
                });
            }).build());

    static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        MENUS.register(bus);
        TABS.register(bus);
        COMPONENTS.register(bus);
        STRUCTURES.register(bus);
        PIECES.register(bus);
        ATTACHMENTS.register(bus);
        LOOT_MODIFIERS.register(bus);
        bus.addListener((RegisterCapabilitiesEvent event) -> event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, CHEST_BE.get(),
                (be, side) -> be.isSealed() ? null : be.inventory()));
    }

    public static ItemStack key(ChestType type) {
        return new ItemStack(KEYS.get(type).get());
    }

    private ModRegistry() {}
}
