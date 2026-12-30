package com.pyding.trove.shim;

import com.pyding.trove.client.tooltip.ItemGridTooltip;
import com.pyding.trove.client.tooltip.LootTooltip;
import com.pyding.trove.client.tooltip.TooltipEvents;
import com.pyding.trove.mc.Either;
import com.pyding.trove.mc.Font;
import com.pyding.trove.mc.FormattedText;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.mc.Minecraft;
import com.pyding.trove.mc.PoseStack;

import java.util.ArrayList;
import java.util.List;

public final class TooltipPainter {
    private static final int BACK = 0xF0100010, EDGE_TOP = 0x505000FF, EDGE_BOTTOM = 0x5028007F, DEPTH = 400;

    public static List<Object> lines(ItemStack stack, List<FormattedText> text) {
        List<Either<FormattedText, TooltipComponent>> parts = new ArrayList<>();
        text.forEach(line -> parts.add(Either.left(line)));
        TooltipEvents.gather(new RenderTooltipEvent.GatherComponents(stack, parts));
        List<Object> lines = new ArrayList<>();
        for (Either<FormattedText, TooltipComponent> part : parts) lines.add(part.<Object>map(l -> l, TooltipPainter::image));
        return lines;
    }

    public static boolean draw(ItemStack stack, List<FormattedText> text, int mouseX, int mouseY, int width, int height) {
        List<Object> lines = lines(stack, text);
        if (lines.size() == text.size()) return false;
        show(lines, mouseX, mouseY, width, height);
        return true;
    }

    public static void show(ItemStack stack, List<FormattedText> text, int mouseX, int mouseY, int width, int height) {
        show(lines(stack, text), mouseX, mouseY, width, height);
    }

    private static void show(List<Object> lines, int mouseX, int mouseY, int width, int height) {
        Font font = Minecraft.getInstance().font;
        int w = 0, h = lines.size() == 1 ? -2 : 0;
        for (Object line : lines) {
            w = Math.max(w, line instanceof ClientTooltipComponent image ? image.getWidth(font) : font.width((FormattedText) line));
            h += line instanceof ClientTooltipComponent image ? image.getHeight() : 10;
        }
        int x = mouseX + 12, y = mouseY - 12;
        if (x + w > width) x -= 28 + w;
        if (y + h + 6 > height) y = height - h - 6;
        x = Math.max(4, x);
        PoseStack pose = new PoseStack();
        pose.translate(0, 0, DEPTH);
        RenderSystem.beginScreen();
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
                image.renderImage(font, x, top, pose, null, 0);
                top += image.getHeight();
            } else {
                g.drawString(font, (FormattedText) lines.get(i), x, top, -1);
                top += i == 0 ? 12 : 10;
            }
        }
        RenderSystem.endScreen();
    }

    private static Object image(TooltipComponent data) {
        return data instanceof LootTooltip.Data loot ? new LootTooltip(loot) : new ItemGridTooltip((ItemGridTooltip.Data) data);
    }

    private TooltipPainter() {}
}
