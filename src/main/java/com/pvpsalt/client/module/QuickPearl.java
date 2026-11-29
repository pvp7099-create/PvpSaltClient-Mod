package com.pvpsalt.client.module;

import com.pvpsalt.client.util.ItemUtil;
import net.minecraft.world.InteractionHand;

/** Key: throws an ender pearl from your hotbar and switches straight back. */
public class QuickPearl extends Module {
    public QuickPearl() { super("Quick Pearl", "Key throws a pearl and swaps back.", Category.COMBAT); }

    @Override
    public void onKey() {
        if (mc.player == null || mc.gameMode == null || mc.screen != null) return;
        int pearl = ItemUtil.findHotbar(s -> ItemUtil.path(s).equals("ender_pearl"));
        if (pearl < 0) return;
        int prev = ItemUtil.selected();
        ItemUtil.select(pearl);
        mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
        ItemUtil.select(prev);
    }
}
