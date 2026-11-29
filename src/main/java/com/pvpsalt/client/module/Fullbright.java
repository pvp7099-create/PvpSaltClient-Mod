package com.pvpsalt.client.module;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class Fullbright extends Module {
    private boolean added;

    public Fullbright() { super("Fullbright", "Maximum brightness (client-side night vision).", Category.VISUALS); }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        if (!mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
            mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, false));
            added = true;
        }
    }

    @Override
    public void onDisable() {
        if (added && mc.player != null) mc.player.removeEffect(MobEffects.NIGHT_VISION);
        added = false;
    }
}
