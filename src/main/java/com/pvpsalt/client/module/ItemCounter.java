package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.ItemUtil;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

public class ItemCounter extends HudModule {
    private final Setting.Mode item = add(new Setting.Mode("Item", 0,
        "end_crystal", "obsidian", "totem_of_undying", "golden_apple", "ender_pearl",
        "respawn_anchor", "glowstone", "experience_bottle", "arrow", "cobweb"));

    public ItemCounter() { super("Item Counter", "Counts an item in your inventory.", Category.HUD, 6, 134); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        var inv = mc.player.getInventory();
        int n = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (!s.isEmpty() && ItemUtil.path(s).equals(item.get())) n += s.getCount();
        }
        line(g, item.get().replace('_', ' ') + ": " + n, x, y);
    }
}
