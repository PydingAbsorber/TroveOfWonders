package com.pyding.trove.mc;

import com.pyding.trove.shim.RenderSystem;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;

public abstract class Screen extends GuiScreen {
    protected final Component title;
    protected final Minecraft minecraft = Minecraft.getInstance();
    protected final Font font = minecraft.font;
    private int lastX = -1, lastY = -1;

    protected Screen(Component title) {
        this.title = title;
    }

    public static boolean hasShiftDown() {
        return Keyboard.isKeyDown(Keyboard.KEY_LSHIFT) || Keyboard.isKeyDown(Keyboard.KEY_RSHIFT);
    }

    public static boolean hasAltDown() {
        return Keyboard.isKeyDown(Keyboard.KEY_LMENU) || Keyboard.isKeyDown(Keyboard.KEY_RMENU);
    }

    protected void init() {}

    public void tick() {}

    public void removed() {}

    public void render(PoseStack stack, int mouseX, int mouseY, float partialTick) {}

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return false;
    }

    public void mouseMoved(double mouseX, double mouseY) {}

    public boolean keyPressed(int key, int scanCode, int modifiers) {
        return false;
    }

    public boolean shouldCloseOnEsc() {
        return true;
    }

    public boolean isPauseScreen() {
        return true;
    }

    @Override
    public void initGui() {
        init();
    }

    @Override
    public void updateScreen() {
        tick();
    }

    @Override
    public void onGuiClosed() {
        removed();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTick) {
        if (lastX >= 0 && (lastX != mouseX || lastY != mouseY)) mouseMoved(mouseX, mouseY);
        lastX = mouseX;
        lastY = mouseY;
        RenderSystem.beginScreen();
        render(new PoseStack(), mouseX, mouseY, partialTick);
        RenderSystem.endScreen();
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) {
        mouseClicked((double) mouseX, (double) mouseY, button);
    }

    @Override
    protected void keyTyped(char symbol, int key) {
        keyPressed(key, 0, 0);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return isPauseScreen();
    }
}
