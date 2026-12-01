
package com.pvpsalt.client.util;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.game.ServerboundCommandSuggestionPacket;
import net.minecraft.network.protocol.game.ClientboundCommandSuggestionsPacket;

public final class VanishScan {

    public static final int REQ = 0x5A17;

    private static volatile Set<String> latest = new HashSet<>();

    private VanishScan() {}

    public static void request() {
        var c = Minecraft.getInstance().getConnection();

        if (c != null) {
            c.send(new ServerboundCommandSuggestionPacket(REQ, "/msg "));
        }
    }

    public static void onSuggestions(
            int id,
            List<ClientboundCommandSuggestionsPacket.Entry> suggestions
    ) {
        if (id != REQ) return;

        Set<String> names = new HashSet<>();

        for (ClientboundCommandSuggestionsPacket.Entry entry : suggestions) {
            names.add(entry.text());
        }

        latest = names;
    }

    public static Set<String> latest() {
        return latest;
    }
}

