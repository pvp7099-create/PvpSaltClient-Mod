package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import net.minecraft.client.gui.GuiGraphics;

public class Coordinates extends HudModule {
    private final Setting.Bool biome = add(new Setting.Bool("Show biome", true));

    public Coordinates() { super("Coordinates", "XYZ, facing direction and biome.", Category.HUD, 6, 90); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        var p = mc.player;
        int yy = y;
        yy += line(g, String.format("XYZ: %.1f %.1f %.1f", p.getX(), p.getY(), p.getZ()), x, yy);
        String dir = p.getDirection().getName();
        yy += line(g, "Facing: " + Character.toUpperCase(dir.charAt(0)) + dir.substring(1), x, yy);
        if (biome.value && mc.level != null) {
            String b = mc.level.getBiome(p.blockPosition()).getRegisteredName();
            b = b.substring(b.indexOf(':') + 1).replace('_', ' ');
            line(g, "Biome: " + b, x, yy);
        }
    }
}
