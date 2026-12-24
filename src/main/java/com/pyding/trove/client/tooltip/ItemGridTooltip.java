package com.pyding.trove.client.tooltip;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class ItemGridTooltip implements ClientTooltipComponent {
    public static final int COLUMNS = 14;
    public static final int ROWS = 5;

    public record Data(List<ItemStack> items) implements TooltipComponent {}

    private final List<ItemStack> items;

    public ItemGridTooltip(Data data) {
        this.items = data.items;
    }

    @Override
    public int getHeight() {
        return Mth.positiveCeilDiv(items.size(), COLUMNS) * 17 + 3;
    }

    @Override
    public int getWidth(Font font) {
        return Math.min(COLUMNS, items.size()) * 17;
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics g) {
        for (int i = 0; i < items.size(); i++) g.renderItem(items.get(i), x + i % COLUMNS * 17, y + i / COLUMNS * 17);
    }
}
