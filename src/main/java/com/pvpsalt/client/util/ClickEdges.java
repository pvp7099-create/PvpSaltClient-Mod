package com.pvpsalt.client.util;

import net.minecraft.client.Minecraft;

/** Left/right mouse "just pressed" flags, updated once per tick (only while no screen is open). */
public final class ClickEdges {
    public static boolean left, right;
    private static boolean pl, pr;

    private ClickEdges() {}

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        boolean l = mc.screen == null && Inputs.mouse(0);
        boolean r = mc.screen == null && Inputs.mouse(1);
        left = l && !pl;
        right = r && !pr;
        pl = l;
        pr = r;
    }
}
