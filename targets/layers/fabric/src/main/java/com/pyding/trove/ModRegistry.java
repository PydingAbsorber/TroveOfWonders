package com.pyding.trove;

import com.mojang.serialization.Codec;
import com.pyding.trove.block.TroveChestBlock;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.item.TroveChestItem;
import com.pyding.trove.item.TroveKeyItem;
import com.pyding.trove.menu.TroveChestMenu;
import com.pyding.trove.shim.BulkStorage;
import com.pyding.trove.worldgen.TrovePiece;
import com.pyding.trove.worldgen.TroveStructure;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

public final class ModRegistry {
    public static final Map<ChestType, Supplier<TroveChestBlock>> CHESTS = new EnumMap<>(ChestType.class);
    public static final Map<ChestType, Supplier<TroveChestItem>> CHEST_ITEMS = new EnumMap<>(ChestType.class);
    public static final Map<ChestType, Supplier<TroveKeyItem>> KEYS = new EnumMap<>(ChestType.class);

    public static final Supplier<DataComponentType<Boolean>> SEALED = register(BuiltInRegistries.DATA_COMPONENT_TYPE, "sealed",
            DataComponentType.<Boolean>builder().persistent(Codec.BOOL).networkSynchronized(ByteBufCodecs.BOOL).build());

    static {
        for (ChestType type : ChestType.values()) {
            String name = type.getSerializedName();
            CHESTS.put(type, register(BuiltInRegistries.BLOCK, name + "_chest", new TroveChestBlock(type, BlockBehaviour.Properties.of()
                    .strength(3.5F, 1200F).sound(SoundType.WOOD).noOcclusion().lightLevel(s -> type == ChestType.DESERT ? 0 : 7))));
            CHEST_ITEMS.put(type, register(BuiltInRegistries.ITEM, name + "_chest", new TroveChestItem(CHESTS.get(type).get(), type,
                    new Item.Properties().rarity(Rarity.EPIC).fireResistant())));
            KEYS.put(type, register(BuiltInRegistries.ITEM, name + "_key", new TroveKeyItem(type, new Item.Properties().stacksTo(16).rarity(Rarity.RARE).fireResistant())));
        }
    }

    public static final Supplier<BlockEntityType<TroveChestBlockEntity>> CHEST_BE = register(BuiltInRegistries.BLOCK_ENTITY_TYPE, "trove_chest",
            BlockEntityType.Builder.of(TroveChestBlockEntity::new, CHESTS.values().stream().map(Supplier::get).toArray(TroveChestBlock[]::new)).build(null));

    public static final Supplier<MenuType<TroveChestMenu>> CHEST_MENU = register(BuiltInRegistries.MENU, "trove_chest",
            new ExtendedScreenHandlerType<>((id, inventory, type) -> new TroveChestMenu(id, inventory, type), ChestType.STREAM_CODEC));

    public static final Supplier<StructureType<TroveStructure>> STRUCTURE = register(BuiltInRegistries.STRUCTURE_TYPE, "dungeon", () -> TroveStructure.CODEC);
    public static final Supplier<StructurePieceType> PIECE = register(BuiltInRegistries.STRUCTURE_PIECE, "dungeon", (StructurePieceType.ContextlessType) TrovePiece::new);

    private static <R, T extends R> Supplier<T> register(Registry<R> registry, String name, T value) {
        T registered = Registry.register(registry, TroveOfWonders.id(name), value);
        return () -> registered;
    }

    static void register() {
        Platform.init();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, TroveOfWonders.id("main"), FabricItemGroup.builder()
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
        ItemStorage.SIDED.registerForBlockEntity((be, side) -> be.isSealed() ? null : new BulkStorage(be.inventory()), CHEST_BE.get());
    }

    public static ItemStack key(ChestType type) {
        return new ItemStack(KEYS.get(type).get());
    }

    private ModRegistry() {}
}
