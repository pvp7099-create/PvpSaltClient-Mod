package com.pvpsalt.client.gui;

import com.pvpsalt.client.PvpSaltClient;
import com.pvpsalt.client.module.ModuleManager;
import com.pvpsalt.client.module.MusicModule;
import com.pvpsalt.client.util.MusicPlayer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Song browser (opened with U): search, favorites, double-click to play, transport controls and volume. */
public class SoundboardScreen extends Screen {
    private static final int BG = 0xF00C0C12, PANEL = 0xFF14141C, CARD = 0xFF1B1B25, HOVER = 0xFF242431,
        TEXT = 0xFFECECF1, DIM = 0xFF80808F, ACCENT = 0xFF7C5CFF, GREEN = 0xFF3FD068, GOLD = 0xFFFFD34D;
    private static final int ROWH = 26, GAP = 3, BARH = 84;

    private String search = "";
    private boolean searchFocus, favOnly, draggingVol;
    private double scroll;
    private Path selected;
    private int px, py, W, H;

    public SoundboardScreen() { super(Component.literal("Soundboard")); }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    protected void init() { calc(); MusicPlayer.refresh(); }

    private void calc() {
        W = Math.min(580, width - 16);
        H = Math.min(370, height - 16);
        px = (width - W) / 2;
        py = (height - H) / 2;
    }

    private int listTop() { return py + 74; }
    private int listH() { return py + H - BARH - 8 - listTop(); }

    private List<Path> list() {
        List<Path> out = new ArrayList<>();
        for (Path p : MusicPlayer.songs()) {
            if (favOnly && !MusicPlayer.isFav(p)) continue;
            if (!search.isEmpty() && !MusicPlayer.relName(p).toLowerCase().contains(search.toLowerCase())) continue;
            out.add(p);
        }
        return out;
    }

    private void clampScroll(int n) {
        scroll = Math.max(0, Math.min(scroll, Math.max(0, n * (ROWH + GAP) - listH())));
    }

    private MusicModule music() { return PvpSaltClient.modules.get(MusicModule.class); }

    // volume slider geometry
    private int volX() { return px + W - 190; }
    private int volY() { return py + H - 28; }
    private static final int VOLW = 170;

    // ---- render -------------------------------------------------------------
    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        calc();
        g.fill(0, 0, width, height, 0xA0000000);
        Ui.rr(g, px, py, W, H, 8, BG);

        g.drawString(font, Component.literal("Soundboard").withStyle(ChatFormatting.BOLD), px + 16, py + 12, TEXT, false);
        g.drawString(font, font.plainSubstrByWidth(MusicPlayer.dir().toString(), W - 40, true), px + 16, py + 24, DIM, false);

        // search + tabs
        Ui.rr(g, px + 14, py + 40, W - 150, 24, 6, CARD);
        if (searchFocus) g.fill(px + 18, py + 63, px + W - 140, py + 64, ACCENT);
        boolean blink = (System.currentTimeMillis() / 500) % 2 == 0;
        String sh = search.isEmpty() && !searchFocus ? "Search sounds..." : search + (searchFocus && blink ? "_" : "");
        g.drawString(font, font.plainSubstrByWidth(sh, W - 170), px + 22, py + 48, search.isEmpty() ? DIM : TEXT, false);
        tab(g, px + W - 128, py + 42, 40, "All", !favOnly, mx, my);
        tab(g, px + W - 84, py + 42, 70, "Favorites", favOnly, mx, my);

        // list
        List<Path> songs = list();
        clampScroll(songs.size());
        int top = listTop(), lh = listH();
        g.enableScissor(px + 14, top, px + W - 14, top + lh);
        for (int i = 0; i < songs.size(); i++) {
            int sy = top + i * (ROWH + GAP) - (int) scroll;
            if (sy + ROWH < top || sy > top + lh) continue;
            drawRow(g, songs.get(i), sy, mx, my, top, lh);
        }
        g.disableScissor();
        if (songs.isEmpty()) {
            g.drawString(font, "No sounds found. Put .mp3 / .wav files in the folder above (subfolders work).", px + 18, top + 8, DIM, false);
            g.drawString(font, "Add a .lrc file with the same name to show lyrics.", px + 18, top + 22, DIM, false);
        }

        drawBar(g, mx, my);
    }

    private void tab(GuiGraphics g, int x, int y, int w, String label, boolean on, int mx, int my) {
        boolean hov = Ui.in(mx, my, x, y, w, 20);
        Ui.rr(g, x, y, w, 20, 5, on ? 0xFF2B2450 : (hov ? HOVER : CARD));
        g.drawString(font, label, x + (w - font.width(label)) / 2, y + 6, on ? TEXT : DIM, false);
    }

    private void drawRow(GuiGraphics g, Path p, int sy, int mx, int my, int top, int lh) {
        int x = px + 14, w = W - 28;
        boolean hov = Ui.in(mx, my, x, sy, w, ROWH) && my >= top && my <= top + lh;
        boolean playing = p.equals(MusicPlayer.current());
        boolean sel = p.equals(selected);
        Ui.rr(g, x, sy, w, ROWH, 5, hov ? HOVER : CARD);
        if (playing) g.fill(x, sy + 5, x + 2, sy + ROWH - 5, GREEN);
        else if (sel) g.fill(x, sy + 5, x + 2, sy + ROWH - 5, ACCENT);
        g.drawString(font, "*", x + 10, sy + 9, MusicPlayer.isFav(p) ? GOLD : 0xFF3A3A48, false);
        g.drawString(font, font.plainSubstrByWidth(MusicPlayer.relName(p), w - 120), x + 26, sy + 9, playing ? GREEN : TEXT, false);
        String r = playing ? (MusicPlayer.isPaused() ? "Paused" : "Playing") : "Play";
        g.drawString(font, r, x + w - 12 - font.width(r), sy + 9, playing ? GREEN : DIM, false);
    }

    private void drawBar(GuiGraphics g, int mx, int my) {
        int x = px + 14, y = py + H - BARH, w = W - 28;
        Ui.rr(g, x, y, w, BARH - 10, 6, PANEL);
        String title = MusicPlayer.current() == null ? "Nothing playing" : MusicPlayer.title();
        g.drawString(font, font.plainSubstrByWidth(title, w - 90), x + 12, y + 10, MusicPlayer.current() == null ? DIM : TEXT, false);
        long s = MusicPlayer.elapsedMs() / 1000;
        String t = (s / 60) + ":" + String.format("%02d", s % 60);
        g.drawString(font, t, x + w - 12 - font.width(t), y + 10, DIM, false);
        String line = MusicPlayer.current() == null ? null : MusicPlayer.lyricLine();
        if (line != null) g.drawString(font, font.plainSubstrByWidth(line, w - 24), x + 12, y + 22, ACCENT, false);

        MusicModule m = music();
        int by = y + 38;
        btn(g, x + 12, by, 56, 20, MusicPlayer.isPaused() ? "Resume" : "Pause", ACCENT, mx, my);
        btn(g, x + 72, by, 44, 20, "Stop", CARD + 0x101010, mx, my);
        btn(g, x + 120, by, 44, 20, "Next", CARD + 0x101010, mx, my);
        btn(g, x + 168, by, 60, 20, "Loop " + (m != null && m.loop() ? "on" : "off"), m != null && m.loop() ? 0xFF2B2450 : CARD + 0x101010, mx, my);
        btn(g, x + 232, by, 74, 20, "Shuffle " + (m != null && m.shuffle() ? "on" : "off"), m != null && m.shuffle() ? 0xFF2B2450 : CARD + 0x101010, mx, my);

        g.drawString(font, "Vol", volX() - 22, volY() + 3, DIM, false);
        Ui.rr(g, volX(), volY(), VOLW, 12, 5, CARD);
        int vol = m == null ? 50 : m.volume();
        Ui.rr(g, volX(), volY(), Math.max(8, VOLW * vol / 100), 12, 5, ACCENT);
        String v = vol + "%";
        g.drawString(font, v, volX() + VOLW / 2 - font.width(v) / 2, volY() + 2, TEXT, false);
    }

    private void btn(GuiGraphics g, int x, int y, int w, int h, String label, int color, int mx, int my) {
        boolean hov = Ui.in(mx, my, x, y, w, h);
        Ui.rr(g, x, y, w, h, 5, hov ? (color | 0xFF000000) + 0x101010 : color);
        g.drawString(font, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2, TEXT, false);
    }

    // ---- input --------------------------------------------------------------
    private void setVolume(double mx) {
        MusicModule m = music();
        if (m == null) return;
        double t = Math.max(0, Math.min(1, (mx - volX()) / VOLW));
        m.volumeSetting().set(Math.round(t * 100));
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        calc();
        double mx = event.x(), my = event.y();
        searchFocus = false;
        if (event.button() != 0) return true;

        if (Ui.in(mx, my, px + 14, py + 40, W - 150, 24)) { searchFocus = true; return true; }
        if (Ui.in(mx, my, px + W - 128, py + 42, 40, 20)) { favOnly = false; scroll = 0; return true; }
        if (Ui.in(mx, my, px + W - 84, py + 42, 70, 20)) { favOnly = true; scroll = 0; return true; }

        int x = px + 14, y = py + H - BARH, by = y + 38;
        MusicModule m = music();
        if (Ui.in(mx, my, x + 12, by, 56, 20)) { MusicPlayer.togglePause(); return true; }
        if (Ui.in(mx, my, x + 72, by, 44, 20)) { MusicPlayer.stop(); return true; }
        if (Ui.in(mx, my, x + 120, by, 44, 20)) { MusicPlayer.next(); return true; }
        if (Ui.in(mx, my, x + 168, by, 60, 20)) { if (m != null) m.toggleLoop(); return true; }
        if (Ui.in(mx, my, x + 232, by, 74, 20)) { if (m != null) m.toggleShuffle(); return true; }
        if (Ui.in(mx, my, volX() - 4, volY() - 4, VOLW + 8, 20)) { draggingVol = true; setVolume(mx); return true; }

        int top = listTop();
        if (Ui.in(mx, my, px + 14, top, W - 28, listH())) {
            List<Path> songs = list();
            for (int i = 0; i < songs.size(); i++) {
                int sy = top + i * (ROWH + GAP) - (int) scroll;
                if (!Ui.in(mx, my, px + 14, sy, W - 28, ROWH)) continue;
                Path p = songs.get(i);
                if (mx < px + 14 + 26) MusicPlayer.toggleFav(p);
                else if (doubleClick || mx > px + W - 14 - 70) MusicPlayer.play(p);
                else selected = p;
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (draggingVol) { setVolume(event.x()); return true; }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        draggingVol = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scroll -= sy * 24;
        clampScroll(list().size());
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (searchFocus) {
            if (key == 259 && !search.isEmpty()) { search = search.substring(0, search.length() - 1); scroll = 0; }
            else if (key == 256) searchFocus = false;
            return true;
        }
        if (key == 85) { onClose(); return true; } // U closes
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (searchFocus && search.length() < 24 && !Character.isISOControl(event.codepoint())) {
            search += new String(Character.toChars(event.codepoint()));
            scroll = 0;
            return true;
        }
        return super.charTyped(event);
    }
}
