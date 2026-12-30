package com.pyding.trove.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pyding.trove.client.screen.TroveChestScreen;
import com.pyding.trove.shim.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(AbstractContainerScreen.class)
public class ContainerScreenMixin {
    @Redirect(method = "renderSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderGuiItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"))
    private void trove$smallCount(ItemRenderer renderer, Font font, ItemStack stack, int x, int y, String text) {
        if (!((Object) this instanceof TroveChestScreen) || text != null || stack.getCount() < 100) {
            renderer.renderGuiItemDecorations(font, stack, x, y, text);
            return;
        }
        PoseStack pose = new PoseStack();
        pose.translate(0, 0, renderer.blitOffset);
        TroveChestScreen.bigCount(new GuiGraphics(pose), font, stack, x, y);
    }
}
