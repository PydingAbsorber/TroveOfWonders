package com.pyding.trove.shim;

import com.mojang.datafixers.util.Either;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class RenderTooltipEvent {
    public record GatherComponents(ItemStack getItemStack, List<Either<FormattedText, TooltipComponent>> getTooltipElements) {}
}
