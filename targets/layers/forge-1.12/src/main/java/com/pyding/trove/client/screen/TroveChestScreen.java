package com.pyding.trove.client.screen;

import com.pyding.trove.block.BulkItemHandler;
import com.pyding.trove.client.Draw;
import com.pyding.trove.mc.Font;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.mc.Minecraft;
import com.pyding.trove.mc.PoseStack;
import com.pyding.trove.menu.TroveChestMenu;
import com.pyding.trove.old.V;
import com.pyding.trove.shim.GuiGraphics;
import com.pyding.trove.shim.RenderSystem;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.util.ResourceLocation;

public class TroveChestScreen extends GuiContainer {
    private final TroveChestMenu menu;
    private final ResourceLocation background;
    private final int titleColor;

    public TroveChestScreen(TroveChestMenu menu) {
        super(menu);
        this.menu = menu;
        this.background = Draw.gui("storage_" + menu.type.getSerializedName());
        this.titleColor = switch (menu.type) {
            case DESERT, TYCOON -> 0x2A2014;
            default -> 0xFFF4E0;
        };
        ySize = 222;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        drawDefaultBackground();
        menu.shrunk = true;
        super.drawScreen(mouseX, mouseY, partialTick);
        menu.shrunk = false;
        renderHoveredToolTip(mouseX, mouseY);
    }

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTick, int mouseX, int mouseY) {
        RenderSystem.beginScreen();
        new GuiGraphics(new PoseStack()).blit(background, guiLeft, guiTop, 0, 0, xSize, ySize);
        RenderSystem.endScreen();
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
        menu.shrunk = false;
        GuiGraphics g = new GuiGraphics(new PoseStack());
        Font font = Minecraft.getInstance().font;
        g.drawString(font, V.translate("tile.trove_of_wonders." + menu.type.getSerializedName() + "_chest.name"), 8, 6, titleColor, false);
        g.drawString(font, V.translate("container.inventory"), 8, ySize - 92, titleColor, false);
        for (int i = 0; i < BulkItemHandler.SIZE; i++) {
            ItemStack stack = menu.handler.getStackInSlot(i);
            if (stack.getCount() < 100) continue;
            String text = String.valueOf(stack.getCount());
            g.pose().pushPose();
            g.pose().translate(menu.inventorySlots.get(i).xPos + 17 - font.width(text) * 0.75F, menu.inventorySlots.get(i).yPos + 11, 300);
            g.pose().scale(0.75F, 0.75F, 1);
            g.drawString(font, text, 0, 0, 0xFFFFFF, true);
            g.pose().popPose();
        }
        RenderSystem.endScreen();
    }
}
