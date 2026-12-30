package com.pyding.trove.client.screen;

import com.pyding.trove.client.Draw;
import com.pyding.trove.menu.TroveChestMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class TroveChestScreen extends AbstractContainerScreen<TroveChestMenu> {
    private final Identifier background;
    private final int titleColor;

    public TroveChestScreen(TroveChestMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 176, 222);
        this.background = Draw.gui("storage_" + menu.type.getSerializedName());
        this.titleColor = switch (menu.type) {
            case DESERT, TYCOON -> 0xFF2A2014;
            default -> 0xFFFFF4E0;
        };
        inventoryLabelY = imageHeight - 92;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        g.blit(RenderPipelines.GUI_TEXTURED, background, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        g.text(font, title, titleLabelX, titleLabelY, titleColor, false);
        g.text(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, titleColor, false);
    }

    @Override
    protected void renderSlotContents(GuiGraphicsExtractor g, ItemStack stack, Slot slot, @Nullable String count) {
        if (count != null || stack.getCount() < 100) {
            super.renderSlotContents(g, stack, slot, count);
            return;
        }
        super.renderSlotContents(g, stack, slot, "");
        String text = String.valueOf(stack.getCount());
        g.pose().pushMatrix();
        g.pose().translate(slot.x + 17 - font.width(text) * 0.75F, slot.y + 11);
        g.pose().scale(0.75F, 0.75F);
        g.text(font, text, 0, 0, 0xFFFFFFFF, true);
        g.pose().popMatrix();
    }
}
