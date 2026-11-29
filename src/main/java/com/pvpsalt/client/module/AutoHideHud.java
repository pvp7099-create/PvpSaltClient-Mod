package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.Inputs;

public class AutoHideHud extends Module {
    private final Setting.Num idle = add(new Setting.Num("Idle seconds", 4, 1, 30, 1));
    private long last = System.currentTimeMillis();
    private double lx, ly, lz;
    private float lyaw, lpitch;

    public AutoHideHud() { super("Autohide HUD", "Hides HUD elements when you are inactive.", Category.HUD); }

    public boolean hidden() { return System.currentTimeMillis() - last > idle.i() * 1000L; }

    @Override
    public void onTick() {
        var p = mc.player;
        if (p == null) return;
        boolean active = p.getX() != lx || p.getY() != ly || p.getZ() != lz
            || p.getYRot() != lyaw || p.getXRot() != lpitch
            || mc.options.keyUp.isDown() || mc.options.keyDown.isDown()
            || mc.options.keyLeft.isDown() || mc.options.keyRight.isDown()
            || mc.options.keyJump.isDown() || mc.options.keyShift.isDown()
            || Inputs.mouse(0) || Inputs.mouse(1) || mc.screen != null;
        if (active) last = System.currentTimeMillis();
        lx = p.getX(); ly = p.getY(); lz = p.getZ(); lyaw = p.getYRot(); lpitch = p.getXRot();
    }
}
