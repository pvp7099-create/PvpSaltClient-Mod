package com.pvpsalt.client.gui;

import com.pvpsalt.client.PvpSaltClient;
import com.pvpsalt.client.module.ServerAddress;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Gallery of text styles for the Server Address: click a card to use that style. */
public class AddressStyleScreen extends Screen {
    private static final int BG = 0xF00C0C12, CARD = 0xFF1B1B25, HOVER = 0xFF242431, TEXT = 0xFFECECF1, DIM = 0xFF80808F;
    private final Screen parent;
    private int px, py, W, H;

    public AddressStyleScreen(Screen parent) {
        super(Component.literal("Server address styles"));
        this.parent = parent;
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    private void calc() {
        W = Math.min(520, width - 16);
        H = Math.min(300, height - 16);
        px = (width - W) / 2;
        py = (height - H) / 2;
    }

    private int cardW() { return (W - 14 * 3 - 12) / 2; }

    private int[] pos(int i) { return new int[] {px + 14 + (i % 2) * (cardW() + 14), py + 44 + (i / 2) * 58}; }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        calc();
        g.fill(0, 0, width, height, 0xA0000000);
        Ui.rr(g, px, py, W, H, 8, BG);
        g.drawString(font, Component.literal("Server address styles").withStyle(ChatFormatting.BOLD), px + 14, py + 12, TEXT, false);
        g.drawString(font, "Click a style to use it. Esc = back. Size / color / effect are in the module settings.", px + 14, py + 26, DIM, false);
        ServerAddress m = PvpSaltClient.modules.get(ServerAddress.class);
        if (m == null) return;
        String sample = m.text();
        for (int i = 0; i < ServerAddress.STYLES.length; i++) {
            int[] p = pos(i);
            String st = ServerAddress.STYLES[i];
            boolean sel = st.equals(m.styleName());
            Ui.rr(g, p[0], p[1], cardW(), 50, 6, Ui.in(mx, my, p[0], p[1], cardW(), 50) ? HOVER : CARD);
            if (sel) Ui.outline(g, p[0], p[1], cardW(), 50, 0xFF3FD068);
            g.drawString(font, st + (sel ? "  (active)" : ""), p[0] + 8, p[1] + 5, sel ? 0xFF3FD068 : DIM, false);
            g.enableScissor(p[0] + 4, p[1] + 16, p[0] + cardW() - 4, p[1] + 48);
            ServerAddress.drawText(g, sample, p[0] + 10, p[1] + 22, 1.5f, st, "None", m.rgb(), 255, true);
            g.disableScissor();
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        calc();
        ServerAddress m = PvpSaltClient.modules.get(ServerAddress.class);
        if (m == null || event.button() != 0) return true;
        for (int i = 0; i < ServerAddress.STYLES.length; i++) {
            int[] p = pos(i);
            if (Ui.in(event.x(), event.y(), p[0], p[1], cardW(), 50)) { m.setStyle(ServerAddress.STYLES[i]); return true; }
        }
        return true;
    }
}
