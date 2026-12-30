package com.pyding.trove.dev;

import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

final class SmokeTooltips extends Screen {
    SmokeTooltips() {
        super(Component.literal(""));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        int i = 0;
        for (ChestType type : ChestType.values()) {
            g.item(new ItemStack(ModRegistry.CHEST_ITEMS.get(type).get()), 10 + i++ * 20, 4);
            g.item(ModRegistry.key(type), 140 + (i - 1) * 20, 4);
        }
        int n = (int) (System.currentTimeMillis() / 700 % 3);
        g.setTooltipForNextFrame(font, n == 0 ? ModRegistry.key(ChestType.WATER) : n == 1 ? new ItemStack(ModRegistry.CHEST_ITEMS.get(ChestType.WATER).get()) : Smoke.sealed(ChestType.WATER), 0, 60);
    }
}
