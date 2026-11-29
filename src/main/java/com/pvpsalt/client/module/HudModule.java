package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import net.minecraft.client.gui.GuiGraphics;

public abstract class HudModule extends Module {
    protected final Setting.Num posX, posY;

    protected HudModule(String name, String description, Category category, int defX, int defY) {
        super(name, description, category);
        posX = add(new Setting.Num("X", defX, 0, 1000, 1));
        posY = add(new Setting.Num("Y", defY, 0, 600, 1));
        this.enabled = true;
    }

    protected abstract void draw(GuiGraphics g, int x, int y);

    @Override
    public final void onRender(GuiGraphics g) {
        draw(g, posX.i(), posY.i());
    }

    /** Draws one line of text with a translucent backing; returns its height. */
    protected int line(GuiGraphics g, String s, int x, int y) {
        int w = mc.font.width(s);
        g.fill(x - 2, y - 2, x + w + 2, y + 10, 0x80000000);
        g.drawString(mc.font, s, x, y, 0xFFFFFFFF, true);
        return 13;
    }
}
