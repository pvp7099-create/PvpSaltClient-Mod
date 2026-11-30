package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameType;

/**
 * Flags players who give themselves away while vanished: invisible players near you, and players in spectator
 * mode in the tab list. A vanish plugin that hides a player completely at packet level cannot be detected.
 */
public class AntiVanish extends HudModule {
    private final Setting.Bool chat = add(new Setting.Bool("Chat alerts", true));
    private final Setting.Bool invisible = add(new Setting.Bool("Check invisible players", true));
    private final Setting.Bool spectators = add(new Setting.Bool("Check spectators in tab", true));
    private Map<String, String> flagged = new LinkedHashMap<>();
    private final Set<String> alerted = new HashSet<>();
    private int timer;

    public AntiVanish() {
        super("Anti Vanish", "Flags invisible / spectator players (staff in vanish).", Category.LIVE, 6, 215);
        this.enabled = false;
    }

    private static String nameOf(Object profile) {
        try { return (String) profile.getClass().getMethod("name").invoke(profile); }
        catch (Exception e1) {
            try { return (String) profile.getClass().getMethod("getName").invoke(profile); }
            catch (Exception e2) { return "?"; }
        }
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.level == null || mc.getConnection() == null) return;
        if (++timer < 10) return;
        timer = 0;
        String self = mc.player.getName().getString();
        Map<String, String> now = new LinkedHashMap<>();
        if (invisible.value) {
            for (var p : mc.level.players()) {
                if (p == mc.player) continue;
                if (p.isInvisible()) now.put(p.getName().getString(), "invisible");
            }
        }
        if (spectators.value) {
            for (PlayerInfo info : mc.getConnection().getOnlinePlayers()) {
                if (info.getGameMode() != GameType.SPECTATOR) continue;
                String n = nameOf(info.getProfile());
                if (!n.equals(self)) now.putIfAbsent(n, "spectator in tab");
            }
        }
        for (var e : now.entrySet()) {
            if (alerted.add(e.getKey()) && chat.value) {
                mc.player.displayClientMessage(Component.literal("[Anti Vanish] " + e.getKey() + " (" + e.getValue() + ")"), false);
            }
        }
        alerted.retainAll(now.keySet());
        flagged = now;
    }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        int yy = y;
        yy += line(g, "Anti Vanish: " + (flagged.isEmpty() ? "none found" : flagged.size() + " flagged"), x, yy);
        for (var e : flagged.entrySet()) yy += line(g, e.getKey() + " - " + e.getValue(), x, yy);
    }
}
