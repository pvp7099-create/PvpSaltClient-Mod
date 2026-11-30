package com.pvpsalt.client.module;

public class CrystalAnchor extends ClickModule {
    public CrystalAnchor() { super("Crystal Anchor", "Right click the ground with a crystal to switch to your respawn anchor."); }

    @Override
    protected void onClick(boolean left, boolean right) {
        if (right && holds("end_crystal") && targetBlock() != null) swapTo(is("respawn_anchor"));
    }
}
