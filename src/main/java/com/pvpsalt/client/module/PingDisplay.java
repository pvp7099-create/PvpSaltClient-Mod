package com.pvpsalt.client.module;

import net.minecraft.client.gui.GuiGraphics;

public class PingDisplay extends HudModule {
    public PingDisplay() { super("Ping", "Server latency.", Category.HUD, 6, 20); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        String v = "--";
        if (mc.getConnection() != null && mc.player != null) {
            var info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) v = info.getLatency() + " ms";
        }
        line(g, "Ping: " + v, x, y);
    }
}
