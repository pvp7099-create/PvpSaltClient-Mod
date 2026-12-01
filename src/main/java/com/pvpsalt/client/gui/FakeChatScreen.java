package com.pvpsalt.client.gui;

import com.pvpsalt.client.module.FakeChat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/** Input line for the fake chat: Enter puts the message into your local chat only. */
public class FakeChatScreen extends Screen {
    private final FakeChat module;
    private String buf = "";

    public FakeChatScreen(FakeChat module) {
        super(Component.literal("Fake chat"));
        this.module = module;
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        g.fill(2, height - 14, width - 2, height - 2, 0x90000000);
        boolean blink = (System.currentTimeMillis() / 500) % 2 == 0;
        g.drawString(font, "> " + buf + (blink ? "_" : ""), 4, height - 12, 0xFFFFFFFF, false);
        g.drawString(font, "Fake chat - only you see this. Enter = send, Esc = close.", 4, height - 26, 0xFFFFD34D, true);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == 257 || key == 335) {
            if (!buf.isBlank()) {
                minecraft.gui.getChat().addMessage(Component.literal(module.format(buf)));
            }
            onClose();
            return true;
        }
        if (key == 259 && !buf.isEmpty()) { buf = buf.substring(0, buf.length() - 1); return true; }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (!Character.isISOControl(event.codepoint()) && buf.length() < 200) {
            buf += new String(Character.toChars(event.codepoint()));
            return true;
        }
        return false;
    }
}
