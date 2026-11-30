package com.pvpsalt.client.module;

import com.pvpsalt.client.PvpSaltClient;
import com.pvpsalt.client.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * Replaces your real name with a fake one in messages shown on YOUR screen (good for streaming/recording).
 * Other players still see your real name - a client mod cannot change that.
 */
public class NickHider extends Module {
    private final Setting.Text fake = add(new Setting.Text("Fake name", "Player"));

    public NickHider() { super("Nick Hider", "Shows a fake name instead of yours in messages on your screen.", Category.LIVE); }

    public static Component modify(Component msg) {
        if (PvpSaltClient.modules == null) return msg;
        NickHider m = PvpSaltClient.modules.get(NickHider.class);
        Minecraft mc = Minecraft.getInstance();
        if (m == null || !m.enabled || mc.player == null) return msg;
        String real = mc.player.getName().getString();
        String s = msg.getString();
        if (real.isEmpty() || !s.contains(real)) return msg;
        return Component.literal(s.replace(real, m.fake.value));
    }
}
