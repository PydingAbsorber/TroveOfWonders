package com.pyding.trove.shim;

import com.pyding.trove.mixin.GuiGraphicsAccess;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;

final class Elements {
    static void submit(GuiGraphicsExtractor target, GuiElementRenderState state) {
        ((GuiGraphicsAccess) target).trove$state().addGuiElement(state);
    }

    private Elements() {}
}
