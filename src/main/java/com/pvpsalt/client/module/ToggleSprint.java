package com.pvpsalt.client.module;

public class ToggleSprint extends Module {
    public ToggleSprint() { super("Toggle Sprint", "Keeps sprint active while moving forward.", Category.COMBAT); }

    @Override
    public void onTick() {
        if (mc.player == null || mc.screen != null) return;
        if (mc.options.keyUp.isDown()) mc.options.keySprint.setDown(true);
    }

    @Override
    public void onDisable() { mc.options.keySprint.setDown(false); }
}
