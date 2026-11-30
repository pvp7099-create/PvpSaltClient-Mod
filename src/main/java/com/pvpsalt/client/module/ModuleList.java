package com.pvpsalt.client.module;

import com.pvpsalt.client.PvpSaltClient;
import net.minecraft.client.gui.GuiGraphics;

public class ModuleList extends HudModule {
    public ModuleList() {
        super("Module List", "Shows your enabled modules on screen.", Category.CPVP, 300, 6);
        this.enabled = false;
    }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        int yy = y;
        for (Module m : PvpSaltClient.modules.modules) {
            if (!m.enabled || m == this || m instanceof HudModule || m.hold) continue;
            yy += line(g, m.name, x, yy);
        }
    }
}
