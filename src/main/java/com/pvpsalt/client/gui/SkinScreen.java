package com.pvpsalt.client.gui;

import com.pvpsalt.client.util.Downloader;
import com.pvpsalt.client.util.SkinStore;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Skin picker: cards with the head of each skin PNG; click one to use it. Download a skin from a direct PNG link. */
public class SkinScreen extends Screen {
    private static final int BG = 0xF00C0C12, CARD = 0xFF1B1B25, HOVER = 0xFF242431, TEXT = 0xFFECECF1, DIM = 0xFF80808F,
        GREEN = 0xFF3FD068, ACCENT = 0xFF7C5CFF;
    private static final int CW = 92, CH = 96, GAP = 8;
    private static final Map<String, int[]> HEADS = new HashMap<>();

    private final Screen parent;
    private String url = "";
    private boolean urlFocus;
    private double scroll;
    private int px, py, W, H;

    public SkinScreen(Screen parent) {
        super(Component.literal("Skins"));
        this.parent = parent;
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() { minecraft.setScreen(parent); }

    private void calc() {
        W = Math.min(580, width - 16);
        H = Math.min(360, height - 16);
        px = (width - W) / 2;
        py = (height - H) / 2;
    }

    private int cols() { return Math.max(1, (W - 28 + GAP) / (CW + GAP)); }
    private int gridTop() { return py + 88; }
    private int gridH() { return py + H - 12 - gridTop(); }
    private int boxW() { return W - 28 - 130; }

    /** 8x8 head (with hat layer) as ARGB pixels, or null. */
    private static int[] head(SkinStore.Skin s) {
        return HEADS.computeIfAbsent(s.name(), k -> {
            try {
                BufferedImage img = ImageIO.read(s.file().toFile());
                if (img == null || img.getWidth() < 64 || img.getHeight() < 16) return null;
                int[] out = new int[64];
                for (int y = 0; y < 8; y++) {
                    for (int x = 0; x < 8; x++) {
                        int base = img.getRGB(8 + x, 8 + y);
                        int hat = img.getRGB(40 + x, 8 + y);
                        out[y * 8 + x] = (hat >>> 24) > 128 ? hat : base;
                    }
                }
                return out;
            } catch (Exception e) {
                return null;
            }
        });
    }

    private int[] cardPos(int i) {
        int c = cols();
        return new int[] {px + 14 + (i % c) * (CW + GAP), gridTop() + (i / c) * (CH + GAP) - (int) scroll};
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        calc();
        g.fill(0, 0, width, height, 0xA0000000);
        Ui.rr(g, px, py, W, H, 8, BG);
        g.drawString(font, Component.literal("Skin Changer").withStyle(ChatFormatting.BOLD), px + 14, py + 12, TEXT, false);
        g.drawString(font, "Only you see the skin. Put 64x64 .png skins in the folder below (e.g. from NameMC / Skindex),", px + 14, py + 26, DIM, false);
        g.drawString(font, font.plainSubstrByWidth(SkinStore.dir().toString(), W - 30, true), px + 14, py + 38, TEXT, false);

        Ui.rr(g, px + 14, py + 52, boxW(), 22, 6, CARD);
        if (urlFocus) g.fill(px + 18, py + 73, px + 10 + boxW(), py + 74, ACCENT);
        boolean blink = (System.currentTimeMillis() / 500) % 2 == 0;
        String u = url.isEmpty() && !urlFocus ? "Direct link to a skin .png" : url + (urlFocus && blink ? "_" : "");
        g.drawString(font, font.plainSubstrByWidth(u, boxW() - 14, true), px + 21, py + 59, url.isEmpty() ? DIM : TEXT, false);
        btn(g, px + 20 + boxW(), py + 52, 56, 22, "Paste", CARD + 0x101010, mx, my);
        btn(g, px + 80 + boxW(), py + 52, 64, 22, "Download", ACCENT, mx, my);
        g.drawString(font, font.plainSubstrByWidth(Downloader.status(), W - 30), px + 14, py + 78, GREEN, false);

        List<SkinStore.Skin> skins = SkinStore.skins();
        int n = skins.size() + 1;
        int total = ((n + cols() - 1) / cols()) * (CH + GAP);
        scroll = Math.max(0, Math.min(scroll, Math.max(0, total - gridH())));
        g.enableScissor(px + 8, gridTop(), px + W - 8, gridTop() + gridH());
        for (int i = 0; i < n; i++) {
            int[] p = cardPos(i);
            if (p[1] + CH < gridTop() || p[1] > gridTop() + gridH()) continue;
            String name = i == 0 ? "Default" : skins.get(i - 1).name();
            boolean act = i == 0 ? SkinStore.selected() == null : name.equals(SkinStore.selected());
            Ui.rr(g, p[0], p[1], CW, CH, 6, Ui.in(mx, my, p[0], p[1], CW, CH) ? HOVER : CARD);
            if (act) Ui.outline(g, p[0], p[1], CW, CH, GREEN);
            if (i == 0) {
                g.drawString(font, "My own", p[0] + (CW - font.width("My own")) / 2, p[1] + 30, DIM, false);
                g.drawString(font, "skin", p[0] + (CW - font.width("skin")) / 2, p[1] + 42, DIM, false);
            } else {
                int[] h = head(skins.get(i - 1));
                if (h != null) {
                    for (int y = 0; y < 8; y++) {
                        for (int x = 0; x < 8; x++) {
                            int c = h[y * 8 + x];
                            g.fill(p[0] + 18 + x * 7, p[1] + 8 + y * 7, p[0] + 18 + x * 7 + 7, p[1] + 8 + y * 7 + 7, c | 0xFF000000);
                        }
                    }
                }
            }
            g.drawString(font, font.plainSubstrByWidth(name, CW - 10), p[0] + 5, p[1] + CH - 14, act ? GREEN : TEXT, false);
        }
        g.disableScissor();
    }

    private void btn(GuiGraphics g, int x, int y, int w, int h, String label, int color, int mx, int my) {
        boolean hov = Ui.in(mx, my, x, y, w, h);
        Ui.rr(g, x, y, w, h, 5, hov ? (color | 0xFF000000) + 0x101010 : color);
        g.drawString(font, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2, TEXT, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        calc();
        double mx = event.x(), my = event.y();
        urlFocus = false;
        if (event.button() != 0) return true;
        if (Ui.in(mx, my, px + 14, py + 52, boxW(), 22)) { urlFocus = true; return true; }
        if (Ui.in(mx, my, px + 20 + boxW(), py + 52, 56, 22)) { url = Minecraft.getInstance().keyboardHandler.getClipboard().trim(); return true; }
        if (Ui.in(mx, my, px + 80 + boxW(), py + 52, 64, 22)) { Downloader.downloadSkin(url); return true; }
        if (Ui.in(mx, my, px + 8, gridTop(), W - 16, gridH())) {
            List<SkinStore.Skin> skins = SkinStore.skins();
            for (int i = 0; i <= skins.size(); i++) {
                int[] p = cardPos(i);
                if (Ui.in(mx, my, p[0], p[1], CW, CH)) {
                    SkinStore.select(i == 0 ? null : skins.get(i - 1).name());
                    return true;
                }
            }
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scroll -= sy * 24;
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (urlFocus) {
            if (key == 259 && !url.isEmpty()) url = url.substring(0, url.length() - 1);
            else if (key == 256) urlFocus = false;
            else if (key == 257 || key == 335) Downloader.downloadSkin(url);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (urlFocus && url.length() < 300 && !Character.isISOControl(event.codepoint())) {
            url += new String(Character.toChars(event.codepoint()));
            return true;
        }
        return super.charTyped(event);
    }
}
