package com.pvpsalt.client.util;

import com.pvpsalt.client.setting.Setting;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

public final class ItemUtil {
    private ItemUtil() {}

    public static String path(ItemStack s) { return BuiltInRegistries.ITEM.getKey(s.getItem()).getPath(); }
    public static boolean isSpear(ItemStack s) { return path(s).endsWith("_spear"); }
    public static boolean isSword(ItemStack s) { return path(s).endsWith("_sword"); }
    public static boolean isAxe(ItemStack s) { return path(s).endsWith("_axe"); }
    public static boolean isMace(ItemStack s) { return path(s).equals("mace"); }

    public static int findHotbar(Predicate<ItemStack> p) {
        var inv = Minecraft.getInstance().player.getInventory();
        for (int i = 0; i < 9; i++) if (p.test(inv.getItem(i))) return i;
        return -1;
    }

    /** Slot setting: 0 = auto-detect in hotbar, 1-9 = fixed slot. Returns 0-based slot or -1. */
    public static int resolve(Setting.Num s, Predicate<ItemStack> p) {
        return s.i() > 0 ? s.i() - 1 : findHotbar(p);
    }

    public static int selected() { return Minecraft.getInstance().player.getInventory().getSelectedSlot(); }
    public static void select(int slot) { Minecraft.getInstance().player.getInventory().setSelectedSlot(slot); }
}
