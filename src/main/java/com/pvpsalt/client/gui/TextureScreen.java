package com.pvpsalt.client.gui;

import com.pvpsalt.client.util.TextureStore;
import com.pvpsalt.client.util.TextureStore.Category;
import com.pvpsalt.client.util.TextureStore.Preview;
import com.pvpsalt.client.util.TextureStore.Style;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Texture manager (opened with B): categories, a grid of styles, and an inspector with Set Active / Favorite. */
public class TextureScreen extends Screen {
    private static final int BG = 0xF00C0C12, PANEL = 0xFF14141C, CARD = 0xFF1B1B25, HOVER = 0xFF242431,
        TEXT = 0xFFECECF1, DIM = 0xFF80808F, GREEN = 0xFF3FD068, SELECT = 0xFF7C5CFF;
    private static final int SIDEW = 128, INSPW = 160, HEADH = 36, CARDW = 84, CARDH = 80, GAP = 6;

    private record Entry(String name, Path file, long modified, boolean fav) {}

    private int catIndex = 0;
    private String selected;
    private String search = "";
    private boolean searchFocus, favOnly;
    private int sort; // 0 A-Z, 1 newest, 2 oldest
    private double scroll;
    private String status = "";
    private long statusUntil;
    private double catScroll;
    private int dragSlider = -1;
    private int px, py, W, H;

    public TextureScreen() { super(Component.literal("Textures")); }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    protected void init() { calc(); }

    private void calc() {
        W = Math.min(690, width - 16);
        H = Math.min(392, height - 16);
        px = (width - W) / 2;
        py = (height - H) / 2;
    }

    private Category cat() { return TextureStore.CATS[catIndex]; }
    private int midX() { return px + SIDEW + 10; }
    private int midW() { return W - SIDEW - INSPW - 28; }
    private int gridTop() { return py + HEADH + 62; }
    private int gridH() { return py + H - 12 - gridTop(); }
    private int cols() { return Math.max(1, (midW() + GAP) / (CARDW + GAP)); }
    private int inspX() { return px + W - INSPW - 8; }

    private void say(String s) { status = s; statusUntil = System.currentTimeMillis() + 3500; }

    private List<Entry> entries() {
        List<Entry> list = new ArrayList<>();
        for (Style s : TextureStore.styles(cat())) {
            boolean fav = TextureStore.isFav(cat(), s.name());
            if (favOnly && !fav) continue;
            if (!search.isEmpty() && !s.name().toLowerCase().contains(search.toLowerCase())) continue;
            list.add(new Entry(s.name(), s.file(), s.modified(), fav));
        }
        Comparator<Entry> cmp = switch (sort) {
            case 1 -> Comparator.comparingLong(Entry::modified).reversed();
            case 2 -> Comparator.comparingLong(Entry::modified);
            default -> Comparator.comparing(Entry::name, String.CASE_INSENSITIVE_ORDER);
        };
        list.sort(cmp);
        if (!favOnly && search.isEmpty()) list.add(0, new Entry("Vanilla", null, 0, false));
        return list;
    }

    private String activeName() {
        String a = TextureStore.active(cat());
        return a == null ? "Vanilla" : a;
    }

    private int[] cardPos(int i) {
        int c = cols();
        return new int[] {midX() + (i % c) * (CARDW + GAP), gridTop() + (i / c) * (CARDH + GAP) - (int) scroll};
    }

    private void clampScroll(int n) {
        int rows = (n + cols() - 1) / cols();
        int total = rows * (CARDH + GAP);
        scroll = Math.max(0, Math.min(scroll, Math.max(0, total - gridH())));
    }

    // ---- render -------------------------------------------------------------
    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        calc();
        g.fill(0, 0, width, height, 0xA0000000);
        Ui.rr(g, px, py, W, H, 8, BG);

        // header
        Ui.rr(g, px + 12, py + 9, 20, 20, 5, SELECT);
        g.drawString(font, "P", px + 12 + (20 - font.width("P")) / 2, py + 15, 0xFFFFFFFF, false);
        g.drawString(font, Component.literal("PVPSALT").withStyle(ChatFormatting.BOLD), px + 40, py + 8, TEXT, false);
        g.drawString(font, "TEXTURES MANAGER", px + 40, py + 19, DIM, false);
        boolean xh = Ui.in(mx, my, px + W - 30, py + 8, 20, 20);
        Ui.rr(g, px + W - 30, py + 8, 20, 20, 5, xh ? 0xFF3A2430 : CARD);
        g.drawString(font, "x", px + W - 30 + 7, py + 14, TEXT, false);
        g.fill(px, py + HEADH, px + W, py + HEADH + 1, 0xFF22222E);

        // categories
        Ui.rr(g, px + 8, py + HEADH + 8, SIDEW, H - HEADH - 16, 6, PANEL);
        g.enableScissor(px + 8, py + HEADH + 10, px + 8 + SIDEW, py + H - 10);
        for (int i = 0; i < TextureStore.CATS.length; i++) {
            Category c = TextureStore.CATS[i];
            int ry = py + HEADH + 12 + i * 32 - (int) catScroll;
            boolean sel = i == catIndex;
            boolean hov = Ui.in(mx, my, px + 12, ry, SIDEW - 8, 30);
            if (sel) Ui.rr(g, px + 12, ry, SIDEW - 8, 30, 5, 0xFF1F2A22);
            else if (hov) Ui.rr(g, px + 12, ry, SIDEW - 8, 30, 5, CARD);
            if (sel) g.fill(px + 12, ry + 4, px + 14, ry + 26, GREEN);
            g.drawString(font, c.label(), px + 20, ry + 4, sel ? TEXT : 0xFFB8B8C4, false);
            String a = TextureStore.active(c);
            g.drawString(font, font.plainSubstrByWidth(a == null ? "Vanilla" : a, SIDEW - 52), px + 20, ry + 17,
                a == null ? 0xFF5E5E6C : GREEN, false);
            String n = String.valueOf(TextureStore.count(c));
            g.drawString(font, n, px + 8 + SIDEW - 8 - font.width(n), ry + 4, 0xFF5E5E6C, false);
        }

        g.disableScissor();

        // middle: title + filters
        int mx0 = midX();
        g.drawString(font, Component.literal(cat().label()).withStyle(ChatFormatting.BOLD), mx0, py + HEADH + 10, TEXT, false);
        int total = TextureStore.count(cat());
        g.drawString(font, total + " styles  -  Now: " + activeName(), mx0, py + HEADH + 22, DIM, false);
        if (System.currentTimeMillis() < statusUntil) g.drawString(font, status, mx0, py + HEADH + 34, GREEN, false);

        int sbx = mx0 + midW() - 150;
        Ui.rr(g, sbx, py + HEADH + 8, 150, 20, 5, CARD);
        if (searchFocus) g.fill(sbx + 4, py + HEADH + 27, sbx + 146, py + HEADH + 28, SELECT);
        boolean blink = (System.currentTimeMillis() / 500) % 2 == 0;
        String sh = search.isEmpty() && !searchFocus ? "Search styles..." : search + (searchFocus && blink ? "_" : "");
        g.drawString(font, font.plainSubstrByWidth(sh, 138), sbx + 6, py + HEADH + 14, search.isEmpty() ? DIM : TEXT, false);

        int fy = py + HEADH + 44;
        chip(g, mx0, fy, 30, "All", !favOnly, mx, my);
        chip(g, mx0 + 34, fy, 62, "Favorites", favOnly, mx, my);
        String[] sorts = {"A-Z", "Newest", "Oldest"};
        int sx = mx0 + midW();
        for (int i = 2; i >= 0; i--) {
            int w = font.width(sorts[i]) + 12;
            sx -= w + 4;
            chip(g, sx, fy, w, sorts[i], sort == i, mx, my);
        }

        // grid
        List<Entry> list = entries();
        if (selected == null || list.stream().noneMatch(e -> e.name().equals(selected))) selected = activeName();
        clampScroll(list.size());
        g.enableScissor(mx0, gridTop(), mx0 + midW(), gridTop() + gridH());
        for (int i = 0; i < list.size(); i++) {
            int[] p = cardPos(i);
            if (p[1] + CARDH < gridTop() || p[1] > gridTop() + gridH()) continue;
            drawCard(g, list.get(i), p[0], p[1], mx, my);
        }
        g.disableScissor();
        if (list.size() <= 1 && total == 0) {
            g.drawString(font, "No styles yet. Put .png files in:", mx0 + 100, gridTop() + 8, DIM, false);
            String d = font.plainSubstrByWidth(TextureStore.dir().resolve(cat().id()).toString(), midW() - 110, true);
            g.drawString(font, d, mx0 + 100, gridTop() + 22, TEXT, false);
        }

        drawInspector(g, list, mx, my);
    }

    private void chip(GuiGraphics g, int x, int y, int w, String label, boolean on, int mx, int my) {
        boolean hov = Ui.in(mx, my, x, y, w, 16);
        Ui.rr(g, x, y, w, 16, 4, on ? 0xFF2B2450 : (hov ? HOVER : CARD));
        g.drawString(font, label, x + (w - font.width(label)) / 2, y + 4, on ? TEXT : DIM, false);
    }

    private void drawCard(GuiGraphics g, Entry e, int x, int y, int mx, int my) {
        boolean sel = e.name().equals(selected);
        boolean act = e.name().equals(activeName());
        boolean hov = Ui.in(mx, my, x, y, CARDW, CARDH);
        Ui.rr(g, x, y, CARDW, CARDH, 5, hov ? HOVER : CARD);
        if (act) Ui.outline(g, x, y, CARDW, CARDH, GREEN);
        else if (sel) Ui.outline(g, x, y, CARDW, CARDH, SELECT);
        Ui.rr(g, x + 8, y + 6, CARDW - 16, 50, 4, 0xFF0F0F15);
        if (e.file() == null) {
            g.drawString(font, "Vanilla", x + (CARDW - font.width("Vanilla")) / 2, y + 27, DIM, false);
        } else {
            Preview pv = TextureStore.preview(e.file());
            if (pv != null) drawPixels(g, pv.small, pv.sw, pv.sh, x + 12, y + 8, 46);
        }
        if (e.fav()) g.drawString(font, "*", x + CARDW - 14, y + 8, 0xFFFFD34D, false);
        g.drawString(font, font.plainSubstrByWidth(e.name(), CARDW - 10), x + 5, y + 62, act ? GREEN : TEXT, false);
    }

    private void drawPixels(GuiGraphics g, int[] px, int w, int h, int x, int y, int size) {
        double cell = (double) size / Math.max(w, h);
        int[] adj = TextureStore.adj(cat());
        int ox = x + (int) ((size - w * cell) / 2), oy = y + (int) ((size - h * cell) / 2);
        for (int j = 0; j < h; j++) {
            for (int i = 0; i < w; i++) {
                int argb = TextureStore.tint(px[j * w + i], adj);
                if ((argb >>> 24) < 24) continue;
                int x0 = ox + (int) Math.floor(i * cell), x1 = ox + (int) Math.floor((i + 1) * cell);
                int y0 = oy + (int) Math.floor(j * cell), y1 = oy + (int) Math.floor((j + 1) * cell);
                g.fill(x0, y0, Math.max(x1, x0 + 1), Math.max(y1, y0 + 1), argb | 0xFF000000);
            }
        }
    }

    private void drawInspector(GuiGraphics g, List<Entry> list, int mx, int my) {
        int x = inspX(), y = py + HEADH + 8, w = INSPW, h = H - HEADH - 16;
        Ui.rr(g, x, y, w, h, 6, PANEL);
        g.drawString(font, "INSPECTOR", x + 10, y + 8, TEXT, false);
        g.fill(x + 8, y + 20, x + 62, y + 21, SELECT);

        Entry sel = null;
        for (Entry e : list) if (e.name().equals(selected)) sel = e;
        Ui.rr(g, x + 10, y + 28, w - 20, 100, 5, 0xFF0F0F15);
        if (sel != null && sel.file() != null) {
            Preview pv = TextureStore.preview(sel.file());
            if (pv != null) drawPixels(g, pv.large, pv.lw, pv.lh, x + 10 + (w - 20 - 92) / 2, y + 32, 92);
        } else {
            g.drawString(font, "Vanilla", x + (w - font.width("Vanilla")) / 2, y + 74, DIM, false);
        }
        String nm = sel == null ? "-" : sel.name();
        g.drawString(font, font.plainSubstrByWidth(nm, w - 20), x + 10, y + 134, TEXT, false);
        g.drawString(font, "Category: " + cat().label(), x + 10, y + 146, DIM, false);

        boolean isActive = nm.equals(activeName());
        int by = y + 164;
        btn(g, x + 10, by, w - 20, 22, isActive ? "ACTIVE" : "Set Active", isActive ? 0xFF1F6B3A : 0xFF3A7B4A, mx, my);
        boolean fav = sel != null && sel.fav();
        btn(g, x + 10, by + 28, (w - 26) / 2, 20, fav ? "Unfavorite" : "Favorite", CARD + 0x101010, mx, my);
        btn(g, x + 16 + (w - 26) / 2, by + 28, (w - 26) / 2, 20, "Vanilla", CARD + 0x101010, mx, my);
        int[] ta = TextureStore.adj(cat());
        String[] tl = {"Hue", "Saturation", "Brightness"};
        int[] tmax = {360, 200, 200};
        for (int i = 0; i < 3; i++) {
            int ty = by + 58 + i * 22;
            Ui.rr(g, x + 10, ty, w - 20, 16, 4, CARD);
            int fw = (w - 20) * ta[i] / tmax[i];
            if (fw > 0) Ui.rr(g, x + 10, ty, Math.max(6, fw), 16, 4, 0xFF3A2F7A);
            g.drawString(font, tl[i] + " " + ta[i], x + 16, ty + 4, TEXT, false);
        }
        btn(g, x + 10, by + 126, w - 20, 16, "Reset tint", CARD + 0x101010, mx, my);
    }

    private void btn(GuiGraphics g, int x, int y, int w, int h, String label, int color, int mx, int my) {
        boolean hov = Ui.in(mx, my, x, y, w, h);
        Ui.rr(g, x, y, w, h, 5, hov ? (color | 0xFF000000) + 0x101010 : color);
        g.drawString(font, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2, TEXT, false);
    }

    // ---- input --------------------------------------------------------------
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        calc();
        double mx = event.x(), my = event.y();
        searchFocus = false;
        if (event.button() != 0) return true;

        if (Ui.in(mx, my, px + W - 30, py + 8, 20, 20)) { onClose(); return true; }

        for (int i = 0; i < TextureStore.CATS.length; i++) {
            if (my < py + H - 10 && Ui.in(mx, my, px + 12, py + HEADH + 12 + i * 32 - (int) catScroll, SIDEW - 8, 30)) {
                catIndex = i; selected = null; scroll = 0; search = ""; return true;
            }
        }

        int mx0 = midX(), fy = py + HEADH + 44;
        int sbx = mx0 + midW() - 150;
        if (Ui.in(mx, my, sbx, py + HEADH + 8, 150, 20)) { searchFocus = true; return true; }
        if (Ui.in(mx, my, mx0, fy, 30, 16)) { favOnly = false; scroll = 0; return true; }
        if (Ui.in(mx, my, mx0 + 34, fy, 62, 16)) { favOnly = true; scroll = 0; return true; }
        String[] sorts = {"A-Z", "Newest", "Oldest"};
        int sx = mx0 + midW();
        for (int i = 2; i >= 0; i--) {
            int w = font.width(sorts[i]) + 12;
            sx -= w + 4;
            if (Ui.in(mx, my, sx, fy, w, 16)) { sort = i; return true; }
        }

        List<Entry> list = entries();
        if (Ui.in(mx, my, mx0, gridTop(), midW(), gridH())) {
            for (int i = 0; i < list.size(); i++) {
                int[] p = cardPos(i);
                if (Ui.in(mx, my, p[0], p[1], CARDW, CARDH)) {
                    selected = list.get(i).name();
                    if (doubleClick) activate(selected);
                    return true;
                }
            }
        }

        int x = inspX(), y = py + HEADH + 8, w = INSPW, by = y + 164;
        if (Ui.in(mx, my, x + 10, by, w - 20, 22)) { activate(selected); return true; }
        if (Ui.in(mx, my, x + 10, by + 28, (w - 26) / 2, 20)) {
            if (selected != null && !selected.equals("Vanilla")) TextureStore.toggleFav(cat(), selected);
            return true;
        }
        if (Ui.in(mx, my, x + 16 + (w - 26) / 2, by + 28, (w - 26) / 2, 20)) { activate("Vanilla"); return true; }
        for (int i = 0; i < 3; i++) {
            if (Ui.in(mx, my, x + 10, by + 58 + i * 22, w - 20, 16)) { dragSlider = i; setSlider(i, mx); return true; }
        }
        if (Ui.in(mx, my, x + 10, by + 126, w - 20, 16)) { TextureStore.setAdjust(cat(), 0, 100, 100); say("Tint reset"); return true; }
        return true;
    }

    private void setSlider(int i, double mx) {
        int[] max = {360, 200, 200};
        double t = Math.max(0, Math.min(1, (mx - (inspX() + 10)) / (INSPW - 20)));
        TextureStore.adj(cat())[i] = (int) Math.round(t * max[i]);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragSlider >= 0) { setSlider(dragSlider, event.x()); return true; }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragSlider >= 0) {
            dragSlider = -1;
            int[] a = TextureStore.adj(cat());
            TextureStore.setAdjust(cat(), a[0], a[1], a[2]);
            say("Tint saved");
        }
        return super.mouseReleased(event);
    }

    private void activate(String name) {
        if (name == null) return;
        if (name.equals("Vanilla")) {
            TextureStore.setActive(cat(), null);
            selected = "Vanilla";
            say(cat().label() + ": back to vanilla");
        } else {
            TextureStore.setActive(cat(), name);
            say(cat().label() + ": " + name + " applied");
        }
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (mx < px + 8 + SIDEW) {
            catScroll = Math.max(0, Math.min(catScroll - sy * 24, Math.max(0, TextureStore.CATS.length * 32 - (H - HEADH - 24))));
            return true;
        }
        scroll -= sy * 24;
        clampScroll(entries().size());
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
        if (key == 66) { onClose(); return true; } // B closes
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
