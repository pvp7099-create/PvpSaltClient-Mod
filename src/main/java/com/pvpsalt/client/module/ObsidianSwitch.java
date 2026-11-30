package com.pvpsalt.client.module;

public class ObsidianSwitch extends ClickModule {
    public ObsidianSwitch() { super("Obsidian Switch", "Punch the ground with your sword to switch to obsidian."); }

    @Override
    protected void onClick(boolean left, boolean right) {
        if (left && holdsSword() && targetBlock() != null) swapTo(is("obsidian"));
    }
}
