package com.pvpsalt.client.gui;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.gui.GuiGraphics;

/** The client logo (assets/pvpsaltclient/logo.png) drawn as scaled pixels, so no texture API is needed. */
public final class Logo {
    private static final int N = 28;
    private static int[] px;
    private static boolean tried;

    private Logo() {}

    private static void load() {
        tried = true;
        try (InputStream in = Logo.class.getResourceAsStream("/assets/pvpsaltclient/logo.png")) {
            if (in == null) return;
            BufferedImage img = ImageIO.read(in);
            int w = img.getWidth(), h = img.getHeight();
            int[] out = new int[N * N];
            for (int y = 0; y < N; y++) {
                for (int x = 0; x < N; x++) {
                    int x0 = x * w / N, x1 = Math.max(x0 + 1, (x + 1) * w / N);
                    int y0 = y * h / N, y1 = Math.max(y0 + 1, (y + 1) * h / N);
                    long a = 0, r = 0, gg = 0, b = 0;
                    int n = 0;
                    for (int yy = y0; yy < y1; yy++) {
                        for (int xx = x0; xx < x1; xx++) {
                            int c = img.getRGB(xx, yy);
                            int al = c >>> 24;
                            a += al; r += ((c >> 16) & 255) * al; gg += ((c >> 8) & 255) * al; b += (c & 255) * al;
                            n++;
                        }
                    }
                    if (a == 0) { out[y * N + x] = 0; continue; }
                    int al = (int) (a / n);
                    out[y * N + x] = (al << 24) | ((int) (r / a) << 16) | ((int) (gg / a) << 8) | (int) (b / a);
                }
            }
            px = out;
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void draw(GuiGraphics g, int x, int y, int size) {
        if (!tried) load();
        if (px == null) return;
        double cell = (double) size / N;
        for (int j = 0; j < N; j++) {
            for (int i = 0; i < N; i++) {
                int argb = px[j * N + i];
                if ((argb >>> 24) < 40) continue;
                int x0 = x + (int) Math.floor(i * cell), x1 = x + (int) Math.floor((i + 1) * cell);
                int y0 = y + (int) Math.floor(j * cell), y1 = y + (int) Math.floor((j + 1) * cell);
                g.fill(x0, y0, Math.max(x1, x0 + 1), Math.max(y1, y0 + 1), argb | 0xFF000000);
            }
        }
    }
}
