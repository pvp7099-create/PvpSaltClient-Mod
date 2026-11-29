package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.CombatStats;
import net.minecraft.client.gui.GuiGraphics;

public class ComboDisplay extends HudModule {
    private final Setting.Bool alwaysShow = add(new Setting.Bool("Always show", true));

    public ComboDisplay() { super("Combo Display", "Consecutive hits without being hit.", Category.COMBAT, 110, 104); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        if (!alwaysShow.value && CombatStats.combo == 0) return;
        line(g, "Combo: " + CombatStats.combo, x, y);
    }
}
