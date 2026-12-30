package com.pyding.trove.client.render;

import com.pyding.trove.mc.ChatFormatting;
import com.pyding.trove.mc.FormattedText;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.mc.Minecraft;
import com.pyding.trove.mc.PoseStack;
import com.pyding.trove.mc.TextComponent;
import com.pyding.trove.old.Gl;
import com.pyding.trove.old.VC;
import com.pyding.trove.shim.ClientTooltipComponent;
import com.pyding.trove.shim.RenderSystem;
import com.pyding.trove.shim.TooltipPainter;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public final class TooltipFont extends FontRenderer {
    private static final String MARK = "\u00a7r\u00a70\u00a7", DIGITS = "0123456789abcdef";
    private static final int LINE = 10, DEPTH = 320;
    private static final List<ClientTooltipComponent> IMAGES = new ArrayList<>();
    private static TooltipFont instance;
    private static long drawn;

    private TooltipFont() {
        super(VC.mc().gameSettings, new ResourceLocation("textures/font/ascii.png"), VC.mc().getTextureManager(), false);
    }

    static TooltipFont get() {
        if (instance == null) instance = new TooltipFont();
        return instance;
    }

    static boolean visible() {
        return System.currentTimeMillis() - drawn < 200;
    }

    static void fill(List<String> lines, net.minecraft.item.ItemStack stack) {
        List<FormattedText> text = new ArrayList<>();
        for (String line : lines) text.add(new TextComponent(line));
        List<Object> all = TooltipPainter.lines(ItemStack.of(stack), text);
        if (all.size() == text.size()) return;
        IMAGES.clear();
        lines.clear();
        for (Object line : all) {
            if (!(line instanceof ClientTooltipComponent image)) {
                lines.add(old((FormattedText) line));
                continue;
            }
            lines.add(MARK + DIGITS.charAt(IMAGES.size()));
            IMAGES.add(image);
            for (int used = LINE; used < image.getHeight(); used += LINE) lines.add("");
        }
    }

    private static String old(FormattedText text) {
        StringBuilder out = new StringBuilder();
        for (FormattedText.Part part : text.parts()) {
            if (part.style().color() != null) out.append(nearest(part.style().color().rgb()));
            out.append(part.text());
        }
        return out.toString();
    }

    private static String nearest(int rgb) {
        ChatFormatting best = ChatFormatting.WHITE;
        int distance = Integer.MAX_VALUE;
        for (ChatFormatting format : ChatFormatting.values()) {
            int dr = (format.rgb >> 16 & 255) - (rgb >> 16 & 255), dg = (format.rgb >> 8 & 255) - (rgb >> 8 & 255), db = (format.rgb & 255) - (rgb & 255);
            int d = dr * dr + dg * dg + db * db;
            if (d >= distance) continue;
            distance = d;
            best = format;
        }
        return net.minecraft.util.EnumChatFormatting.valueOf(best.name()).toString();
    }

    private static ClientTooltipComponent image(String text) {
        int at = text == null ? -1 : text.indexOf(MARK);
        if (at < 0 || text.length() <= at + MARK.length()) return null;
        int index = DIGITS.indexOf(text.charAt(at + MARK.length()));
        return index >= 0 && index < IMAGES.size() ? IMAGES.get(index) : null;
    }

    @Override
    public int getStringWidth(String text) {
        ClientTooltipComponent image = image(text);
        return image == null ? VC.font().getStringWidth(text) : image.getWidth(Minecraft.getInstance().font);
    }

    @Override
    public int drawStringWithShadow(String text, int x, int y, int argb) {
        drawn = System.currentTimeMillis();
        ClientTooltipComponent image = image(text);
        if (image == null) return VC.font().drawStringWithShadow(text, x, y, argb);
        PoseStack pose = new PoseStack();
        pose.translate(0, 0, DEPTH);
        RenderSystem.beginScreen();
        image.renderImage(Minecraft.getInstance().font, x, y, pose, null, 0);
        RenderSystem.endScreen();
        Gl.depth(false);
        Gl.lighting(false);
        return x + getStringWidth(text);
    }

    @Override
    public int drawString(String text, int x, int y, int argb) {
        return VC.font().drawString(text, x, y, argb);
    }

    @Override
    public int drawString(String text, int x, int y, int argb, boolean shadow) {
        return VC.font().drawString(text, x, y, argb, shadow);
    }

    @Override
    public int getCharWidth(char symbol) {
        return VC.font().getCharWidth(symbol);
    }

    @Override
    public String trimStringToWidth(String text, int width) {
        return VC.font().trimStringToWidth(text, width);
    }

    @Override
    public String trimStringToWidth(String text, int width, boolean reverse) {
        return VC.font().trimStringToWidth(text, width, reverse);
    }

    @Override
    public void drawSplitString(String text, int x, int y, int width, int argb) {
        VC.font().drawSplitString(text, x, y, width, argb);
    }

    @Override
    public int splitStringWidth(String text, int width) {
        return VC.font().splitStringWidth(text, width);
    }

    @Override
    public List listFormattedStringToWidth(String text, int width) {
        return VC.font().listFormattedStringToWidth(text, width);
    }
}
