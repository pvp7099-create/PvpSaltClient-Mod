package com.pvpsalt.client.module;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

public class ItemInfo extends HudModule {
    public ItemInfo() { super("Item Info", "Name and durability of the held item.", Category.HUD, 210, 62); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        ItemStack s = mc.player.getMainHandItem();
        if (s.isEmpty()) return;
        int yy = y;
        yy += line(g, s.getHoverName().getString() + (s.getCount() > 1 ? " x" + s.getCount() : ""), x, yy);
        if (s.getMaxDamage() > 0) {
            line(g, "Durability: " + (s.getMaxDamage() - s.getDamageValue()) + "/" + s.getMaxDamage(), x, yy);
        }
    }
}
