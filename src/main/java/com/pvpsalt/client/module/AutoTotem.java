package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.ItemUtil;
import net.minecraft.world.inventory.ClickType;

/** Keeps a totem of undying in your offhand. */
public class AutoTotem extends Module {
    private final Setting.Num delay = add(new Setting.Num("Delay (ticks)", 2, 0, 20, 1));
    private final Setting.Num health = add(new Setting.Num("Only below health", 20, 1, 20, 1));
    private int cooldown;

    public AutoTotem() { super("Auto Totem", "Moves a totem into your offhand.", Category.COMBAT); }

    @Override
    public void onTick() {
        var p = mc.player;
        if (p == null || mc.gameMode == null) return;
        if (cooldown > 0) { cooldown--; return; }
        if (p.getHealth() > health.value) return;
        if (ItemUtil.path(p.getOffhandItem()).equals("totem_of_undying")) return;
        var menu = p.inventoryMenu;
        for (int i = 9; i <= 44; i++) {
            var s = menu.getSlot(i).getItem();
            if (!s.isEmpty() && ItemUtil.path(s).equals("totem_of_undying")) {
                mc.gameMode.handleInventoryMouseClick(menu.containerId, i, 40, ClickType.SWAP, p);
                cooldown = delay.i();
                return;
            }
        }
    }
}
