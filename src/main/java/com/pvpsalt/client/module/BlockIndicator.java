package com.pvpsalt.client.module;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class BlockIndicator extends HudModule {
    public BlockIndicator() { super("Block Indicator", "Info about the block you look at.", Category.HUD, 210, 30); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        if (mc.level == null || !(mc.hitResult instanceof BlockHitResult bhr) || bhr.getType() != HitResult.Type.BLOCK) return;
        var pos = bhr.getBlockPos();
        String name = mc.level.getBlockState(pos).getBlock().getName().getString();
        int yy = y;
        yy += line(g, "Block: " + name, x, yy);
        line(g, pos.getX() + " " + pos.getY() + " " + pos.getZ(), x, yy);
    }
}
