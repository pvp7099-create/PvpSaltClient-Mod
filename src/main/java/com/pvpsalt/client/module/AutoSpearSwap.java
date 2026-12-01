package com.pvpsalt.client.module;

import com.mojang.blaze3d.platform.InputConstants;
import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.Inputs;
import com.pvpsalt.client.util.ItemUtil;
import com.pvpsalt.client.util.Targeting;
import net.minecraft.client.KeyMapping;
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
    private final Setting.Mode trigger = add(new Setting.Mode("Trigger", 2, "Range", "Wind charge in air", "Key only", "Lunge swap (hold key)"));
    private final Setting.Mode carrier = add(new Setting.Mode("Lunge: between jabs", 0, "Previous item", "Empty hand"));
    private final Setting.Num interval = add(new Setting.Num("Lunge: interval (ticks)", 5, 1, 40, 1));
    private final Setting.Num itemSlot = add(new Setting.Num("Swap item slot (0=auto)", 0, 0, 9, 1));
    private final Setting.Num spearSlot = add(new Setting.Num("Spear slot (0=auto)", 0, 0, 9, 1));
    private final Setting.Bool swapBack = add(new Setting.Bool("Swap back (land / close)", true));
    private final Setting.Num window = add(new Setting.Num("Air window (ticks)", 12, 2, 40, 1));
    private final Setting.Num minRange = add(new Setting.Num("Range: min distance", 3.0, 1.0, 6.0, 0.1));
    private final Setting.Num maxRange = add(new Setting.Num("Range: max distance", 6.0, 3.0, 12.0, 0.1));
    private final Setting.Num delay = add(new Setting.Num("Swap delay (ticks)", 1, 0, 10, 1));
    private int cooldown, pending, lungeCd, lungeStage, origSlot = -1;
    private boolean swapped, prevRc, wasHeld;
    private int lastSlot = -1;

    public AutoSpearSwap() {
        super("Auto Spear Swap", "Press V to swap spear <-> your item (or use another trigger).", Category.COMBAT);
        key = GLFW.GLFW_KEY_V;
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
        if (trigger.get().startsWith("Lunge")) return; // hold-to-lunge is handled in onTick
        if (mc.player == null || mc.screen != null) return;
        int spear = ItemUtil.resolve(spearSlot, ItemUtil::isSpear);
        int other = ItemUtil.resolve(itemSlot, this::matches);
        int cur = ItemUtil.selected();
        if (spear < 0) return;
        if (cur != spear) {
            lastSlot = cur;
            ItemUtil.select(spear);
        } else {
            int back = (other >= 0 && other != spear) ? other : lastSlot;
            if (back >= 0) ItemUtil.select(back);
        }
    }

    @Override
    public void onDisable() { swapped = false; cooldown = 0; pending = 0; lungeStage = 0; lungeCd = 0; origSlot = -1; wasHeld = false; }

    @Override
    public void onTick() {
        var p = mc.player;
        if (p == null || mc.screen != null) return;
        boolean rc = Inputs.mouse(1);
        boolean rcEdge = rc && !prevRc;
        prevRc = rc;
        if (trigger.get().startsWith("Lunge")) { lungeTick(); return; }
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

    /**
     * Hold the module key: every N ticks it selects the spear and queues a left click, which vanilla runs at the
     * start of the next tick; then it hands the carrier item (previous item / empty hand) back.
     */
    private void lungeTick() {
        boolean held = key >= 0 && Inputs.key(key) && mc.screen == null;

        if (lungeStage == 1) { // the jab was consumed at the start of this tick
            int back = origSlot;
            if (carrier.get().equals("Empty hand")) {
                int empty = ItemUtil.findHotbar(ItemStack::isEmpty);
                if (empty >= 0) back = empty;
            }
            if (back >= 0) ItemUtil.select(back);
            lungeStage = 0;
            lungeCd = interval.i();
            wasHeld = held;
            return;
        }

        if (held && !wasHeld) origSlot = ItemUtil.selected();
        if (!held && wasHeld && origSlot >= 0) { ItemUtil.select(origSlot); origSlot = -1; }
        wasHeld = held;
        if (!held) return;
        if (lungeCd > 0) { lungeCd--; return; }

        int spear = ItemUtil.resolve(spearSlot, ItemUtil::isSpear);
        if (spear < 0) return;
        ItemUtil.select(spear);
        KeyMapping.click(InputConstants.Type.MOUSE.getOrCreate(GLFW.GLFW_MOUSE_BUTTON_LEFT));
        lungeStage = 1;
    }
}
