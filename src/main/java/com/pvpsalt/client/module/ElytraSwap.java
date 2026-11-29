package com.pvpsalt.client.module;

import com.pvpsalt.client.util.ItemUtil;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;

/** Bind a key: swaps your chestplate and elytra from your inventory. */
public class ElytraSwap extends Module {
    public ElytraSwap() { super("Elytra Swap", "Key swaps chestplate <-> elytra.", Category.UTILITY); }

    @Override
    public void onKey() {
        var p = mc.player;
        if (p == null || mc.gameMode == null) return;
        var menu = p.inventoryMenu;
        boolean wearingElytra = ItemUtil.path(p.getItemBySlot(EquipmentSlot.CHEST)).equals("elytra");
        int src = -1;
        for (int i = 9; i <= 44; i++) {
            ItemStack s = menu.getSlot(i).getItem();
            if (s.isEmpty()) continue;
            String id = ItemUtil.path(s);
            if (wearingElytra ? id.endsWith("_chestplate") : id.equals("elytra")) { src = i; break; }
        }
        if (src < 0) return;
        click(src); click(6); click(src);
    }

    private void click(int slot) {
        mc.gameMode.handleInventoryMouseClick(mc.player.inventoryMenu.containerId, slot, 0, ClickType.PICKUP, mc.player);
    }
}
