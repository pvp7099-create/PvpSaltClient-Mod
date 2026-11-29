package com.pvpsalt.client.module;

import net.minecraft.client.gui.GuiGraphics;

public class SpeedDisplay extends HudModule {
    private double lx, lz, bps;

    public SpeedDisplay() { super("Speed", "Your speed in blocks per second.", Category.HUD, 6, 34); }

    @Override
    public void onTick() {
        var p = mc.player;
        if (p == null) return;
        bps = Math.hypot(p.getX() - lx, p.getZ() - lz) * 20.0;
        lx = p.getX(); lz = p.getZ();
    }

    @Override
    protected void draw(GuiGraphics g, int x, int y) { line(g, String.format("Speed: %.1f b/s", bps), x, y); }
}
