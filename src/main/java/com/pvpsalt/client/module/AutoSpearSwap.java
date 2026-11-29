package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.Inputs;
import com.pvpsalt.client.util.ItemUtil;
import com.pvpsalt.client.util.Targeting;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/**
 * Swaps between your spear and an item you choose (wind charge, mace, sword...).
 * Triggers: "Range" (target in spear range), "Wind charge in air" (use the swap item, and once you are airborne
 * it swaps to the spear), or press the module key (default Z) at any time to swap by hand.
 */
public class AutoSpearSwap extends Module {
    private final Setting.Mode swapItem = add(new Setting.Mode("Swap with", 0,
        "Wind Charge", "Mace", "Sword", "Axe", "Trident", "Ender Pearl", "Golden Apple", "Totem"));
    private final Setting.Mode trigger = add(new Setting.Mode("Trigger", 1, "Range", "Wind charge in air", "Key only"));
    private final Setting.Num itemSlot = add(new Setting.Num("Swap item slot (0=auto)", 0, 0, 9, 1));
    private final Setting.Num spearSlot = add(new Setting.Num("Spear slot (0=auto)", 0, 0, 9, 1));
    private final Setting.Bool swapBack = add(new Setting.Bool("Swap back (land / close)", true));
    private final Setting.Num window = add(new Setting.Num("Air window (ticks)", 12, 2, 40, 1));
    private final Setting.Num minRange = add(new Setting.Num("Range: min distance", 3.0, 1.0, 6.0, 0.1));
    private final Setting.Num maxRange = add(new Setting.Num("Range: max distance", 6.0, 3.0, 12.0, 0.1));
    private final Setting.Num delay = add(new Setting.Num("Swap delay (ticks)", 1, 0, 10, 1));
    private int cooldown, pending;
    private boolean swapped, prevRc;

    public AutoSpearSwap() {
        super("Auto Spear Swap", "Swap spear <-> an item you pick. Key (Z) swaps by hand.", Category.COMBAT);
        key = GLFW.GLFW_KEY_Z;
    }

    private boolean matches(ItemStack s) {
        String id = ItemUtil.path(s);
        return switch (swapItem.get()) {
            case "Wind Charge" -> id.equals("wind_charge");
            case "Mace" -> id.equals("mace");
            case "Sword" -> id.endsWith("_sword");
            case "Axe" -> id.endsWith("_axe");
            case "Trident" -> id.equals("trident");
            case "Ender Pearl" -> id.equals("ender_pearl");
            case "Golden Apple" -> id.contains("golden_apple");
            default -> id.equals("totem_of_undying");
        };
    }

    /** The module key swaps by hand, whatever the trigger mode. */
    @Override
    public void onKey() {
        if (mc.player == null || mc.screen != null) return;
        int spear = ItemUtil.resolve(spearSlot, ItemUtil::isSpear);
        int other = ItemUtil.resolve(itemSlot, this::matches);
        if (spear < 0 && other < 0) return;
        int cur = ItemUtil.selected();
        if (cur == spear && other >= 0) ItemUtil.select(other);
        else if (spear >= 0) ItemUtil.select(spear);
    }

    @Override
    public void onDisable() { swapped = false; cooldown = 0; pending = 0; }

    @Override
    public void onTick() {
        var p = mc.player;
        if (p == null || mc.screen != null) return;
        boolean rc = Inputs.mouse(1);
        boolean rcEdge = rc && !prevRc;
        prevRc = rc;
        if (cooldown > 0) { cooldown--; return; }

        int spear = ItemUtil.resolve(spearSlot, ItemUtil::isSpear);
        int other = ItemUtil.resolve(itemSlot, this::matches);
        int cur = ItemUtil.selected();

        switch (trigger.get()) {
            case "Range" -> {
                if (spear < 0) return;
                var r = Targeting.find(maxRange.value);
                if (r != null && r.dist() >= minRange.value && cur != spear) {
                    ItemUtil.select(spear);
                    swapped = true;
                    cooldown = delay.i();
                } else if (swapBack.value && swapped && cur == spear && other >= 0
                        && (r == null || r.dist() < minRange.value)) {
                    ItemUtil.select(other);
                    swapped = false;
                    cooldown = delay.i();
                }
            }
            case "Wind charge in air" -> {
                if (rcEdge && other >= 0 && cur == other) pending = window.i();
                if (pending > 0) {
                    pending--;
                    if (!p.onGround() && spear >= 0) {
                        ItemUtil.select(spear);
                        swapped = true;
                        pending = 0;
                        cooldown = delay.i();
                    }
                } else if (swapBack.value && swapped && p.onGround() && other >= 0 && cur == spear) {
                    ItemUtil.select(other);
                    swapped = false;
                    cooldown = delay.i();
                }
            }
            default -> { }
        }
    }
}
