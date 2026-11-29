package com.pvpsalt.client.module;

import com.pvpsalt.client.util.CombatStats;
import net.minecraft.client.gui.GuiGraphics;

public class ReachDisplay extends HudModule {
    public ReachDisplay() { super("Reach Display", "Distance of your last hit.", Category.COMBAT, 110, 90); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        String v = CombatStats.lastReach < 0 ? "--" : String.format("%.2f", CombatStats.lastReach);
        line(g, "Reach: " + v, x, y);
    }
}
