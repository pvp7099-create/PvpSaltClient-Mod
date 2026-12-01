package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.Gfx;
import com.pvpsalt.client.util.MusicPlayer;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Big text at the top of the screen (the "sky"): the current line of the song's .lrc lyrics file,
 * or the song title for the first seconds of a song.
 */
public class SkyTitle extends Module {
    private final Setting.Num size = add(new Setting.Num("Size", 3, 1, 6, 1));
    private final Setting.Num height = add(new Setting.Num("Height from top", 28, 0, 200, 1));
    private final Setting.Bool lyrics = add(new Setting.Bool("Show lyrics (.lrc file)", true));
    private final Setting.Bool title = add(new Setting.Bool("Show song title at start", true));
    private final Setting.Bool keepTitle = add(new Setting.Bool("Keep title while no lyrics", true));
    private final Setting.Num titleSeconds = add(new Setting.Num("Title seconds", 6, 1, 30, 1));

    public SkyTitle() {
        super("Sky Title", "Song title / lyrics shown big at the top of the screen.", Category.HUD);
        this.enabled = true;
    }

    @Override
    public void onRender(GuiGraphics g) {
        if (MusicPlayer.current() == null || mc.screen != null) return;
        String text = null;
        int alpha = 255;
        String line = lyrics.value ? MusicPlayer.lyricLine() : null;
        if (line != null && !line.isBlank()) {
            text = line;
        } else if (title.value) {
            long ms = MusicPlayer.elapsedMs();
            long total = titleSeconds.i() * 1000L;
            if (keepTitle.value) {
                text = MusicPlayer.title();
            } else if (ms < total) {
                text = MusicPlayer.title();
                long left = total - ms;
                if (left < 1000) alpha = (int) Math.max(8, 255 * left / 1000);
            }
        }
        if (text == null) return;

        int sw = mc.getWindow().getGuiScaledWidth();
        int w = mc.font.width(text);
        float s = size.i();
        if (w * s > sw - 24) s = Math.max(1f, (sw - 24f) / w);
        float x = (sw / 2f) / s - w / 2f;
        float y = height.i() / s;
        Gfx.pushScale(g, s);
        g.drawString(mc.font, text, (int) x, (int) y, (alpha << 24) | 0xFFFFFF, true);
        Gfx.pop(g);
    }
}
