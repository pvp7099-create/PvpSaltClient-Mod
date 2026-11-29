package com.pvpsalt.client.module;

import com.pvpsalt.client.util.Targeting;
import net.minecraft.client.gui.GuiGraphics;

public class DamageIndicator extends HudModule {
    public DamageIndicator() { super("Damage Indicator", "Health of the mob/player you look at.", Category.COMBAT, 210, 10); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        var r = Targeting.find(8.0);
        if (r == null) return;
        var e = r.entity();
        line(g, e.getName().getString() + "  " + String.format("%.1f / %.1f", e.getHealth(), e.getMaxHealth()), x, y);
    }
}
