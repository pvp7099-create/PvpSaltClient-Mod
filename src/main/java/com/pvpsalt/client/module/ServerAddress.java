package com.pvpsalt.client.module;

import com.pvpsalt.client.gui.AddressStyleScreen;
import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.Gfx;
import java.awt.Color;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/** Shows the server address with your size, color, opacity, effect and text style. */
public class ServerAddress extends HudModule {
    public static final String[] STYLES = {"Classic", "Bold", "Italic", "Underline", "Outline", "Retro", "Neon", "Gradient"};

    private final Setting.Num size = add(new Setting.Num("Size", 2, 1, 8, 1));
    private final Setting.Num opacity = add(new Setting.Num("Opacity %", 100, 10, 100, 1));
    private final Setting.Num red = add(new Setting.Num("Color: Red", 120, 0, 255, 1));
    private final Setting.Num green = add(new Setting.Num("Color: Green", 200, 0, 255, 1));
    private final Setting.Num blue = add(new Setting.Num("Color: Blue", 255, 0, 255, 1));
    private final Setting.Mode style = add(new Setting.Mode("Text style", 0, STYLES));
    private final Setting.Mode effect = add(new Setting.Mode("Effect", 0, "None", "Rainbow", "Pulse", "Wave", "Glow"));
    private final Setting.Bool shadow = add(new Setting.Bool("Shadow", true));
    private final Setting.Bool background = add(new Setting.Bool("Background", false));
    private final Setting.Text custom = add(new Setting.Text("Custom text (empty = real address)", ""));

    public ServerAddress() {
        super("Server Address", "Server address with custom size, color, opacity, style and effects.", Category.LIVE, 6, 190);
        add(new Setting.Button("Open style gallery", () -> {
            Minecraft m = Minecraft.getInstance();
            m.setScreen(new AddressStyleScreen(m.screen));
        }));
    }

    public String text() {
        return custom.value.isBlank() ? (mc.getCurrentServer() == null ? "Singleplayer" : mc.getCurrentServer().ip) : custom.value;
    }

    public int rgb() { return (red.i() << 16) | (green.i() << 8) | blue.i(); }
    public String styleName() { return style.get(); }
    public void setStyle(String name) { for (int i = 0; i < STYLES.length; i++) if (STYLES[i].equals(name)) style.index = i; }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        String text = text();
        if (background.value) {
            float s = size.i();
            int w = (int) (mc.font.width(text) * s);
            g.fill(x - 3, y - 3, x + w + 3, y + (int) (10 * s) + 3, Math.max(5, opacity.i() * 255 / 200) << 24);
        }
        drawText(g, text, x, y, size.i(), style.get(), effect.get(), rgb(), Math.max(5, opacity.i() * 255 / 100), shadow.value);
    }

    /** Draws text in one of the styles; also used by the style gallery. */
    public static void drawText(GuiGraphics g, String text, float x, float y, float scale, String style, String fx,
                                int rgbBase, int alphaBase, boolean shadow) {
        Minecraft mc = Minecraft.getInstance();
        var font = mc.font;
        long t = System.currentTimeMillis();
        int n = Math.max(1, text.length());
        Gfx.pushScale(g, scale);
        float cx = x / scale, sy = y / scale;
        for (int i = 0; i < text.length(); i++) {
            String ch = String.valueOf(text.charAt(i));
            Component comp = switch (style) {
                case "Bold" -> Component.literal(ch).withStyle(ChatFormatting.BOLD);
                case "Italic" -> Component.literal(ch).withStyle(ChatFormatting.ITALIC);
                case "Underline" -> Component.literal(ch).withStyle(ChatFormatting.UNDERLINE);
                default -> Component.literal(ch);
            };
            int cw = font.width(comp);
            int rgb = rgbBase, a = alphaBase;
            float oy = 0;
            switch (fx) {
                case "Rainbow" -> rgb = Color.HSBtoRGB(((t / 20 + i * 12) % 360) / 360f, 0.75f, 1f) & 0xFFFFFF;
                case "Pulse" -> a = (int) Math.max(5, alphaBase * (0.55 + 0.45 * Math.sin(t / 300.0)));
                case "Wave" -> oy = (float) (Math.sin(t / 200.0 + i * 0.6) * 2);
                default -> { }
            }
            int px = (int) cx, py = (int) (sy + oy);
            boolean glow = fx.equals("Glow") || style.equals("Neon");
            if (style.equals("Gradient")) {
                float f = i / (float) Math.max(1, n - 1);
                int r0 = (rgbBase >> 16) & 255, g0 = (rgbBase >> 8) & 255, b0 = rgbBase & 255;
                int r1 = 255 - r0, g1 = 255 - g0, b1 = 255 - b0;
                rgb = ((int) (r0 + (r1 - r0) * f) << 16) | ((int) (g0 + (g1 - g0) * f) << 8) | (int) (b0 + (b1 - b0) * f);
            }
            if (glow) {
                int ga = Math.max(5, a / (style.equals("Neon") ? 4 : 3));
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        if (dx != 0 || dy != 0) g.drawString(font, comp, px + dx, py + dy, (ga << 24) | rgb, false);
                    }
                }
            }
            switch (style) {
                case "Outline" -> {
                    int oa = Math.max(5, a);
                    g.drawString(font, comp, px - 1, py, oa << 24, false);
                    g.drawString(font, comp, px + 1, py, oa << 24, false);
                    g.drawString(font, comp, px, py - 1, oa << 24, false);
                    g.drawString(font, comp, px, py + 1, oa << 24, false);
                    g.drawString(font, comp, px, py, (a << 24) | rgb, false);
                }
                case "Retro" -> {
                    int dark = (((rgb >> 16) & 255) / 3 << 16) | (((rgb >> 8) & 255) / 3 << 8) | ((rgb & 255) / 3);
                    g.drawString(font, comp, px + 2, py + 2, (a << 24) | dark, false);
                    g.drawString(font, comp, px, py, (a << 24) | rgb, false);
                }
                case "Neon" -> {
                    int bright = 0xFFFFFF & (rgb | 0x404040);
                    g.drawString(font, comp, px, py, (a << 24) | bright, false);
                }
                default -> g.drawString(font, comp, px, py, (a << 24) | rgb, shadow);
            }
            cx += cw;
        }
        Gfx.pop(g);
    }
}
