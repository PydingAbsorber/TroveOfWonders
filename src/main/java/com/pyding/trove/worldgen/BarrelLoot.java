package com.pyding.trove.worldgen;

import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.Platform;
import com.pyding.trove.TroveOfWonders;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public record BarrelLoot(ResourceLocation table, List<ChestType> keys) {
    private static final String KEYS = "trove_of_wonders:keys";
    private static final ResourceLocation CASINO_COMMON = ResourceLocation.withDefaultNamespace("chests/nether_bridge");
    private static final ResourceLocation CASINO_BEST = ResourceLocation.withDefaultNamespace("chests/bastion_treasure");
    private static final ResourceLocation TOWER_COMMON = TroveOfWonders.id("chests/magic_tower");
    private static final int BARRELS = 4;
    private static final int MAX_KEYS = 3;

    static BarrelLoot of(DungeonKind kind, long seed, int corner) {
        ResourceLocation usual = ResourceLocation.withDefaultNamespace(kind.lootTable);
        if (kind != DungeonKind.INFERNAL_CASINO && kind != DungeonKind.MAGIC_TOWER) return new BarrelLoot(usual, List.of());
        RandomSource random = RandomSource.create(seed ^ 0x5DEECE66DL);
        boolean best = random.nextInt(BARRELS) == corner;
        List<ChestType> others = Arrays.stream(ChestType.values()).filter(type -> type != kind.chest).toList();
        List<ChestType> keys = new ArrayList<>();
        for (int i = 1 + random.nextInt(MAX_KEYS); i > 0; i--) {
            ChestType type = others.get(random.nextInt(others.size()));
            if (random.nextInt(BARRELS) == corner) keys.add(type);
        }
        if (kind == DungeonKind.INFERNAL_CASINO) return new BarrelLoot(best ? CASINO_BEST : CASINO_COMMON, keys);
        return new BarrelLoot(best ? usual : TOWER_COMMON, keys);
    }

    void hideKeys(BlockEntity barrel) {
        if (keys.isEmpty()) return;
        Platform.data(barrel).putIntArray(KEYS, keys.stream().map(Enum::ordinal).toList());
        barrel.setChanged();
    }

    public static List<ItemStack> takeKeys(BlockEntity barrel) {
        if (!Platform.data(barrel).contains(KEYS)) return List.of();
        int[] types = Platform.data(barrel).getIntArray(KEYS);
        Platform.data(barrel).remove(KEYS);
        barrel.setChanged();
        return Arrays.stream(types).filter(i -> i >= 0 && i < ChestType.values().length).mapToObj(i -> ModRegistry.key(ChestType.values()[i])).toList();
    }
}
