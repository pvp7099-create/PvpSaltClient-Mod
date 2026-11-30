package com.pvpsalt.client.module;

public class BreachSwap extends ClickModule {
    public BreachSwap() { super("Breach Swap", "Attack a player with a sword to switch to your mace."); }

    @Override
    protected void onClick(boolean left, boolean right) {
        if (left && holdsSword() && targetEntity() != null) swapTo(is("mace"));
    }
}
