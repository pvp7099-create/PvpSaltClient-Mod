package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.Gfx;
import java.awt.Color;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/**
 * Entity hitboxes drawn as smooth (anti-aliased, real-pixel) wireframes, first person only.
 * The projection uses your FOV setting, so FOV effects (sprint, speed, zoom) shift the lines slightly.
 */
public class Hitbox extends Module {
    private final Setting.Bool playersOnly = add(new Setting.Bool("Players only", true));
    private final Setting.Bool throughWalls = add(new Setting.Bool("Through walls", false));
    private final Setting.Num range = add(new Setting.Num("Range", 32, 4, 64, 1));
    private final Setting.Num thickness = add(new Setting.Num("Thickness", 2, 1, 4, 1));
    private final Setting.Bool rainbow = add(new Setting.Bool("Rainbow", false));
    private final Setting.Num red = add(new Setting.Num("Color: Red", 80, 0, 255, 1));
    private final Setting.Num green = add(new Setting.Num("Color: Green", 220, 0, 255, 1));
    private final Setting.Num blue = add(new Setting.Num("Color: Blue", 255, 0, 255, 1));

    private int rw, rh, rgb;

    public Hitbox() { super("Hitbox", "Shows entity hitboxes with a custom color.", Category.VISUALS); }

    @Override
    public void onRender(GuiGraphics g) {
        var p = mc.player;
        if (p == null || mc.level == null || mc.screen != null) return;
        if (!mc.options.getCameraType().isFirstPerson()) return;

        float pt = ModuleManager.partialTick;
        double ex = Mth.lerp((double) pt, p.xo, p.getX());
        double ey = Mth.lerp((double) pt, p.yo, p.getY()) + p.getEyeHeight();
        double ez = Mth.lerp((double) pt, p.zo, p.getZ());
        double yaw = Math.toRadians(p.getViewYRot(pt));
        double pitch = Math.toRadians(p.getViewXRot(pt));
        double fwdX = -Math.sin(yaw) * Math.cos(pitch), fwdY = -Math.sin(pitch), fwdZ = Math.cos(yaw) * Math.cos(pitch);
        double rtX = -Math.cos(yaw), rtY = 0, rtZ = -Math.sin(yaw);
        double upX = rtY * fwdZ - rtZ * fwdY, upY = rtZ * fwdX - rtX * fwdZ, upZ = rtX * fwdY - rtY * fwdX;

        rw = mc.getWindow().getWidth();
        rh = mc.getWindow().getHeight();
        double tanHalf = Math.tan(Math.toRadians(mc.options.fov().get()) / 2.0);
        double aspect = (double) rw / rh;

        if (rainbow.value) {
            rgb = Color.HSBtoRGB((System.currentTimeMillis() % 3000L) / 3000f, 0.8f, 1f) & 0xFFFFFF;
        } else {
            rgb = (red.i() << 16) | (green.i() << 8) | blue.i();
        }

        float guiScale = (float) mc.getWindow().getGuiScale();
        Gfx.pushScale(g, 1f / guiScale);
        try {
            for (Entity e : mc.level.entitiesForRendering()) {
                if (e == p || !(e instanceof LivingEntity le) || !le.isAlive()) continue;
                if (playersOnly.value && !(e instanceof Player)) continue;
                if (e.distanceTo(p) > range.value) continue;
                if (!throughWalls.value && !p.hasLineOfSight(e)) continue;

                AABB b = e.getBoundingBox().move(
                    Mth.lerp((double) pt, e.xo, e.getX()) - e.getX(),
                    Mth.lerp((double) pt, e.yo, e.getY()) - e.getY(),
                    Mth.lerp((double) pt, e.zo, e.getZ()) - e.getZ());

                double[][] c = new double[8][3];
                for (int i = 0; i < 8; i++) {
                    double x = ((i & 1) == 0 ? b.minX : b.maxX) - ex;
                    double y = ((i & 2) == 0 ? b.minY : b.maxY) - ey;
                    double z = ((i & 4) == 0 ? b.minZ : b.maxZ) - ez;
                    c[i][0] = x * rtX + y * rtY + z * rtZ;
                    c[i][1] = x * upX + y * upY + z * upZ;
                    c[i][2] = x * fwdX + y * fwdY + z * fwdZ;
                }
                for (int i = 0; i < 8; i++) {
                    for (int bit = 1; bit <= 4; bit <<= 1) {
                        int j = i ^ bit;
                        if (j > i) edge(g, c[i], c[j], tanHalf, aspect);
                    }
                }
            }
        } finally {
            Gfx.pop(g);
        }
    }

    private void edge(GuiGraphics g, double[] a, double[] b, double tanHalf, double aspect) {
        final double near = 0.05;
        if (a[2] < near && b[2] < near) return;
        double[] pa = a, pb = b;
        if (a[2] < near) pa = clip(a, b, near);
        else if (b[2] < near) pb = clip(b, a, near);
        double x1 = (0.5 + 0.5 * (pa[0] / pa[2]) / (tanHalf * aspect)) * rw;
        double y1 = (0.5 - 0.5 * (pa[1] / pa[2]) / tanHalf) * rh;
        double x2 = (0.5 + 0.5 * (pb[0] / pb[2]) / (tanHalf * aspect)) * rw;
        double y2 = (0.5 - 0.5 * (pb[1] / pb[2]) / tanHalf) * rh;
        boolean steep = Math.abs(y2 - y1) > Math.abs(x2 - x1);
        int t = thickness.i();
        for (int k = 0; k < t; k++) {
            double off = k - (t - 1) / 2.0;
            if (steep) aaLine(g, x1 + off, y1, x2 + off, y2);
            else aaLine(g, x1, y1 + off, x2, y2 + off);
        }
    }

    private static double[] clip(double[] behind, double[] front, double near) {
        double t = (near - behind[2]) / (front[2] - behind[2]);
        return new double[] {
            behind[0] + (front[0] - behind[0]) * t,
            behind[1] + (front[1] - behind[1]) * t,
            near };
    }

    /** Xiaolin Wu anti-aliased line in real pixels. */
    private void aaLine(GuiGraphics g, double x0, double y0, double x1, double y1) {
        boolean steep = Math.abs(y1 - y0) > Math.abs(x1 - x0);
        if (steep) { double t = x0; x0 = y0; y0 = t; t = x1; x1 = y1; y1 = t; }
        if (x0 > x1) { double t = x0; x0 = x1; x1 = t; t = y0; y0 = y1; y1 = t; }
        double dx = x1 - x0, dy = y1 - y0;
        double grad = dx == 0 ? 0 : dy / dx;
        int limit = steep ? rh : rw;
        int xs = Math.max((int) Math.floor(x0), -2);
        int xe = Math.min((int) Math.ceil(x1), limit + 2);
        for (int x = xs; x <= xe; x++) {
            double y = y0 + grad * (x - x0);
            int yi = (int) Math.floor(y);
            double f = y - yi;
            plot(g, steep, x, yi, 1 - f);
            plot(g, steep, x, yi + 1, f);
        }
    }

    private void plot(GuiGraphics g, boolean steep, int x, int y, double a) {
        if (a < 0.04) return;
        int px = steep ? y : x, py = steep ? x : y;
        if (px < 0 || py < 0 || px >= rw || py >= rh) return;
        int alpha = (int) Math.min(255, a * 255);
        g.fill(px, py, px + 1, py + 1, (alpha << 24) | rgb);
    }
}
