package com.pvpsalt.client.module;

import com.pvpsalt.client.util.CrystalStats;
import net.minecraft.client.gui.GuiGraphics;

/** How fast you place and break crystals (counts your real clicks). */
public class CrystalSpeed extends HudModule {
    public CrystalSpeed() { super("Crystal Speed", "Crystals placed / broken per second.", Category.CPVP, 110, 120); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        int yy = y;
        yy += line(g, "Place/s: " + CrystalStats.placedPerSec() + "   Best: " + CrystalStats.bestPlaced(), x, yy);
        yy += line(g, "Break/s: " + CrystalStats.brokenPerSec() + "   Best: " + CrystalStats.bestBroken(), x, yy);
        line(g, "Total: " + CrystalStats.totalPlaced() + " placed, " + CrystalStats.totalBroken() + " broken", x, yy);
    }
}
