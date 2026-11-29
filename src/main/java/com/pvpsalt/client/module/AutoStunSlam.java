package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.ItemUtil;
import com.pvpsalt.client.util.Targeting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;

/**
 * Stun slam: when the player under your crosshair is blocking with a shield,
 * hit with the axe to disable it, then swap to the mace and hit again.
 */
public class AutoStunSlam extends Module {
    private final Setting.Num range = add(new Setting.Num("Range", 3.0, 2.0, 6.0, 0.1));
    private final Setting.Num axeSlot = add(new Setting.Num("Axe slot (0=auto)", 0, 0, 9, 1));
    private final Setting.Num maceSlot = add(new Setting.Num("Mace slot (0=auto)", 0, 0, 9, 1));
    private final Setting.Num delay = add(new Setting.Num("Slam delay (ticks)", 2, 0, 10, 1));
    private final Setting.Bool waitCooldown = add(new Setting.Bool("Wait for attack cooldown", true));
    private final Setting.Bool swapBack = add(new Setting.Bool("Swap back afterwards", true));
    private int state, timer, cooldown, prevSlot;
    private LivingEntity target;

    public AutoStunSlam() { super("Auto Stun Slam", "Axe-stuns a blocking player, then mace-slams.", Category.COMBAT); }

    @Override
    public void onDisable() { state = 0; target = null; }

    private void attack(LivingEntity e) {
        mc.gameMode.attack(mc.player, e);
        mc.player.swing(InteractionHand.MAIN_HAND);
    }

    private void finish() {
        if (swapBack.value && prevSlot >= 0) ItemUtil.select(prevSlot);
        state = 0; cooldown = 10; target = null;
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.gameMode == null || mc.screen != null) { state = 0; return; }
        if (cooldown > 0) cooldown--;

        switch (state) {
            case 0 -> {
                if (cooldown > 0) return;
                var r = Targeting.find(range.value);
                if (r == null || !r.entity().isBlocking()) return;
                if (waitCooldown.value && mc.player.getAttackStrengthScale(0.5f) < 0.9f) return;
                int axe = ItemUtil.resolve(axeSlot, ItemUtil::isAxe);
                int mace = ItemUtil.resolve(maceSlot, ItemUtil::isMace);
                if (axe < 0 || mace < 0) return;
                prevSlot = ItemUtil.selected();
                target = r.entity();
                ItemUtil.select(axe);
                attack(target);
                state = 1;
                timer = delay.i();
            }
            case 1 -> {
                if (--timer > 0) return;
                int mace = ItemUtil.resolve(maceSlot, ItemUtil::isMace);
                if (mace < 0 || target == null || !target.isAlive()) { finish(); return; }
                ItemUtil.select(mace);
                state = 2;
            }
            case 2 -> {
                if (target != null && target.isAlive() && mc.player.distanceTo(target) <= range.value + 1.0) attack(target);
                finish();
            }
            default -> state = 0;
        }
    }
}
