package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.ItemUtil;

/** Key: swap between end crystals and an alternate item (obsidian by default). */
public class CrystalSwap extends Module {
    private final Setting.Mode alt = add(new Setting.Mode("Alternate item", 0, "Obsidian", "Sword", "Respawn Anchor", "Glowstone"));

    public CrystalSwap() { super("Crystal Swap", "Key swaps end crystal <-> obsidian/sword/anchor.", Category.COMBAT); }

    @Override
    public void onKey() {
        if (mc.player == null || mc.screen != null) return;
        int crystal = ItemUtil.findHotbar(s -> ItemUtil.path(s).equals("end_crystal"));
        int other = ItemUtil.findHotbar(s -> {
            String id = ItemUtil.path(s);
            return switch (alt.get()) {
                case "Sword" -> id.endsWith("_sword");
                case "Respawn Anchor" -> id.equals("respawn_anchor");
                case "Glowstone" -> id.equals("glowstone");
                default -> id.equals("obsidian");
            };
        });
        int cur = ItemUtil.selected();
        if (cur == crystal && other >= 0) ItemUtil.select(other);
        else if (crystal >= 0) ItemUtil.select(crystal);
    }
}
