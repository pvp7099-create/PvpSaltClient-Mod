package com.pvpsalt.client.util;

import com.mojang.brigadier.suggestion.Suggestion;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundCommandSuggestionPacket;

/**
 * Asks the server which player names "/msg " would tab-complete, to compare against the tab list.
 * Many vanish plugins hide a player from the tab list but forget the command completions.
 */
public final class VanishScan {
    public static final int REQ = 0x5A17;
    private static volatile Set<String> latest = new HashSet<>();

    private VanishScan() {}

    public static void request() {
        var c = Minecraft.getInstance().getConnection();
        if (c != null) c.send(new ServerboundCommandSuggestionPacket(REQ, "/msg "));
    }

    public static void onSuggestions(int id, Suggestions s) {
        if (id != REQ) return;
        Set<String> names = new HashSet<>();
        for (Suggestion sg : s.getList()) names.add(sg.getText());
        latest = names;
    }

    public static Set<String> latest() { return latest; }
}
