package com.pvpsalt.client.module;

import net.minecraft.client.gui.GuiGraphics;

public class PackDisplay extends HudModule {
    public PackDisplay() { super("Pack Display", "Shows your active resource packs.", Category.HUD, 6, 148); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        int yy = y, n = 0;
        for (var pack : mc.getResourcePackRepository().getSelectedPacks()) {
            if (pack.isRequired()) continue;
            yy += line(g, pack.getTitle().getString(), x, yy);
            if (++n >= 5) break;
        }
    }
}
