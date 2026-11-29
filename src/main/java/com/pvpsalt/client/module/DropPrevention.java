package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.ItemUtil;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;

public class DropPrevention extends Module {
    private final Setting.Mode mode = add(new Setting.Mode("Protect", 0, "Weapons", "Whole hotbar", "Everything"));

    public DropPrevention() { super("Drop Prevention", "Stops you from accidentally dropping items.", Category.UTILITY); }

    public boolean shouldBlock(LocalPlayer p) {
        ItemStack s = p.getInventory().getItem(p.getInventory().getSelectedSlot());
        if (s.isEmpty()) return false;
        return switch (mode.get()) {
            case "Everything", "Whole hotbar" -> true;
            default -> {
                String id = ItemUtil.path(s);
                yield id.endsWith("_sword") || id.endsWith("_axe") || id.endsWith("_spear")
                    || id.equals("mace") || id.equals("trident") || id.equals("bow")
                    || id.equals("crossbow") || id.equals("totem_of_undying") || id.equals("shield");
            }
        };
    }
}
