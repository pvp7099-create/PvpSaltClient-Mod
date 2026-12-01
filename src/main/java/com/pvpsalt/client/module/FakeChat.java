package com.pvpsalt.client.module;

import com.pvpsalt.client.gui.FakeChatScreen;
import com.pvpsalt.client.setting.Setting;

/** A chat that only you can see: press the key, type, and the message appears in your own chat window. */
public class FakeChat extends Module {
    private final Setting.Text name = add(new Setting.Text("Name (click to type)", "Player"));
    private final Setting.Mode format = add(new Setting.Mode("Format", 0, "<name> message", "name: message", "[name] message"));

    public FakeChat() {
        super("Fake Chat", "Key opens a chat that only you see (not sent to the server).", Category.LIVE);
    }

    public String format(String message) {
        String n = name.value;
        return switch (format.get()) {
            case "name: message" -> n + ": " + message;
            case "[name] message" -> "[" + n + "] " + message;
            default -> "<" + n + "> " + message;
        };
    }

    @Override
    public void onKey() {
        if (mc.player != null && mc.screen == null) mc.setScreen(new FakeChatScreen(this));
    }
}
