package com.pyding.trove.dev;

import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.item.TroveChestItem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

final class SmokeTooltips extends Screen {
    SmokeTooltips() {
        super(Component.literal(""));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        int i = 0;
        for (ChestType type : ChestType.values()) {
            ItemStack sealed = Smoke.sealed(type);
            g.renderItem(new ItemStack(ModRegistry.CHEST_ITEMS.get(type).get()), 10 + i * 20, 4);
            g.renderItem(ModRegistry.key(type), 140 + i * 20, 4);
            if (i++ > 0) continue;
            g.renderTooltip(font, ModRegistry.key(type), 0, 50);
            ItemStack plain = new ItemStack(ModRegistry.CHEST_ITEMS.get(type).get());
            g.renderTooltip(font, plain, 0, 120);
            g.renderTooltip(font, sealed, 0, 200);
        }
    }
}
