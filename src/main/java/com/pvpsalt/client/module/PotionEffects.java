package com.pvpsalt.client.module;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.effect.MobEffectInstance;

public class PotionEffects extends HudModule {
    public PotionEffects() { super("Potion Effects", "Active effects with timers.", Category.HUD, 6, 305); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        int yy = y;
        for (MobEffectInstance e : mc.player.getActiveEffects()) {
            String name = e.getEffect().value().getDisplayName().getString();
            int amp = e.getAmplifier();
            String lvl = amp > 0 ? " " + (amp + 1) : "";
            String time;
            if (e.isInfiniteDuration()) {
                time = "inf";
            } else {
                int sec = e.getDuration() / 20;
                time = String.format("%d:%02d", sec / 60, sec % 60);
            }
            yy += line(g, name + lvl + "  " + time, x, yy);
        }
    }
}
