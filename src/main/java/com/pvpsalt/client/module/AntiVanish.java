package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.VanishScan;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.GameType;

/**
 * Finds players who are vanished: names the server still tab-completes for "/msg" but that are missing from the
 * tab list, invisible players near you, and spectators in the tab list. No client can promise to beat every
 * vanish plugin - a plugin that also filters command completions and sends no entity data is invisible to this.
 */
public class AntiVanish extends HudModule {
    private final Setting.Bool chat = add(new Setting.Bool("Chat alerts", true));
    private final Setting.Bool tabComplete = add(new Setting.Bool("Check /msg tab-complete", true));
    private final Setting.Bool invisible = add(new Setting.Bool("Check invisible players", true));
    private final Setting.Bool spectators = add(new Setting.Bool("Check spectators in tab", true));
    private Map<String, String> flagged = new LinkedHashMap<>();
    private final Set<String> alerted = new HashSet<>();
    private int timer, reqTimer;

    public AntiVanish() {
        super("Anti Vanish", "Marks vanished players (tab-complete leak, invisible, spectator).", Category.LIVE, 6, 215);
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
        if (tabComplete.value && ++reqTimer >= 100) { reqTimer = 0; VanishScan.request(); }
        if (++timer < 10) return;
        timer = 0;
        String self = mc.player.getName().getString();
        Map<String, String> now = new LinkedHashMap<>();

        Set<String> inTab = new HashSet<>();
        for (PlayerInfo info : mc.getConnection().getOnlinePlayers()) inTab.add(nameOf(info.getProfile()));

        if (tabComplete.value) {
            for (String n : VanishScan.latest()) {
                if (n.startsWith("@") || n.equals(self) || !n.matches("[A-Za-z0-9_.]{1,20}")) continue;
                if (!inTab.contains(n)) now.put(n, "vanished (tab-complete)");
            }
        }
        if (invisible.value) {
            for (var p : mc.level.players()) {
                if (p == mc.player) continue;
                if (p.isInvisible()) now.putIfAbsent(p.getName().getString(), "invisible");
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
                mc.player.displayClientMessage(Component.literal("[Anti Vanish] " + e.getKey() + " is VANISHED (" + e.getValue() + ")"), false);
            }
        }
        alerted.retainAll(now.keySet());
        flagged = now;
    }

    @Override
    protected void draw(net.minecraft.client.gui.GuiGraphics g, int x, int y) {
        int yy = y;
        yy += line(g, "Anti Vanish: " + (flagged.isEmpty() ? "none found" : flagged.size() + " vanished"), x, yy);
        for (var e : flagged.entrySet()) yy += line(g, e.getKey() + " - " + e.getValue(), x, yy);
    }
}
