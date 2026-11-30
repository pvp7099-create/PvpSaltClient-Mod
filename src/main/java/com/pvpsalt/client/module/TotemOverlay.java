package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.ItemUtil;
import net.minecraft.client.gui.GuiGraphics;

/** Red screen edges when you carry a totem but are not holding it. */
public class TotemOverlay extends Module {
    private final Setting.Num strength = add(new Setting.Num("Strength", 60, 10, 100, 1));

    public TotemOverlay() { super("Totem Overlay", "Red overlay when you are not holding a totem.", Category.CPVP); }

    private static boolean totem(net.minecraft.world.item.ItemStack s) { return ItemUtil.path(s).equals("totem_of_undying"); }

    @Override
    public void onRender(GuiGraphics g) {
        var p = mc.player;
        if (p == null || mc.screen != null) return;
        if (totem(p.getMainHandItem()) || totem(p.getOffhandItem())) return;
        boolean has = false;
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize() && !has; i++) has = totem(inv.getItem(i));
        if (!has) return;
        int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
        int max = strength.i() * 255 / 100 / 2;
        int band = 26;
        for (int i = 0; i < band; i++) {
            int a = max * (band - i) / band;
            int c = (a << 24) | 0xE01010;
            g.fill(0, i, w, i + 1, c);
            g.fill(0, h - i - 1, w, h - i, c);
            g.fill(i, 0, i + 1, h, c);
            g.fill(w - i - 1, 0, w - i, h, c);
        }
    }
}
