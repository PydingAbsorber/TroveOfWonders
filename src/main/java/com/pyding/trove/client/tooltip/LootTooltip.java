package com.pyding.trove.client.tooltip;

import com.pyding.trove.client.Draw;
import com.pyding.trove.loot.ChestLoot;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.tooltip.TooltipComponent;

import java.util.List;
import java.util.Locale;

public class LootTooltip implements ClientTooltipComponent {
    public static final int COLUMNS = 2;
    public static final int ROWS = 9;
    private static final int ROW = 18;
    private static final int NAME = 104;
    private static final int COLUMN = 22 + NAME + 36;

    public record Data(List<ChestLoot.Entry> entries) implements TooltipComponent {}

    private final List<ChestLoot.Entry> entries;

    public LootTooltip(Data data) {
        this.entries = data.entries;
    }

    @Override
    public int getHeight() {
        return Math.min(ROWS, Mth.positiveCeilDiv(entries.size(), COLUMNS)) * ROW + 4;
    }

    @Override
    public int getWidth(Font font) {
        return entries.size() > 1 ? COLUMN * COLUMNS : COLUMN;
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics g) {
        float time = Util.getMillis() / 1000F;
        for (int i = 0; i < entries.size(); i++) {
            ChestLoot.Entry entry = entries.get(i);
            int cx = x + i % COLUMNS * COLUMN + 9, cy = y + i / COLUMNS * ROW + 9;
            float pulse = 0.5F + 0.5F * Mth.sin(time * 3 + i * 0.7F);
            Draw.glow(g, cx, cy, 20 + 6 * pulse, entry.rarity().color, 0.55F + 0.35F * pulse);
        }
        for (int i = 0; i < entries.size(); i++) {
            ChestLoot.Entry entry = entries.get(i);
            int left = x + i % COLUMNS * COLUMN, top = y + i / COLUMNS * ROW + 1;
            g.renderItem(entry.stack(), left + 1, top);
            String name = Draw.itemName(entry.stack());
            String amount = entry.max() == 1 ? "" : entry.min() == entry.max() ? " x" + entry.max() : " x" + entry.min() + "-" + entry.max();
            int room = NAME - font.width(amount);
            if (font.width(name) > room) name = font.plainSubstrByWidth(name, room - font.width("...")) + "...";
            g.drawString(font, name, left + 21, top + 4, 0xFF000000 | entry.rarity().color);
            g.drawString(font, amount, left + 21 + font.width(name), top + 4, 0xFFAAAAAA);
            String chance = percent(entry.chance());
            g.drawString(font, chance, left + COLUMN - 6 - font.width(chance), top + 4, 0xFFE0E0E0);
        }
    }

    public static String percent(float chance) {
        float p = chance * 100;
        return String.format(Locale.ROOT, p >= 10 ? "%.0f%%" : p >= 1 ? "%.1f%%" : "%.2f%%", p);
    }
}
