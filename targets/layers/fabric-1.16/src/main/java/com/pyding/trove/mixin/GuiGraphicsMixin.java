package com.pyding.trove.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pyding.trove.shim.TooltipPainter;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(Screen.class)
public abstract class GuiGraphicsMixin {
    @Shadow
    public int width;
    @Shadow
    public int height;

    @Shadow
    public abstract List<Component> getTooltipFromItem(ItemStack stack);

    @Inject(method = "renderTooltip(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/item/ItemStack;II)V", at = @At("HEAD"), cancellable = true)
    private void trove$itemTooltip(PoseStack pose, ItemStack stack, int x, int y, CallbackInfo info) {
        if (TooltipPainter.draw(pose, stack, getTooltipFromItem(stack), x, y, width, height)) info.cancel();
    }
}
