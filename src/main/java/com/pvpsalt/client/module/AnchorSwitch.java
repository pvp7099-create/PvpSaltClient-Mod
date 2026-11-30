package com.pvpsalt.client.module;

public class AnchorSwitch extends ClickModule {
    private boolean fromAnchor;

    public AnchorSwitch() { super("Anchor Switch", "Place an anchor: switch to glowstone, then back after charging."); }

    @Override
    protected void onClick(boolean left, boolean right) {
        if (!right) return;
        if (holds("respawn_anchor") && targetBlock() != null) {
            if (swapTo(is("glowstone"))) fromAnchor = true;
        } else if (holds("glowstone") && fromAnchor) {
            swapTo(is("respawn_anchor"));
            fromAnchor = false;
        }
    }

    @Override
    public void onDisable() { fromAnchor = false; }
}
