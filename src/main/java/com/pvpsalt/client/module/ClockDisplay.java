package com.pvpsalt.client.module;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import net.minecraft.client.gui.GuiGraphics;

public class ClockDisplay extends HudModule {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    public ClockDisplay() { super("Clock", "Current system time.", Category.HUD, 6, 48); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) { line(g, "Time: " + LocalTime.now().format(FMT), x, y); }
}
