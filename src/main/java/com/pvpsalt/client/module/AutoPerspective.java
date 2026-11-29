package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import net.minecraft.client.CameraType;

public class AutoPerspective extends Module {
    private final Setting.Bool elytra = add(new Setting.Bool("Third person while gliding", true));
    private final Setting.Bool riding = add(new Setting.Bool("Third person while riding", false));
    private CameraType saved;
    private boolean active;

    public AutoPerspective() { super("Auto Perspective", "Switches camera angle during events.", Category.VISUALS); }

    @Override
    public void onTick() {
        var p = mc.player;
        if (p == null) return;
        boolean cond = (elytra.value && p.isFallFlying()) || (riding.value && p.isPassenger());
        if (cond && !active) {
            saved = mc.options.getCameraType();
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            active = true;
        } else if (!cond && active) {
            if (saved != null) mc.options.setCameraType(saved);
            active = false;
        }
    }

    @Override
    public void onDisable() {
        if (active && saved != null) mc.options.setCameraType(saved);
        active = false;
    }
}
