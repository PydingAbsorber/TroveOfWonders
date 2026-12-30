package com.pyding.trove.shim;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.datafixers.util.Either;
import com.pyding.trove.client.tooltip.ItemGridTooltip;
import com.pyding.trove.client.tooltip.LootTooltip;
import com.pyding.trove.client.tooltip.TooltipEvents;
import com.pyding.trove.item.TroveChestItem;
import com.pyding.trove.item.TroveKeyItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class TooltipPainter {
    private static final int BACK = 0xF0100010, EDGE_TOP = 0x505000FF, EDGE_BOTTOM = 0x5028007F, DEPTH = 400;

    public static boolean draw(PoseStack pose, ItemStack stack, List<? extends FormattedText> text, int mouseX, int mouseY, int width, int height) {
        if (!(stack.getItem() instanceof TroveChestItem) && !(stack.getItem() instanceof TroveKeyItem)) return false;
        List<Either<FormattedText, TooltipComponent>> parts = new ArrayList<>();
        text.forEach(line -> parts.add(Either.left(line)));
        TooltipEvents.gather(new RenderTooltipEvent.GatherComponents(stack, parts));
        Font font = Minecraft.getInstance().font;
        List<Object> lines = new ArrayList<>();
        int w = 0, h = parts.size() == 1 ? -2 : 0;
        for (Either<FormattedText, TooltipComponent> part : parts) {
            Object line = part.<Object>map(l -> l, TooltipPainter::image);
            lines.add(line);
            w = Math.max(w, line instanceof ClientTooltipComponent image ? image.getWidth(font) : font.width((FormattedText) line));
            h += line instanceof ClientTooltipComponent image ? image.getHeight() : 10;
        }
        int x = mouseX + 12, y = mouseY - 12;
        if (x + w > width) x -= 28 + w;
        if (y + h + 6 > height) y = height - h - 6;
        x = Math.max(4, x);
        pose.pushPose();
        pose.translate(0, 0, DEPTH);
        GuiGraphics g = new GuiGraphics(pose);
        g.fill(x - 3, y - 4, x + w + 3, y - 3, BACK);
        g.fill(x - 3, y + h + 3, x + w + 3, y + h + 4, BACK);
        g.fill(x - 4, y - 3, x + w + 4, y + h + 3, BACK);
        g.fillGradient(x - 3, y - 2, x - 2, y + h + 2, EDGE_TOP, EDGE_BOTTOM);
        g.fillGradient(x + w + 2, y - 2, x + w + 3, y + h + 2, EDGE_TOP, EDGE_BOTTOM);
        g.fill(x - 3, y - 3, x + w + 3, y - 2, EDGE_TOP);
        g.fill(x - 3, y + h + 2, x + w + 3, y + h + 3, EDGE_BOTTOM);
        int top = y;
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i) instanceof ClientTooltipComponent image) {
                image.renderImage(font, x, top, pose, Minecraft.getInstance().getItemRenderer(), 0);
                top += image.getHeight();
            } else {
                FormattedText line = (FormattedText) lines.get(i);
                g.drawString(font, line instanceof Component c ? c.getVisualOrderText() : Language.getInstance().getVisualOrder(line), x, top, -1);
                top += i == 0 ? 12 : 10;
            }
        }
        pose.popPose();
        return true;
    }

    private static Object image(TooltipComponent data) {
        return data instanceof LootTooltip.Data loot ? new LootTooltip(loot) : new ItemGridTooltip((ItemGridTooltip.Data) data);
    }

    private TooltipPainter() {}
}
