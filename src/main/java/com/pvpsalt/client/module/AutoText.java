package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;

/** Press the module's key to send a chat message or command. Edit the text in config/pvpsaltclient.json. */
public class AutoText extends Module {
    private final Setting.Text message;

    public AutoText(int n, String def) {
        super("Auto Text " + n, "Key sends a chat message or /command.", Category.UTILITY);
        message = add(new Setting.Text("Message", def));
    }

    @Override
    public void onKey() {
        if (mc.player == null || message.value.isBlank()) return;
        String m = message.value;
        if (m.startsWith("/")) mc.player.connection.sendCommand(m.substring(1));
        else mc.player.connection.sendChat(m);
    }
}
