package com.pvpsalt.client.module;

public class PearlSwitch extends ClickModule {
    public PearlSwitch() { super("Pearl Switch", "Right click your sword or totem to switch to your pearl."); }

    @Override
    protected void onClick(boolean left, boolean right) {
        if (right && (holdsSword() || holds("totem_of_undying"))) swapTo(is("ender_pearl"));
    }
}
