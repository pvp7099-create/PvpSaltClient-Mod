package com.pvpsalt.client.module;

import com.pvpsalt.client.util.CpsTracker;
import net.minecraft.client.gui.GuiGraphics;

public class Cps extends HudModule {
    public Cps() { super("CPS", "Clicks per second (left | right).", Category.COMBAT, 110, 76); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        line(g, "CPS: " + CpsTracker.left() + " | " + CpsTracker.right(), x, y);
    }
}
