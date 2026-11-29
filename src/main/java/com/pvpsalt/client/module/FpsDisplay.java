package com.pvpsalt.client.module;

import net.minecraft.client.gui.GuiGraphics;

public class FpsDisplay extends HudModule {
    public FpsDisplay() { super("FPS", "Current frame rate.", Category.HUD, 6, 6); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) { line(g, "FPS: " + mc.getFps(), x, y); }
}
