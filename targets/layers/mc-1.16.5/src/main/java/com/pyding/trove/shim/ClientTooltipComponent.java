package com.pyding.trove.shim;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.entity.ItemRenderer;

public interface ClientTooltipComponent {
    int getHeight();

    int getWidth(Font font);

    void renderImage(Font font, int x, int y, PoseStack pose, ItemRenderer items, int depth);
}
