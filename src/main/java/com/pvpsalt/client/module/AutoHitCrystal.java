package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.Inputs;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.phys.EntityHitResult;

/** Hits an end crystal as soon as it is under your crosshair. */
public class AutoHitCrystal extends Module {
    private final Setting.Bool needClick = add(new Setting.Bool("Require left mouse held", true));
    private final Setting.Num delay = add(new Setting.Num("Delay (ticks)", 1, 0, 10, 1));
    private int cooldown;

    public AutoHitCrystal() { super("Auto Hit Crystal", "Breaks the end crystal you are looking at.", Category.COMBAT); }

    @Override
    public void onTick() {
        if (mc.player == null || mc.gameMode == null || mc.screen != null) return;
        if (cooldown > 0) { cooldown--; return; }
        if (needClick.value && !Inputs.mouse(0)) return;
        if (mc.hitResult instanceof EntityHitResult ehr && ehr.getEntity() instanceof EndCrystal crystal) {
            mc.gameMode.attack(mc.player, crystal);
            mc.player.swing(InteractionHand.MAIN_HAND);
            cooldown = delay.i();
        }
    }
}
