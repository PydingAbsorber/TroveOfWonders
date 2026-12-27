package com.pyding.trove.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.TroveConfig;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import com.pyding.trove.worldgen.BarrelLoot;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AddKeyModifier extends LootModifier {
    public static final MapCodec<AddKeyModifier> CODEC = RecordCodecBuilder.mapCodec(i -> codecStart(i).apply(i, AddKeyModifier::new));

    private static final Map<ChestType, List<String>> CHESTS = new LinkedHashMap<>();

    static {
        CHESTS.put(ChestType.WEAPON, List.of("weaponsmith", "armorer", "pillager_outpost", "trial_chambers/"));
        CHESTS.put(ChestType.DESERT, List.of("desert", "pyramid", "cataclysm:chests/cursed", "tomb"));
        CHESTS.put(ChestType.WATER, List.of("buried_treasure", "shipwreck", "underwater_ruin", "sunken", "ocean", "gameplay/fishing/treasure"));
        CHESTS.put(ChestType.CASINO, List.of("bastion", "nether_bridge", "ruined_portal"));
        CHESTS.put(ChestType.MAGIC, List.of("stronghold_library", "end_city", "ancient_city", "woodland_mansion", "irons_spellbooks:", "ars_nouveau:", "astralsorcery:", "wizard", "library"));
        CHESTS.put(ChestType.TYCOON, List.of("village/", "abandoned_mineshaft", "simple_dungeon"));
    }

    private record MobDrop(ChestType type, float chance) {}

    private static final Map<String, MobDrop> MOBS = Map.ofEntries(
            Map.entry("minecraft:entities/husk", new MobDrop(ChestType.DESERT, 0.005F)),
            Map.entry("cataclysm:entities/koboleton", new MobDrop(ChestType.DESERT, 0.03F)),
            Map.entry("cataclysm:entities/kobolediator", new MobDrop(ChestType.DESERT, 0.5F)),
            Map.entry("cataclysm:entities/ancient_remnant", new MobDrop(ChestType.DESERT, 1F)),
            Map.entry("minecraft:entities/drowned", new MobDrop(ChestType.WATER, 0.005F)),
            Map.entry("minecraft:entities/guardian", new MobDrop(ChestType.WATER, 0.015F)),
            Map.entry("minecraft:entities/elder_guardian", new MobDrop(ChestType.WATER, 0.5F)),
            Map.entry("cataclysm:entities/the_leviathan", new MobDrop(ChestType.WATER, 1F)),
            Map.entry("minecraft:entities/piglin_brute", new MobDrop(ChestType.CASINO, 0.08F)),
            Map.entry("minecraft:entities/witch", new MobDrop(ChestType.MAGIC, 0.02F)),
            Map.entry("minecraft:entities/evoker", new MobDrop(ChestType.MAGIC, 0.12F)),
            Map.entry("irons_spellbooks:entities/dead_king", new MobDrop(ChestType.MAGIC, 1F)),
            Map.entry("minecraft:entities/pillager", new MobDrop(ChestType.TYCOON, 0.01F)),
            Map.entry("minecraft:entities/ravager", new MobDrop(ChestType.TYCOON, 0.15F)),
            Map.entry("minecraft:entities/vindicator", new MobDrop(ChestType.WEAPON, 0.02F)),
            Map.entry("minecraft:entities/wither_skeleton", new MobDrop(ChestType.WEAPON, 0.01F)),
            Map.entry("minecraft:entities/breeze", new MobDrop(ChestType.WEAPON, 0.04F)),
            Map.entry("cataclysm:entities/elite_draugr", new MobDrop(ChestType.WEAPON, 0.03F)),
            Map.entry("cataclysm:entities/ignited_berserker", new MobDrop(ChestType.WEAPON, 0.05F)),
            Map.entry("cataclysm:entities/ignis", new MobDrop(ChestType.WEAPON, 1F)),
            Map.entry("cataclysm:entities/maledictus", new MobDrop(ChestType.WEAPON, 1F)),
            Map.entry("twilightforest:entities/knight_phantom", new MobDrop(ChestType.WEAPON, 0.15F)));

    public AddKeyModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!TroveConfig.KEYS_OBTAINABLE.get()) return loot;
        ResourceLocation table = context.getQueriedLootTableId();
        String path = table.getPath();
        if (table.equals(net.minecraft.world.level.storage.loot.BuiltInLootTables.PIGLIN_BARTERING.location())) {
            if (context.getRandom().nextFloat() < TroveConfig.KEY_BARTER_CHANCE.get()) {
                loot.clear();
                loot.add(ModRegistry.key(ChestType.CASINO));
            }
        } else if (path.startsWith("entities/")) {
            MobDrop drop = MOBS.get(table.toString());
            if (drop != null && context.getRandom().nextFloat() < drop.chance * TroveConfig.KEY_MOB_MULTIPLIER.get()) loot.add(ModRegistry.key(drop.type));
        } else if (path.startsWith("chests/") || path.equals("gameplay/fishing/treasure")) {
            ChestType type = chestTable(table);
            if (type != null && context.getRandom().nextFloat() < TroveConfig.KEY_CHEST_CHANCE.get()) loot.add(ModRegistry.key(type));
            Vec3 origin = context.getParamOrNull(LootContextParams.ORIGIN);
            BlockEntity container = origin == null ? null : context.getLevel().getBlockEntity(BlockPos.containing(origin));
            if (container != null) loot.addAll(BarrelLoot.takeKeys(container));
        }
        return loot;
    }

    @Nullable
    private static ChestType chestTable(ResourceLocation table) {
        String full = table.toString();
        for (Map.Entry<ChestType, List<String>> entry : CHESTS.entrySet()) {
            for (String part : entry.getValue()) if (full.contains(part)) return entry.getKey();
        }
        return null;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}
