package com.pyding.trove.old;

import com.pyding.trove.mc.BlockPos;
import com.pyding.trove.mc.ItemStack;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public final class ChestFiller {
    private record Entry(String item, int weight, int min, int max) {}

    private static final Map<String, List<Entry>> TABLES = new HashMap<>();
    private static final int ROLLS = 5, EXTRA = 4;

    static {
        Flat.read("chests").forEach((name, text) -> {
            List<Entry> entries = new ArrayList<>();
            for (String part : text.split(",")) {
                String[] words = part.trim().split(" ");
                entries.add(new Entry(words[0], Integer.parseInt(words[1]), Integer.parseInt(words[2]), Integer.parseInt(words[3])));
            }
            TABLES.put(name, entries);
        });
    }

    public static void fill(World world, BlockPos pos, ResourceLocation table, List<ItemStack> keys, Random random) {
        if (!(V.tile(world, pos) instanceof IInventory chest)) return;
        for (ItemStack key : keys) put(chest, key, random);
        String path = table.toString(), name = path.substring(path.lastIndexOf('/') + 1);
        List<Entry> entries = TABLES.get(name);
        if (entries == null) {
            V.fillVanilla(chest, name, random);
            return;
        }
        int total = entries.stream().mapToInt(Entry::weight).sum();
        for (int i = ROLLS + random.nextInt(EXTRA); i > 0; i--) {
            int pick = random.nextInt(total);
            for (Entry entry : entries) {
                pick -= entry.weight;
                if (pick >= 0) continue;
                ItemStack stack = Flat.stack(entry.item);
                if (stack.isEmpty()) break;
                stack.setCount(entry.min + random.nextInt(entry.max - entry.min + 1));
                if (entry.item.equals("enchanted_book")) stack = V.enchantRandomly(random, new ItemStack(Flat.item("book")), 20 + random.nextInt(11));
                put(chest, stack, random);
                break;
            }
        }
    }

    private static void put(IInventory chest, ItemStack stack, Random random) {
        for (int attempt = 0; attempt < 40; attempt++) {
            int slot = random.nextInt(chest.getSizeInventory());
            if (!V.isEmpty(chest.getStackInSlot(slot))) continue;
            chest.setInventorySlotContents(slot, stack.raw());
            return;
        }
    }

    private ChestFiller() {}
}
