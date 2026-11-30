package com.pvpsalt.client.module;

public class ElytraSwitch extends Module {
    private boolean prevJump;

    public ElytraSwitch() { super("Elytra Switch", "Double jump in the air to select your elytra.", Category.CPVP); }

    @Override
    public void onTick() {
        var p = mc.player;
        if (p == null || mc.screen != null) { prevJump = false; return; }
        boolean jump = mc.options.keyJump.isDown();
        if (jump && !prevJump && !p.onGround() && !p.isFallFlying()) {
            int i = com.pvpsalt.client.util.ItemUtil.findHotbar(s -> com.pvpsalt.client.util.ItemUtil.path(s).equals("elytra"));
            if (i >= 0) com.pvpsalt.client.util.ItemUtil.select(i);
        }
        prevJump = jump;
    }
}
