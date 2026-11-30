package com.pvpsalt.client.module;

public class NoViewBob extends Module {
    private boolean saved = true;

    public NoViewBob() { super("No View Bob", "Turns off view bobbing while enabled.", Category.CPVP); }

    @Override
    public void onEnable() {
        saved = mc.options.bobView().get();
        mc.options.bobView().set(false);
    }

    @Override
    public void onDisable() { mc.options.bobView().set(saved); }
}
