package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import net.minecraft.client.gui.GuiGraphics;

public class JumpReset extends HudModule {
    private final Setting.Bool chat = add(new Setting.Bool("Chat message", false));
    private boolean prevOnGround;
    private long flashUntil;

    public JumpReset() { super("Jump Reset", "Notifies you when you land a jump reset.", Category.COMBAT, 200, 110); }

    @Override
    public void onTick() {
        var p = mc.player;
        if (p == null) return;
        boolean jumped = prevOnGround && !p.onGround() && p.getDeltaMovement().y > 0;
        if (p.hurtTime > 0 && jumped) {
            flashUntil = System.currentTimeMillis() + 1200;
            if (chat.value) p.displayClientMessage(net.minecraft.network.chat.Component.literal("Jump reset!"), true);
        }
        prevOnGround = p.onGround();
    }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        if (System.currentTimeMillis() < flashUntil) line(g, "Jump Reset!", x, y);
    }
}
