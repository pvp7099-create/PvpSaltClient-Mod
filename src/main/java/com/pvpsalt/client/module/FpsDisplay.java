package com.pvpsalt.client.module;

import com.pvpsalt.client.PvpSaltClient;
import com.pvpsalt.client.setting.Setting;
import net.minecraft.client.gui.GuiGraphics;

/** FPS and/or frame time in milliseconds. Shows the Fake FPS value when that module is on. */
public class FpsDisplay extends HudModule {
    private final Setting.Mode show = add(new Setting.Mode("Show", 2, "FPS", "Frame time (ms)", "FPS + ms"));
    private long last;
    private double ms = 16.7;

    public FpsDisplay() { super("FPS", "Frame rate and frame time (ms per frame).", Category.HUD, 6, 6); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        long now = System.nanoTime();
        if (last != 0) ms = ms * 0.9 + ((now - last) / 1_000_000.0) * 0.1;
        last = now;

        FakeFps ff = PvpSaltClient.modules.get(FakeFps.class);
        boolean fake = ff != null && ff.enabled;
        int fps = fake ? ff.value() : mc.getFps();
        double shownMs = fake ? 1000.0 / Math.max(1, fps) : ms;
        String text = switch (show.get()) {
            case "Frame time (ms)" -> String.format("Frame: %.2f ms", shownMs);
            case "FPS + ms" -> "FPS: " + fps + "  (" + String.format("%.1f", shownMs) + " ms)";
            default -> "FPS: " + fps;
        };
        line(g, text, x, y);
    }
}
