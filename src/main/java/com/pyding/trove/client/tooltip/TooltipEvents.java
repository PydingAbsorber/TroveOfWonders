package com.pyding.trove.client.tooltip;

import com.mojang.datafixers.util.Either;
import com.pyding.trove.ChestType;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.block.BulkItemHandler;
import com.pyding.trove.item.TroveChestItem;
import com.pyding.trove.item.TroveKeyItem;
import com.pyding.trove.loot.ChestLoot;
import com.pyding.trove.loot.LootManager;
import com.pyding.trove.loot.LootRarity;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

import java.util.List;

@EventBusSubscriber(modid = TroveOfWonders.MODID, value = Dist.CLIENT)
public final class TooltipEvents {
    private static final String PREFIX = "tooltip.trove_of_wonders.";
    private static final int WIDTH = 240;
    private static final long PAGE_TIME = 4000;

    private static int page;
    private static long pageSince;
    private static long lastShown;
    private static ChestType lastType;

    @SubscribeEvent
    static void gather(RenderTooltipEvent.GatherComponents event) {
        ItemStack stack = event.getItemStack();
        List<Either<FormattedText, TooltipComponent>> out = event.getTooltipElements();
        if (stack.getItem() instanceof TroveKeyItem key) {
            if (Screen.hasShiftDown()) {
                loot(out, key.type);
                return;
            }
            text(out, Component.translatable(PREFIX + "key.opens", key.type.displayName()).withStyle(ChatFormatting.GRAY));
            text(out, Component.translatable(PREFIX + "key.home").withStyle(ChatFormatting.GRAY));
            text(out, Component.translatable(PREFIX + "key.source." + key.type.getSerializedName()).withStyle(ChatFormatting.DARK_AQUA));
            text(out, Component.translatable(PREFIX + "hold_shift", key("Shift")).withStyle(ChatFormatting.DARK_GRAY));
        } else if (stack.getItem() instanceof TroveChestItem item) {
            int multiplier = BulkItemHandler.currentMultiplier();
            if (TroveChestItem.isSealed(stack)) {
                text(out, Component.translatable(PREFIX + "sealed").withStyle(ChatFormatting.GRAY));
            } else if (Screen.hasAltDown()) {
                where(out, item.type, multiplier);
            } else {
                text(out, Component.translatable(PREFIX + "storage", multiplier).withStyle(ChatFormatting.GRAY));
                text(out, Component.translatable(PREFIX + "key_use").withStyle(ChatFormatting.GOLD));
                text(out, Component.translatable(PREFIX + "keep_open", key("Shift")).withStyle(ChatFormatting.GRAY));
                text(out, Component.translatable(PREFIX + "hold_alt", key("Alt"), multiplier).withStyle(ChatFormatting.DARK_GRAY));
            }
        }
    }

    private static Component key(String name) {
        return Component.literal(name).withStyle(ChatFormatting.YELLOW);
    }

    private static void loot(List<Either<FormattedText, TooltipComponent>> out, ChestType type) {
        List<ChestLoot.Entry> all = LootManager.getClient(type).entries();
        if (all.isEmpty()) {
            text(out, Component.translatable(PREFIX + "empty").withStyle(ChatFormatting.GRAY));
            return;
        }
        MutableComponent header = Component.empty();
        for (LootRarity rarity : LootRarity.values()) {
            header.append(rarity.displayName()).append(Component.literal(" " + LootTooltip.percent(LootManager.getClient(type).chanceOf(rarity)) + "  ").withStyle(ChatFormatting.GRAY));
        }
        out.add(Either.left(header));
        int size = LootTooltip.COLUMNS * LootTooltip.ROWS;
        int pages = Mth.positiveCeilDiv(all.size(), size);
        turnPage(type, pages);
        out.add(Either.right(new LootTooltip.Data(all.subList(page * size, Math.min(all.size(), (page + 1) * size)))));
        if (pages > 1) text(out, Component.translatable(PREFIX + "page", page + 1, pages).withStyle(ChatFormatting.DARK_GRAY));
    }

    private static void where(List<Either<FormattedText, TooltipComponent>> out, ChestType type, int multiplier) {
        String name = type.getSerializedName();
        text(out, Component.translatable(PREFIX + "where").withStyle(ChatFormatting.GOLD));
        text(out, Component.translatable(PREFIX + "where." + name).withStyle(ChatFormatting.GRAY));
        text(out, Component.translatable(PREFIX + "bulk", multiplier).withStyle(ChatFormatting.GOLD));
        text(out, Component.translatable(PREFIX + "bulk." + name).withStyle(ChatFormatting.GRAY));
        HolderSet<Item> items = BuiltInRegistries.ITEM.getTag(type.bulkTag).orElse(null);
        if (items == null || items.size() == 0) return;
        int size = ItemGridTooltip.COLUMNS * ItemGridTooltip.ROWS;
        int pages = Mth.positiveCeilDiv(items.size(), size);
        turnPage(type, pages);
        out.add(Either.right(new ItemGridTooltip.Data(items.stream().skip((long) page * size).limit(size).map(ItemStack::new).toList())));
        if (pages > 1) text(out, Component.translatable(PREFIX + "page", page + 1, pages).withStyle(ChatFormatting.DARK_GRAY));
    }

    private static void turnPage(ChestType type, int pages) {
        long now = Util.getMillis();
        if (type != lastType || now - lastShown > 300) {
            page = 0;
            pageSince = now;
        } else if (now - pageSince > PAGE_TIME) {
            page++;
            pageSince = now;
        }
        lastType = type;
        lastShown = now;
        page = Math.floorMod(page, pages);
    }

    @SubscribeEvent
    static void scroll(ScreenEvent.MouseScrolled.Pre event) {
        if (Util.getMillis() - lastShown > 100 || event.getScrollDeltaY() == 0) return;
        page += event.getScrollDeltaY() < 0 ? 1 : -1;
        pageSince = Util.getMillis() + PAGE_TIME;
        event.setCanceled(true);
    }

    private static void text(List<Either<FormattedText, TooltipComponent>> out, Component text) {
        for (FormattedText line : Minecraft.getInstance().font.getSplitter().splitLines(text, WIDTH, Style.EMPTY)) out.add(Either.left(line));
    }

    private TooltipEvents() {}
}
