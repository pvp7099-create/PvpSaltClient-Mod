package com.pvpsalt.client.module;

import com.pvpsalt.client.util.ItemUtil;

public class AxeSwap extends ClickModule {
    public AxeSwap() { super("Axe Swap", "Switch to your axe when you hit a shielding player with a sword."); }

    @Override
    protected void onClick(boolean left, boolean right) {
        var t = targetEntity();
        if (left && holdsSword() && t != null && t.isBlocking()) swapTo(ItemUtil::isAxe);
    }
}
