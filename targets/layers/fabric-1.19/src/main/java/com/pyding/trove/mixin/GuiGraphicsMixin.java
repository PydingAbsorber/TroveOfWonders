package com.pyding.trove.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Either;
import com.pyding.trove.client.tooltip.TooltipEvents;
import com.pyding.trove.shim.RenderTooltipEvent;
import com.pyding.trove.shim.TooltipStack;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Mixin(Screen.class)
public abstract class GuiGraphicsMixin {
    @Shadow
    private void renderTooltipInternal(PoseStack pose, List<ClientTooltipComponent> lines, int x, int y) {}

    @Inject(method = "renderTooltip(Lcom/mojang/blaze3d/vertex/PoseStack;Ljava/util/List;Ljava/util/Optional;II)V", at = @At("HEAD"), cancellable = true)
    private void trove$itemTooltip(PoseStack pose, List<Component> text, Optional<TooltipComponent> image, int x, int y, CallbackInfo info) {
        ItemStack stack = TooltipStack.find(text);
        if (stack.isEmpty()) return;
        List<Either<FormattedText, TooltipComponent>> parts = new ArrayList<>();
        text.forEach(line -> parts.add(Either.left(line)));
        TooltipEvents.gather(new RenderTooltipEvent.GatherComponents(stack, parts));
        List<ClientTooltipComponent> lines = new ArrayList<>();
        for (Either<FormattedText, TooltipComponent> part : parts) {
            lines.add(part.map(line -> ClientTooltipComponent.create(line instanceof Component c ? c.getVisualOrderText() : Language.getInstance().getVisualOrder(line)), ClientTooltipComponent::create));
        }
        renderTooltipInternal(pose, lines, x, y);
        info.cancel();
    }
}
