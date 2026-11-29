package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public class ArmorStatus extends HudModule {
    private final Setting.Bool numbers = add(new Setting.Bool("Durability numbers", true));
    private static final EquipmentSlot[] SLOTS = {
        EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };

    public ArmorStatus() { super("Armor Status", "Equipped armor and durability.", Category.HUD, 6, 225); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        int yy = y;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack s = mc.player.getItemBySlot(slot);
            if (s.isEmpty()) continue;
            g.renderItem(s, x, yy);
            g.renderItemDecorations(mc.font, s, x, yy);
            if (numbers.value && s.getMaxDamage() > 0) {
                g.drawString(mc.font, String.valueOf(s.getMaxDamage() - s.getDamageValue()), x + 20, yy + 4, 0xFFFFFFFF, true);
            }
            yy += 18;
        }
    }
}
