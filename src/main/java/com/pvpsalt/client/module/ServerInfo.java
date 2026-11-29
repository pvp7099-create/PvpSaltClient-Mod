package com.pvpsalt.client.module;

import net.minecraft.client.gui.GuiGraphics;

public class ServerInfo extends HudModule {
    public ServerInfo() { super("Server Info", "Server address you are connected to.", Category.HUD, 6, 76); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        var s = mc.getCurrentServer();
        line(g, "Server: " + (s == null ? "Singleplayer" : s.ip), x, y);
    }
}
