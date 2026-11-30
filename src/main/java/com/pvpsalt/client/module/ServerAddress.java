package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.Gfx;
import java.awt.Color;
import net.minecraft.client.gui.GuiGraphics;

/** Shows the server address with your size, color, opacity and effect. */
public class ServerAddress extends HudModule {
    private final Setting.Num size = add(new Setting.Num("Size", 2, 1, 8, 1));
    private final Setting.Num opacity = add(new Setting.Num("Opacity %", 100, 10, 100, 1));
    private final Setting.Num red = add(new Setting.Num("Color: Red", 120, 0, 255, 1));
    private final Setting.Num green = add(new Setting.Num("Color: Green", 200, 0, 255, 1));
    private final Setting.Num blue = add(new Setting.Num("Color: Blue", 255, 0, 255, 1));
    private final Setting.Mode effect = add(new Setting.Mode("Effect", 0, "None", "Rainbow", "Pulse", "Wave", "Glow"));
    private final Setting.Bool shadow = add(new Setting.Bool("Shadow", true));
    private final Setting.Bool background = add(new Setting.Bool("Background", false));
    private final Setting.Text custom = add(new Setting.Text("Custom text (empty = real address)", ""));

    public ServerAddress() { super("Server Address", "Server address with custom size, color, opacity and effects.", Category.LIVE, 6, 190); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        String text = custom.value.isBlank() ? (mc.getCurrentServer() == null ? "Singleplayer" : mc.getCurrentServer().ip) : custom.value;
        float s = size.i();
        int base = (red.i() << 16) | (green.i() << 8) | blue.i();
        int alphaBase = Math.max(5, opacity.i() * 255 / 100);
        long t = System.currentTimeMillis();
        String fx = effect.get();

        Gfx.pushScale(g, s);
        float sx = x / s, sy = y / s;
        if (background.value) {
            int w = mc.font.width(text);
            g.fill((int) sx - 2, (int) sy - 2, (int) sx + w + 2, (int) sy + 10, (Math.max(5, alphaBase / 2) << 24));
        }
        float cx = sx;
        for (int i = 0; i < text.length(); i++) {
            String ch = String.valueOf(text.charAt(i));
            int cw = mc.font.width(ch);
            int rgb = base, a = alphaBase;
            float oy = 0;
            switch (fx) {
                case "Rainbow" -> rgb = Color.HSBtoRGB(((t / 20 + i * 12) % 360) / 360f, 0.75f, 1f) & 0xFFFFFF;
                case "Pulse" -> a = (int) Math.max(5, alphaBase * (0.55 + 0.45 * Math.sin(t / 300.0)));
                case "Wave" -> oy = (float) (Math.sin(t / 200.0 + i * 0.6) * 2);
                default -> { }
            }
            if (fx.equals("Glow")) {
                int ga = Math.max(5, a / 3);
                g.drawString(mc.font, ch, (int) cx - 1, (int) sy, (ga << 24) | rgb, false);
                g.drawString(mc.font, ch, (int) cx + 1, (int) sy, (ga << 24) | rgb, false);
                g.drawString(mc.font, ch, (int) cx, (int) sy - 1, (ga << 24) | rgb, false);
                g.drawString(mc.font, ch, (int) cx, (int) sy + 1, (ga << 24) | rgb, false);
            }
            g.drawString(mc.font, ch, (int) cx, (int) (sy + oy), (a << 24) | rgb, shadow.value);
            cx += cw;
        }
        Gfx.pop(g);
    }
}
