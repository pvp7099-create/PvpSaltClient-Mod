package com.pvpsalt.client.module;

import com.pvpsalt.client.PvpSaltClient;
import com.pvpsalt.client.setting.Setting;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

/**
 * Shows a fake name instead of your real one in chat and system messages on YOUR screen.
 * Other players still see your real name - a client mod cannot change that.
 */
public class NickHider extends Module {
    private final Setting.Text fake = add(new Setting.Text("Fake name (click to type)", "Player"));

    public NickHider() { super("Nick Hider", "Shows a fake name instead of yours in chat on your screen.", Category.LIVE); }

    /** Returns true to let the original message through, false when it was replaced. */
    public static boolean intercept(Component msg, boolean overlay) {
        if (PvpSaltClient.modules == null) return true;
        NickHider m = PvpSaltClient.modules.get(NickHider.class);
        Minecraft mc = Minecraft.getInstance();
        if (m == null || !m.enabled || mc.player == null) return true;
        String real = mc.player.getName().getString();
        String fakeName = m.fake.value;
        if (real.isEmpty() || fakeName.isEmpty() || !msg.getString().contains(real)) return true;

        MutableComponent out = Component.empty();
        msg.<Boolean>visit((style, text) -> {
            out.append(Component.literal(text.replace(real, fakeName)).withStyle(style));
            return Optional.empty();
        }, Style.EMPTY);
        if (overlay) mc.gui.setOverlayMessage(out, false);
        else mc.gui.getChat().addMessage(out);
        return false;
    }
}
