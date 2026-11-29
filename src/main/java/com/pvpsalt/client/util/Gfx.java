package com.pvpsalt.client.util;

import net.minecraft.client.gui.GuiGraphics;

/** Scaling helpers. If a Minecraft update changes the pose API, this is the only file to fix. */
public final class Gfx {
    private Gfx() {}

    public static void pushScale(GuiGraphics g, float s) {
        g.pose().pushMatrix();
        g.pose().scale(s, s);
    }

    public static void pop(GuiGraphics g) { g.pose().popMatrix(); }
}
