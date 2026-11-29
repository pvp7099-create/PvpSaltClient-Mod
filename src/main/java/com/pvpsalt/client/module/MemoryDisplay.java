package com.pvpsalt.client.module;

import net.minecraft.client.gui.GuiGraphics;

public class MemoryDisplay extends HudModule {
    public MemoryDisplay() { super("Memory", "Used / max RAM.", Category.HUD, 6, 62); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        Runtime rt = Runtime.getRuntime();
        long used = (rt.totalMemory() - rt.freeMemory()) / 1048576L;
        long max = rt.maxMemory() / 1048576L;
        line(g, "RAM: " + used + " / " + max + " MB", x, y);
    }
}
