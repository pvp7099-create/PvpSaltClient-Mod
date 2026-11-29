package com.pvpsalt.client.module;

public class ToggleSneak extends Module {
    public ToggleSneak() { super("Toggle Sneak", "Keeps sneak active without holding the key.", Category.COMBAT); }

    @Override
    public void onTick() {
        if (mc.player == null || mc.screen != null) return;
        mc.options.keyShift.setDown(true);
    }

    @Override
    public void onDisable() { mc.options.keyShift.setDown(false); }
}
