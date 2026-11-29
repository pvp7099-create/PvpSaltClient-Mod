package com.pvpsalt.client.module;

import com.pvpsalt.client.util.Inputs;
import net.minecraft.client.gui.GuiGraphics;

public class Keystrokes extends HudModule {
    public Keystrokes() {
        super("Keystrokes", "Shows live keyboard and mouse presses.", Category.COMBAT, 110, 6);
    }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        int s = 20, gap = 2;
        box(g, "W", mc.options.keyUp.isDown(), x + s + gap, y, s, s);
        box(g, "A", mc.options.keyLeft.isDown(), x, y + s + gap, s, s);
        box(g, "S", mc.options.keyDown.isDown(), x + s + gap, y + s + gap, s, s);
        box(g, "D", mc.options.keyRight.isDown(), x + 2 * (s + gap), y + s + gap, s, s);
        int w = (s * 3 + gap * 2 - gap) / 2;
        box(g, "LMB", Inputs.mouse(0), x, y + 2 * (s + gap), w, s);
        box(g, "RMB", Inputs.mouse(1), x + w + gap, y + 2 * (s + gap), w, s);
        box(g, "SPACE", mc.options.keyJump.isDown(), x, y + 3 * (s + gap), s * 3 + gap * 2, 14);
    }

    private void box(GuiGraphics g, String label, boolean down, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, down ? 0xC0FFFFFF : 0x90000000);
        int tw = mc.font.width(label);
        g.drawString(mc.font, label, x + (w - tw) / 2, y + (h - 8) / 2, down ? 0xFF000000 : 0xFFFFFFFF, false);
    }
}
