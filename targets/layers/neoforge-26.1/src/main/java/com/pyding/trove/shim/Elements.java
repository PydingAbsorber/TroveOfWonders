package com.pyding.trove.shim;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;

final class Elements {
    static void submit(GuiGraphicsExtractor target, GuiElementRenderState state) {
        target.submitGuiElementRenderState(state);
    }

    private Elements() {}
}
