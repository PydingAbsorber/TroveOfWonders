package com.pyding.trove.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.pyding.trove.ChestType;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.item.TroveChestItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public final class TroveItemRenderer {
    static ResourceLocation icon(ChestType type) {
        return TroveOfWonders.id("item/" + type.getSerializedName() + "_chest_icon");
    }

    static void render(ItemStack stack, ItemDisplayContext context, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        if (!(stack.getItem() instanceof TroveChestItem item)) return;
        if (context != ItemDisplayContext.GUI) {
            ChestModels.render(item.type, "idle_closed", 0, Direction.SOUTH, pose, buffers, light, overlay);
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        pose.pushPose();
        pose.translate(0.5F, 0.5F, 0.5F);
        minecraft.getItemRenderer().render(stack, context, false, pose, buffers, light, overlay, minecraft.getModelManager().getModel(icon(item.type)));
        pose.popPose();
    }

    private TroveItemRenderer() {}
}
