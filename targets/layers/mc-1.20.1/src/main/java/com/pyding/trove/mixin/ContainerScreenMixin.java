package com.pyding.trove.mixin;

import com.pyding.trove.client.screen.TroveChestScreen;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractContainerScreen.class)
public class ContainerScreenMixin {
    @Redirect(method = "renderSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"))
    private void trove$smallCount(GuiGraphics g, Font font, ItemStack stack, int x, int y, String text) {
        if ((Object) this instanceof TroveChestScreen && text == null && stack.getCount() >= 100) TroveChestScreen.bigCount(g, font, stack, x, y);
        else g.renderItemDecorations(font, stack, x, y, text);
    }
}
