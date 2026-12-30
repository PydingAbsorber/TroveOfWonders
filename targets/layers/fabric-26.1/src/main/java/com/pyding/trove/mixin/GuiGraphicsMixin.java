package com.pyding.trove.mixin;

import com.mojang.datafixers.util.Either;
import com.pyding.trove.client.tooltip.TooltipEvents;
import com.pyding.trove.shim.RenderTooltipEvent;
import com.pyding.trove.shim.TooltipStack;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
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

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsMixin {
    @Shadow
    private void setTooltipForNextFrameInternal(Font font, List<ClientTooltipComponent> lines, int x, int y, ClientTooltipPositioner positioner, Identifier style, boolean replace) {}

    @Inject(method = "setTooltipForNextFrame(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;IILnet/minecraft/resources/Identifier;)V", at = @At("HEAD"), cancellable = true)
    private void trove$itemTooltip(Font font, List<Component> text, Optional<TooltipComponent> image, int x, int y, Identifier style, CallbackInfo info) {
        ItemStack stack = TooltipStack.find(text);
        if (stack.isEmpty()) return;
        List<Either<FormattedText, TooltipComponent>> parts = new ArrayList<>();
        text.forEach(line -> parts.add(Either.left(line)));
        TooltipEvents.gather(new RenderTooltipEvent.GatherComponents(stack, parts));
        List<ClientTooltipComponent> lines = new ArrayList<>();
        for (Either<FormattedText, TooltipComponent> part : parts) {
            lines.add(part.map(line -> ClientTooltipComponent.create(line instanceof Component c ? c.getVisualOrderText() : Language.getInstance().getVisualOrder(line)), ClientTooltipComponent::create));
        }
        setTooltipForNextFrameInternal(font, lines, x, y, DefaultTooltipPositioner.INSTANCE, style, false);
        info.cancel();
    }
}
