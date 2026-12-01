package com.pvpsalt.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import com.pvpsalt.client.PvpSaltClient;
import com.pvpsalt.client.config.ConfigManager;
import com.pvpsalt.client.module.Category;
import com.pvpsalt.client.module.Module;
import com.pvpsalt.client.module.ModuleManager;
import com.pvpsalt.client.module.MusicModule;
import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.MusicPlayer;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Dark sidebar GUI: logo, feature search, page list, rounded cards, Configs / Themes / Settings pages. */
public class ClickGuiScreen extends Screen {
    private static int BG = 0xF010101A, SIDE = 0xFF0C0C13, CARD = 0xFF171720, HOVER = 0xFF1F1F2B,
        TEXT = 0xFFECECF1, DIM = 0xFF80808F, OFF = 0xFF353541, LINE = 0xFF22222E;
    private static final int SIDEW = 150, GAP = 3, SH = 20, GRIDH = 58;
    private static final int K_MODULE = 0, K_SETTING = 1, K_KEY = 2, K_CONFIG = 3, K_THEME = 4, K_OPT = 5,
        K_MCTRL = 6, K_SONG = 7, K_INFO = 8, K_GRID = 9, K_BACK = 10;
    private static final int[] MC_W = {66, 50, 50, 62};

    private enum Page {
        COMBAT("Combat", "Legit PvP tools", Category.COMBAT),
        CPVP("CpvpCrystal", "ClickCrystals-style helpers", Category.CPVP),
        LIVE("Live", "Name, FPS & server", Category.LIVE),
        HUD("HUD", "On-screen info", Category.HUD),
        VISUALS("Visuals", "Camera & rendering", Category.VISUALS),
        MISC("Misc", "Chat & helpers", Category.UTILITY),
        MUSIC("Music", "Play your songs", null),
        CONFIGS("Configs", "Save your setups", null),
        THEMES("Themes", "Pick your color", null),
        SETTINGS("Settings", "Customize your UI", null);

        final String label, sub;
        final Category cat;
        Page(String label, String sub, Category cat) { this.label = label; this.sub = sub; this.cat = cat; }
    }

    private record Row(int kind, Module m, Setting s, String name, int idx, int y, int h) {}

    private static Page page = Page.COMBAT;

    private final Set<Module> expanded = new HashSet<>();
    private String search = "", cfgText = "", status = "";
    private long statusUntil;
    private boolean searchFocus, cfgFocus;
    private double scroll;
    private Module listening;
    private Module openModule;
    private double navScroll;
    private Setting editing;
    private String editBuf = "";
    private Setting.Num dragging;
    private List<String> configs = new ArrayList<>();
    private int px, py, W, H;

    public ClickGuiScreen() { super(Component.literal("PvpSaltClient")); }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    protected void init() { calc(); refreshConfigs(); MusicPlayer.refresh(); }

    @Override
    public void removed() { commitEdit(); ConfigManager.save(); }

    private void startEdit(Setting s, String initial) { editing = s; editBuf = initial; }

    private void commitEdit() {
        if (editing == null) return;
        if (editing instanceof Setting.Text t) t.value = editBuf;
        else if (editing instanceof Setting.Num n) {
            try { n.set(Double.parseDouble(editBuf.trim())); } catch (NumberFormatException ignored) { }
        }
        editing = null;
    }

    // ---- geometry ---------------------------------------------------------
    private void palette() {
        if (Theme.index == Theme.GOLD) {
            BG = 0xF0100D09; SIDE = 0xFF0C0A07; CARD = 0xFF1A1511; HOVER = 0xFF251E17;
            TEXT = 0xFFF3E7D0; DIM = 0xFF9C8F7A; OFF = 0xFF3A3128; LINE = 0xFF2A2219;
        } else {
            BG = 0xF010101A; SIDE = 0xFF0C0C13; CARD = 0xFF171720; HOVER = 0xFF1F1F2B;
            TEXT = 0xFFECECF1; DIM = 0xFF80808F; OFF = 0xFF353541; LINE = 0xFF22222E;
        }
    }

    private int gridCols() { return cw() >= 440 ? 3 : (cw() >= 280 ? 2 : 1); }

    private int gridW() { int c = gridCols(); return (cw() - (c - 1) * 8) / c; }

    private void calc() {
        W = Math.min(620, width - 16);
        H = Math.min(400, height - 16);
        px = (width - W) / 2;
        py = (height - H) / 2;
    }

    private int accent() { return Theme.accent(); }
    private int accentDim() { return (Theme.accent() & 0x00FFFFFF) | 0x55000000; }
    private int mh() { return Theme.showDesc ? 34 : 26; }
    private int navH() { return Math.max(20, Math.min(30, (H - 90 - 56) / Page.values().length)); }
    private int cx() { return px + SIDEW + 14; }
    private int cw() { return W - SIDEW - 28; }
    private int listTop() { return page == Page.CONFIGS && search.isEmpty() ? py + 96 : py + 58; }
    private int listH() { return py + H - 12 - listTop(); }

    private void refreshConfigs() { configs = ConfigManager.listProfiles(); }
    private void say(String s) { status = s; statusUntil = System.currentTimeMillis() + 3000; }

    // ---- drawing helpers --------------------------------------------------
    private static void rr(GuiGraphics g, int x, int y, int w, int h, int r, int c) {
        r = Math.min(r, Math.min(w, h) / 2);
        g.fill(x, y + r, x + w, y + h - r, c);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.round(r - Math.sqrt(r * r - dy * dy));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, c);
            g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, c);
        }
    }

    private void txt(GuiGraphics g, String s, int x, int y, int c) { g.drawString(font, s, x, y, c, false); }
    private String fit(String s, int w) { return font.plainSubstrByWidth(s, Math.max(w, 0)); }
    private static boolean in(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void button(GuiGraphics g, int x, int y, int w, int h, String label, int fill, boolean hover) {
        rr(g, x, y, w, h, 5, hover ? (fill | 0xFF000000) : fill);
        txt(g, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2, TEXT);
    }

    private void toggle(GuiGraphics g, int x, int y, boolean on) {
        rr(g, x, y, 28, 14, 7, on ? accent() : OFF);
        int kx = on ? x + 15 : x + 2;
        rr(g, kx, y + 2, 10, 10, 5, 0xFFFFFFFF);
    }

    // ---- rows -------------------------------------------------------------
    private List<Row> rows() {
        ModuleManager mm = PvpSaltClient.modules;
        List<Row> rows = new ArrayList<>();
        int y = 0;
        boolean searching = !search.isEmpty();
        if (searching || page.cat != null) {
            List<Module> list = new ArrayList<>();
            if (searching) {
                for (Module m : mm.modules) if (m.name.toLowerCase().contains(search.toLowerCase())) list.add(m);
            } else {
                list.addAll(mm.byCategory(page.cat));
            }
            if (Theme.grid) {
                if (openModule != null) {
                    rows.add(new Row(K_BACK, openModule, null, null, 0, y, 26)); y += 26 + GAP + 4;
                    for (Setting s : openModule.settings) { rows.add(new Row(K_SETTING, openModule, s, null, 0, y, SH)); y += SH + GAP; }
                    rows.add(new Row(K_KEY, openModule, null, null, 0, y, SH));
                } else {
                    for (int i = 0; i < list.size(); i++) {
                        rows.add(new Row(K_GRID, list.get(i), null, null, i % gridCols(), (i / gridCols()) * (GRIDH + 8), GRIDH));
                    }
                }
                return rows;
            }
            for (Module m : list) {
                rows.add(new Row(K_MODULE, m, null, null, 0, y, mh())); y += mh() + GAP;
                if (expanded.contains(m)) {
                    for (Setting s : m.settings) { rows.add(new Row(K_SETTING, m, s, null, 0, y, SH)); y += SH + GAP; }
                    rows.add(new Row(K_KEY, m, null, null, 0, y, SH)); y += SH + GAP + 5;
                }
            }
        } else if (page == Page.MUSIC) {
            MusicModule music = mm.get(MusicModule.class);
            rows.add(new Row(K_MCTRL, null, null, null, 0, y, 34)); y += 34 + GAP;
            if (music != null) {
                for (Setting st : music.settings) { rows.add(new Row(K_SETTING, music, st, null, 0, y, SH)); y += SH + GAP; }
            }
            y += 4;
            List<Path> songs = MusicPlayer.songs();
            if (songs.isEmpty()) { rows.add(new Row(K_INFO, null, null, null, 0, y, 44)); y += 44 + GAP; }
            for (int i = 0; i < songs.size(); i++) {
                rows.add(new Row(K_SONG, null, null, songs.get(i).getFileName().toString(), i, y, 28)); y += 28 + GAP;
            }
        } else if (page == Page.CONFIGS) {
            int i = 0;
            for (String n : configs) {
                if (!cfgText.isEmpty() && !n.toLowerCase().contains(cfgText.toLowerCase())) continue;
                rows.add(new Row(K_CONFIG, null, null, n, i++, y, 40)); y += 40 + GAP;
            }
        } else if (page == Page.THEMES) {
            for (int i = 0; i < Theme.NAMES.length; i++) { rows.add(new Row(K_THEME, null, null, Theme.NAMES[i], i, y, 30)); y += 30 + GAP; }
        } else {
            for (int i = 0; i < 3; i++) { rows.add(new Row(K_OPT, null, null, null, i, y, 28)); y += 28 + GAP; }
        }
        return rows;
    }

    private void clampScroll(List<Row> rows) {
        int total = rows.isEmpty() ? 0 : rows.get(rows.size() - 1).y() + rows.get(rows.size() - 1).h();
        scroll = Math.max(0, Math.min(scroll, Math.max(0, total - listH())));
    }

    private int rowX(Row r) { if (r.kind() == K_GRID) return cx() + r.idx() * (gridW() + 8); return (r.kind() == K_SETTING || r.kind() == K_KEY) ? cx() + 16 : cx(); }
    private int rowW(Row r) { if (r.kind() == K_GRID) return gridW(); return (r.kind() == K_SETTING || r.kind() == K_KEY) ? cw() - 16 : cw(); }

    // config card buttons: 0 apply, 1 share, 2 delete
    private int cfgBtnX(Row r, int which) {
        int right = cx() + cw() - 10;
        int delX = right - 34, shareX = delX - 6 - 46, applyX = shareX - 6 - 52;
        return which == 0 ? applyX : which == 1 ? shareX : delX;
    }
    private static int cfgBtnW(int which) { return which == 0 ? 52 : which == 1 ? 46 : 34; }

    private int mctrlX(int i) {
        int x = cx() + 10;
        for (int k = 0; k < i; k++) x += MC_W[k] + 6;
        return x;
    }

    // ---- render -----------------------------------------------------------
    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        calc();
        palette();
        if (Theme.dim) g.fill(0, 0, width, height, 0x90000000);
        rr(g, px, py, W, H, 8, BG);
        rr(g, px, py, SIDEW, H, 8, SIDE);
        g.fill(px + SIDEW - 8, py, px + SIDEW, py + H, SIDE);

        // logo
        Logo.draw(g, px + 10, py + 10, 28);
        g.drawString(font, Component.literal(fit(PvpSaltClient.clientName(), SIDEW - 54)).withStyle(ChatFormatting.BOLD), px + 42, py + 14, TEXT, false);
        txt(g, fit("Awesome client at its finest", SIDEW - 54), px + 42, py + 26, DIM);

        // feature search
        rr(g, px + 12, py + 46, SIDEW - 24, 22, 6, CARD);
        if (searchFocus) g.fill(px + 16, py + 67, px + SIDEW - 16, py + 68, accent());
        boolean blink = (System.currentTimeMillis() / 500) % 2 == 0;
        String sShown = search.isEmpty() && !searchFocus ? "Search features" : search + (searchFocus && blink ? "_" : "");
        txt(g, fit(sShown, SIDEW - 48), px + 20, py + 53, search.isEmpty() ? DIM : TEXT);

        // pages
        int nh = navH();
        Page[] pages = Page.values();
        g.enableScissor(px + 4, py + 76, px + SIDEW - 2, py + H - 48);
        for (int i = 0; i < pages.length; i++) {
            Page p = pages[i];
            int by = py + 78 + i * nh - (int) navScroll;
            boolean sel = search.isEmpty() && p == page;
            boolean hov = in(mx, my, px + 8, by, SIDEW - 16, nh - 2);
            if (sel) rr(g, px + 8, by, SIDEW - 16, nh - 2, 6, CARD);
            else if (hov) rr(g, px + 8, by, SIDEW - 16, nh - 2, 6, 0xFF12121A);
            if (sel) g.fill(px + 8, by + 6, px + 10, by + nh - 8, accent());
            rr(g, px + 16, by + (nh - 2 - 14) / 2, 14, 14, 4, sel ? accentDim() : 0xFF1A1A24);
            int ty = nh >= 28 ? by + 5 : by + (nh - 2 - 8) / 2;
            txt(g, p.label, px + 38, ty, sel ? TEXT : 0xFFB0B0BC);
            if (nh >= 28) txt(g, fit(p.sub, SIDEW - 56), px + 38, by + 16, 0xFF5E5E6C);
        }

        g.disableScissor();

        // bottom card
        rr(g, px + 10, py + H - 42, SIDEW - 20, 32, 6, CARD);
        txt(g, "*", px + 18, py + H - 34, 0xFF4ADE80);
        txt(g, fit(PvpSaltClient.clientName(), SIDEW - 44), px + 30, py + H - 36, TEXT);
        txt(g, "v1.0.0  RShift: close", px + 30, py + H - 25, DIM);

        // header
        boolean searching = !search.isEmpty();
        String title = searching ? "Search results" : page.label;
        String sub = searching ? "Matching \"" + search + "\"" : page.sub;
        txt(g, "*", cx(), py + 14, accent());
        g.drawString(font, Component.literal(title).withStyle(ChatFormatting.BOLD), cx() + 10, py + 14, TEXT, false);
        txt(g, sub, cx(), py + 28, DIM);
        if (System.currentTimeMillis() < statusUntil) txt(g, status, cx() + cw() - font.width(status), py + 14, accent());
        g.fill(px + SIDEW, py + 44, px + W, py + 45, LINE);

        // configs toolbar
        if (page == Page.CONFIGS && !searching) {
            rr(g, cx(), py + 56, cw() - 130, 24, 6, CARD);
            if (cfgFocus) g.fill(cx() + 4, py + 79, cx() + cw() - 134, py + 80, accent());
            String cShown = cfgText.isEmpty() && !cfgFocus ? "Search configs, or type a name and press New" : cfgText + (cfgFocus && blink ? "_" : "");
            txt(g, fit(cShown, cw() - 150), cx() + 8, py + 64, cfgText.isEmpty() ? DIM : TEXT);
            button(g, cx() + cw() - 124, py + 56, 58, 24, "Import", CARD, in(mx, my, cx() + cw() - 124, py + 56, 58, 24));
            button(g, cx() + cw() - 60, py + 56, 60, 24, "+ New", accent(), in(mx, my, cx() + cw() - 60, py + 56, 60, 24));
            txt(g, configs.size() + " saved  -  Share copies a config to your clipboard", cx(), py + 84, 0xFF5E5E6C);
        }

        // content
        List<Row> rows = rows();
        clampScroll(rows);
        int top = listTop(), lh = listH();
        g.enableScissor(cx(), top, cx() + cw(), top + lh);
        for (Row r : rows) {
            int sy = top + r.y() - (int) scroll;
            if (sy + r.h() < top || sy > top + lh) continue;
            drawRow(g, r, sy, mx, my, top, lh);
        }
        g.disableScissor();
        if (rows.isEmpty()) txt(g, searching ? "No matching features." : "Nothing here yet.", cx(), top + 6, DIM);
    }

    private void drawRow(GuiGraphics g, Row r, int sy, int mx, int my, int top, int lh) {
        int x = rowX(r), w = rowW(r);
        boolean hover = in(mx, my, x, sy, w, r.h()) && my >= top && my <= top + lh;
        int bg = hover ? HOVER : CARD;
        switch (r.kind()) {
            case K_GRID -> {
                Module m = r.m();
                rr(g, x, sy, w, r.h(), 8, bg);
                if (m.enabled) Ui.outline(g, x, sy, w, r.h(), accent());
                rr(g, x + 10, sy + 10, 32, 32, 8, m.enabled ? accent() : accentDim());
                String ini = m.name.substring(0, 1).toUpperCase();
                g.drawString(font, ini, x + 10 + (32 - font.width(ini)) / 2, sy + 22, m.enabled ? 0xFF1A1208 : accent(), false);
                txt(g, fit(m.name, w >= 150 ? w - 96 : w - 60), x + 50, sy + 10, m.enabled ? TEXT : 0xFFC9BFAE);
                if (w >= 150) {
                    String ver = "v1.0.0";
                    txt(g, ver, x + w - 8 - font.width(ver), sy + 10, DIM);
                }
                int tx = x + 50;
                String[] tags = (m.hold || m.key >= 0) ? new String[] {m.category.label, "Key"} : new String[] {m.category.label};
                for (String tg : tags) {
                    int tw = font.width(tg) + 10;
                    if (tx + tw > x + w - 8) break;
                    rr(g, tx, sy + 25, tw, 12, 6, accent());
                    g.drawString(font, tg, tx + 5, sy + 27, 0xFF1A1208, false);
                    tx += tw + 4;
                }
                int gx = x + w - 20, gy = sy + r.h() - 20;
                rr(g, gx, gy, 14, 14, 7, hover ? HOVER : OFF);
                rr(g, gx + 4, gy + 4, 6, 6, 3, DIM);
            }
            case K_BACK -> {
                rr(g, x, sy, w, r.h(), 6, bg);
                txt(g, "< Back   " + r.m().name, x + 10, sy + (r.h() - 8) / 2, accent());
            }
            case K_MODULE -> {
                Module m = r.m();
                rr(g, x, sy, w, r.h(), 6, bg);
                if (m.enabled) g.fill(x, sy + 8, x + 2, sy + r.h() - 8, accent());
                txt(g, m.name, x + 12, Theme.showDesc ? sy + 7 : sy + (r.h() - 8) / 2, m.enabled ? TEXT : 0xFFB0B0BC);
                if (Theme.showDesc) txt(g, fit(m.description, w - 110), x + 12, sy + 20, DIM);
                txt(g, expanded.contains(m) ? "v" : ">", x + w - 62, sy + (r.h() - 8) / 2, DIM);
                toggle(g, x + w - 42, sy + (r.h() - 14) / 2, m.enabled);
            }
            case K_SETTING -> {
                rr(g, x, sy, w, r.h(), 5, bg);
                Setting s = r.s();
                if (s instanceof Setting.Bool b) {
                    txt(g, b.name, x + 10, sy + 6, TEXT);
                    toggle(g, x + w - 38, sy + 3, b.value);
                } else if (s instanceof Setting.Num n) {
                    double t = (n.value - n.min) / (n.max - n.min);
                    g.fill(x + 2, sy + 2, x + 2 + (int) ((w - 4) * t), sy + r.h() - 2, accentDim());
                    txt(g, n.name, x + 10, sy + 6, TEXT);
                    String v = editing == n ? editBuf + "_" : (n.step >= 1 ? String.valueOf(n.i()) : String.format("%.1f", n.value));
                    txt(g, v, x + w - 10 - font.width(v), sy + 6, editing == n ? accent() : DIM);
                } else if (s instanceof Setting.Mode m) {
                    txt(g, m.name, x + 10, sy + 6, TEXT);
                    txt(g, m.get(), x + w - 10 - font.width(m.get()), sy + 6, accent());
                } else if (s instanceof Setting.Text t) {
                    txt(g, fit(t.name, w / 3), x + 10, sy + 6, TEXT);
                    String v = fit(editing == t ? editBuf + "_" : t.value, w * 2 / 3 - 24);
                    txt(g, v, x + w - 10 - font.width(v), sy + 6, editing == t ? accent() : DIM);
                } else if (s instanceof Setting.Button b2) {
                    rr(g, x, sy, w, r.h(), 5, hover ? accent() : accentDim());
                    txt(g, b2.name, x + (w - font.width(b2.name)) / 2, sy + 6, TEXT);
                }
            }
            case K_KEY -> {
                rr(g, x, sy, w, r.h(), 5, bg);
                txt(g, r.m().hold ? "Hold key" : "Keybind", x + 10, sy + 6, TEXT);
                String k = listening == r.m() ? "press a key..." : keyName(r.m().key);
                txt(g, k, x + w - 10 - font.width(k), sy + 6, accent());
            }
            case K_CONFIG -> {
                rr(g, x, sy, w, r.h(), 6, bg);
                txt(g, r.name(), x + 12, sy + 8, TEXT);
                txt(g, "Saved " + ConfigManager.profileDate(r.name()), x + 12, sy + 23, DIM);
                String[] labels = {"Apply", "Share", "Del"};
                for (int i = 0; i < 3; i++) {
                    int bx = cfgBtnX(r, i), bw = cfgBtnW(i), by = sy + (r.h() - 18) / 2;
                    button(g, bx, by, bw, 18, labels[i], i == 0 ? accent() : CARD + 0x101010, in(mx, my, bx, by, bw, 18));
                }
            }
            case K_MCTRL -> {
                rr(g, x, sy, w, r.h(), 6, bg);
                String[] lb = {MusicPlayer.isPaused() ? "Resume" : "Pause", "Next", "Stop", "Refresh"};
                for (int i = 0; i < 4; i++) {
                    int bx = mctrlX(i), by = sy + (r.h() - 20) / 2;
                    button(g, bx, by, MC_W[i], 20, lb[i], i == 0 ? accent() : CARD + 0x101010, in(mx, my, bx, by, MC_W[i], 20));
                }
                String np = MusicPlayer.current() == null ? "Nothing playing" : MusicPlayer.title();
                String shown = fit(np, Math.max(40, w - 250));
                txt(g, shown, x + w - 10 - font.width(shown), sy + (r.h() - 8) / 2, MusicPlayer.current() == null ? DIM : accent());
            }
            case K_SONG -> {
                rr(g, x, sy, w, r.h(), 6, bg);
                boolean playing = MusicPlayer.current() != null && MusicPlayer.current().getFileName().toString().equals(r.name());
                txt(g, fit(r.name(), w - 90), x + 12, sy + 10, playing ? accent() : TEXT);
                String t = playing ? "Playing" : "Play";
                txt(g, t, x + w - 12 - font.width(t), sy + 10, playing ? accent() : DIM);
            }
            case K_INFO -> {
                rr(g, x, sy, w, r.h(), 6, CARD);
                txt(g, "No songs yet. Put .mp3 or .wav files in this folder, then press Refresh:", x + 12, sy + 8, DIM);
                txt(g, font.plainSubstrByWidth(MusicPlayer.dir().toString(), w - 24, true), x + 12, sy + 24, TEXT);
            }
            case K_THEME -> {
                rr(g, x, sy, w, r.h(), 6, bg);
                rr(g, x + 10, sy + 7, 16, 16, 4, Theme.COLORS[r.idx()]);
                txt(g, r.name(), x + 36, sy + 11, TEXT);
                boolean act = Theme.index == r.idx();
                String t = act ? "Active" : "Select";
                txt(g, t, x + w - 12 - font.width(t), sy + 11, act ? Theme.COLORS[r.idx()] : DIM);
            }
            default -> {
                rr(g, x, sy, w, r.h(), 6, bg);
                boolean on = r.idx() == 0 ? Theme.showDesc : (r.idx() == 1 ? Theme.dim : Theme.grid);
                txt(g, r.idx() == 0 ? "Show module descriptions (list layout)" : (r.idx() == 1 ? "Dim game behind menu" : "Card grid layout (gold style)"), x + 12, sy + 10, TEXT);
                toggle(g, x + w - 42, sy + 7, on);
            }
        }
    }

    private static String keyName(int key) {
        if (key < 0) return "None";
        return InputConstants.Type.KEYSYM.getOrCreate(key).getDisplayName().getString();
    }

    // ---- input ------------------------------------------------------------
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        calc();
        double mx = event.x(), my = event.y();
        int button = event.button();
        listening = null;
        commitEdit();
        searchFocus = false;
        cfgFocus = false;

        if (in(mx, my, px + 12, py + 46, SIDEW - 24, 22)) { searchFocus = true; return true; }

        int nh = navH();
        Page[] pages = Page.values();
        for (int i = 0; i < pages.length; i++) {
            if (my < py + H - 48 && in(mx, my, px + 8, py + 78 + i * nh - (int) navScroll, SIDEW - 16, nh - 2)) {
                page = pages[i]; search = ""; scroll = 0; openModule = null;
                if (page == Page.CONFIGS) refreshConfigs();
                if (page == Page.MUSIC) MusicPlayer.refresh();
                return true;
            }
        }

        boolean searching = !search.isEmpty();
        if (page == Page.CONFIGS && !searching) {
            if (in(mx, my, cx(), py + 56, cw() - 130, 24)) { cfgFocus = true; return true; }
            if (in(mx, my, cx() + cw() - 124, py + 56, 58, 24)) {
                String json = Minecraft.getInstance().keyboardHandler.getClipboard();
                String name = "imported-" + (configs.size() + 1);
                say(ConfigManager.importJson(json, name) ? "Imported " + name : "Clipboard has no config");
                refreshConfigs();
                return true;
            }
            if (in(mx, my, cx() + cw() - 60, py + 56, 60, 24)) {
                String name = cfgText.isBlank() ? "config-" + (configs.size() + 1) : cfgText.trim();
                say(ConfigManager.saveProfile(name) ? "Saved " + name : "Could not save");
                cfgText = "";
                refreshConfigs();
                return true;
            }
        }

        int top = listTop();
        if (!in(mx, my, cx(), top, cw(), listH())) return super.mouseClicked(event, doubleClick);
        for (Row r : rows()) {
            int sy = top + r.y() - (int) scroll;
            if (!in(mx, my, rowX(r), sy, rowW(r), r.h())) continue;
            switch (r.kind()) {
                case K_GRID -> {
                    int gw = rowW(r);
                    boolean gear = mx >= rowX(r) + gw - 26 && my >= sy + r.h() - 26;
                    if (gear || button == 1) { openModule = r.m(); scroll = 0; }
                    else if (button == 0) r.m().toggle();
                }
                case K_BACK -> { openModule = null; scroll = 0; }
                case K_MODULE -> {
                    if (button == 0) r.m().toggle();
                    else if (button == 1) { if (!expanded.remove(r.m())) expanded.add(r.m()); }
                }
                case K_SETTING -> {
                    Setting s = r.s();
                    if (s instanceof Setting.Bool b && button == 0) b.value = !b.value;
                    else if (s instanceof Setting.Mode m) m.cycle(button == 1 ? -1 : 1);
                    else if (s instanceof Setting.Num n && button == 0) { dragging = n; setFromMouse(n, mx); }
                    else if (s instanceof Setting.Num n2 && button == 1) { startEdit(n2, n2.step >= 1 ? String.valueOf(n2.i()) : String.valueOf(n2.value)); }
                    else if (s instanceof Setting.Text t2 && button == 0) { startEdit(t2, t2.value); }
                    else if (s instanceof Setting.Button bt && button == 0) { bt.action.run(); }
                }
                case K_KEY -> { if (button == 0) listening = r.m(); }
                case K_CONFIG -> {
                    int by = sy + (r.h() - 18) / 2;
                    for (int i = 0; i < 3; i++) {
                        if (!in(mx, my, cfgBtnX(r, i), by, cfgBtnW(i), 18)) continue;
                        if (i == 0) say(ConfigManager.loadProfile(r.name()) ? "Applied " + r.name() : "Failed to apply");
                        else if (i == 1) {
                            Minecraft.getInstance().keyboardHandler.setClipboard(ConfigManager.exportProfile(r.name()));
                            say("Copied to clipboard");
                        } else { ConfigManager.deleteProfile(r.name()); refreshConfigs(); say("Deleted " + r.name()); }
                    }
                }
                case K_MCTRL -> {
                    int by = sy + (r.h() - 20) / 2;
                    for (int i = 0; i < 4; i++) {
                        if (!in(mx, my, mctrlX(i), by, MC_W[i], 20)) continue;
                        if (i == 0) MusicPlayer.togglePause();
                        else if (i == 1) MusicPlayer.next();
                        else if (i == 2) MusicPlayer.stop();
                        else { MusicPlayer.refresh(); say("Found " + MusicPlayer.songs().size() + " songs"); }
                    }
                }
                case K_SONG -> {
                    List<Path> songs = MusicPlayer.songs();
                    if (r.idx() < songs.size()) MusicPlayer.play(songs.get(r.idx()));
                }
                case K_INFO -> { }
                case K_THEME -> Theme.index = r.idx();
                default -> { if (r.idx() == 0) Theme.showDesc = !Theme.showDesc; else if (r.idx() == 1) Theme.dim = !Theme.dim; else Theme.grid = !Theme.grid; }
            }
            return true;
        }
        return true;
    }

    private void setFromMouse(Setting.Num n, double mx) {
        int sx = cx() + 16, sw = cw() - 16;
        double t = Math.max(0, Math.min(1, (mx - sx) / sw));
        n.set(n.min + (n.max - n.min) * t);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging != null) { setFromMouse(dragging, event.x()); return true; }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (mx < px + SIDEW) {
            double max = Math.max(0, Page.values().length * navH() - (H - 78 - 52));
            navScroll = Math.max(0, Math.min(navScroll - sy * 20, max));
            return true;
        }
        scroll -= sy * 20;
        clampScroll(rows());
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (editing != null) {
            if (key == 257 || key == 335) commitEdit();
            else if (key == 256) editing = null;
            else if (key == 259 && !editBuf.isEmpty()) editBuf = editBuf.substring(0, editBuf.length() - 1);
            return true;
        }
        if (listening != null) {
            if (key == 256) { /* escape: cancel */ }
            else if (key == 259 || key == 261) listening.key = -1;
            else listening.key = key;
            listening = null;
            return true;
        }
        if (searchFocus || cfgFocus) {
            if (key == 259) {
                if (searchFocus && !search.isEmpty()) { search = search.substring(0, search.length() - 1); scroll = 0; }
                if (cfgFocus && !cfgText.isEmpty()) { cfgText = cfgText.substring(0, cfgText.length() - 1); scroll = 0; }
            } else if (key == 256) { searchFocus = false; cfgFocus = false; }
            return true;
        }
        if (key == ModuleManager.GUI_KEY) { onClose(); return true; }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        int cp = event.codepoint();
        if (Character.isISOControl(cp)) return true;
        String c = new String(Character.toChars(cp));
        if (editing != null) {
            if (editing instanceof Setting.Num) { if ((cp >= '0' && cp <= '9') || cp == '.' || cp == '-') editBuf += c; }
            else if (editBuf.length() < 40) editBuf += c;
            return true;
        }
        if (searchFocus && search.length() < 24) { search += c; scroll = 0; openModule = null; return true; }
        if (cfgFocus && cfgText.length() < 32) { cfgText += c; scroll = 0; return true; }
        return super.charTyped(event);
    }
}
