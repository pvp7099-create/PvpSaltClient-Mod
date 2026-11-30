package com.pvpsalt.client.module;

import com.pvpsalt.client.util.ItemUtil;

public class GapSwap extends ClickModule {
    public GapSwap() { super("Gap Swap", "Right click with a sword to switch to your golden apple."); }

    @Override
    protected void onClick(boolean left, boolean right) {
        if (right && holdsSword()) swapTo(s -> ItemUtil.path(s).contains("golden_apple"));
    }
}
