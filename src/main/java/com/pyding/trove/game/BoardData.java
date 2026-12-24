package com.pyding.trove.game;

import com.pyding.trove.loot.ChestLoot;
import com.pyding.trove.loot.LootRarity;
import com.pyding.trove.loot.Reward;
import net.minecraft.Util;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.INBTSerializable;

import java.util.ArrayList;
import java.util.List;

public class BoardData implements INBTSerializable<CompoundTag> {
    public static final int DIE = 6;
    public static final int RING = 48;
    public static final int BRANCH = 5;
    public static final int[] FORKS = {11, 23, 35};
    public static final int NODES = RING + BRANCH * FORKS.length;
    private static final int SKIPPED = 2;

    private static final LootRarity[] BRANCH_RARITIES = {LootRarity.EPIC, LootRarity.EPIC, LootRarity.LEGENDARY, LootRarity.EPIC, LootRarity.LEGENDARY};

    public static final StreamCodec<RegistryFriendlyByteBuf, BoardData> STREAM_CODEC = StreamCodec.composite(
            Reward.STREAM_CODEC.apply(ByteBufCodecs.<RegistryFriendlyByteBuf, Reward, List<Reward>>collection(ArrayList::new)), b -> b.cells,
            ByteBufCodecs.VAR_INT, b -> b.position, BoardData::new);

    private List<Reward> cells = new ArrayList<>();
    private int position;

    public BoardData() {}

    private BoardData(List<Reward> cells, int position) {
        this.cells = cells;
        this.position = Math.floorMod(position, NODES);
    }

    public static BoardData create(ChestLoot loot, RandomSource random) {
        List<LootRarity> pattern = new ArrayList<>(List.of(LootRarity.LEGENDARY, LootRarity.RARE, LootRarity.RARE, LootRarity.COMMON, LootRarity.COMMON));
        Util.shuffle(pattern, random);
        pattern.add(LootRarity.EPIC);
        List<Reward> cells = new ArrayList<>(NODES);
        for (int node = 0; node < NODES; node++) {
            cells.add(loot.rollItem(random, isBranch(node) ? BRANCH_RARITIES[(node - RING) % BRANCH] : pattern.get(node % DIE)));
        }
        return new BoardData(cells, 0);
    }

    public static boolean isBranch(int node) {
        return node >= RING;
    }

    public static int branchStart(int branch) {
        return RING + branch * BRANCH;
    }

    public static int exit(int branch) {
        return FORKS[branch] + SKIPPED;
    }

    public static int next(int node, boolean firstStep) {
        if (isBranch(node)) {
            int step = node - RING;
            return step % BRANCH == BRANCH - 1 ? exit(step / BRANCH) : node + 1;
        }
        if (firstStep) for (int i = 0; i < FORKS.length; i++) if (FORKS[i] == node) return branchStart(i);
        return (node + 1) % RING;
    }

    public boolean isReady() {
        return cells.size() == NODES;
    }

    public Reward cell(int node) {
        return cells.get(node);
    }

    public void setCell(int node, Reward reward) {
        cells.set(node, reward);
    }

    public int position() {
        return position;
    }

    public BoardData at(int newPosition) {
        return new BoardData(new ArrayList<>(cells), newPosition);
    }

    @Override
    public CompoundTag serializeNBT(HolderLookup.Provider provider) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("Position", position);
        ListTag list = new ListTag();
        for (Reward cell : cells) {
            CompoundTag c = new CompoundTag();
            c.put("Item", cell.stack().save(provider));
            c.putInt("Rarity", cell.rarity().ordinal());
            list.add(c);
        }
        tag.put("Cells", list);
        return tag;
    }

    @Override
    public void deserializeNBT(HolderLookup.Provider provider, CompoundTag tag) {
        position = Math.floorMod(tag.getInt("Position"), NODES);
        cells = new ArrayList<>();
        LootRarity[] rarities = LootRarity.values();
        for (Tag t : tag.getList("Cells", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) t;
            ItemStack.parse(provider, c.getCompound("Item")).ifPresent(stack ->
                    cells.add(new Reward(stack, rarities[Math.floorMod(c.getInt("Rarity"), rarities.length)])));
        }
    }
}
