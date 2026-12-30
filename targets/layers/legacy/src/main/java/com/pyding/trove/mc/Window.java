package com.pyding.trove.mc;

import com.pyding.trove.old.VC;

public final class Window {
    public int getWidth() {
        return VC.mc().displayWidth;
    }

    public int getHeight() {
        return VC.mc().displayHeight;
    }

    public double getGuiScale() {
        return VC.guiScale();
    }
}
