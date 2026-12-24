package com.pyding.trove.client.screen;

import com.pyding.trove.client.Draw;
import com.pyding.trove.menu.TroveChestMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class TroveChestScreen extends AbstractContainerScreen<TroveChestMenu> {
    private final ResourceLocation background;
    private final int titleColor;

    public TroveChestScreen(TroveChestMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.background = Draw.gui("storage_" + menu.type.getSerializedName());
        this.titleColor = switch (menu.type) {
            case DESERT, TYCOON -> 0x2A2014;
            default -> 0xFFF4E0;
        };
        imageHeight = 222;
        inventoryLabelY = imageHeight - 92;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        g.blit(background, leftPos, topPos, 0, 0, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        g.drawString(font, title, titleLabelX, titleLabelY, titleColor, false);
        g.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, titleColor, false);
    }

    @Override
    protected void renderSlotContents(GuiGraphics g, ItemStack stack, Slot slot, @Nullable String count) {
        if (count != null || stack.getCount() < 100) {
            super.renderSlotContents(g, stack, slot, count);
            return;
        }
        super.renderSlotContents(g, stack, slot, "");
        String text = String.valueOf(stack.getCount());
        g.pose().pushPose();
        g.pose().translate(slot.x + 17 - font.width(text) * 0.75F, slot.y + 11, 200);
        g.pose().scale(0.75F, 0.75F, 1);
        g.drawString(font, text, 0, 0, 0xFFFFFF, true);
        g.pose().popPose();
    }
}
