package com.pvpsalt.client.module;

public class CrystalSwitch extends ClickModule {
    public CrystalSwitch() { super("Crystal Switch", "Punch obsidian or bedrock with a sword to switch to a crystal."); }

    @Override
    protected void onClick(boolean left, boolean right) {
        String b = targetBlock();
        if (left && holdsSword() && b != null && (b.equals("obsidian") || b.equals("bedrock"))) swapTo(is("end_crystal"));
    }
}
