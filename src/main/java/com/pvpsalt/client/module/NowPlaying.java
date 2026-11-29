package com.pvpsalt.client.module;

import com.pvpsalt.client.util.MusicPlayer;
import net.minecraft.client.gui.GuiGraphics;

public class NowPlaying extends HudModule {
    public NowPlaying() { super("Now Playing", "Shows the song that is playing.", Category.HUD, 210, 90); }

    @Override
    protected void draw(GuiGraphics g, int x, int y) {
        if (MusicPlayer.current() == null) return;
        long s = MusicPlayer.elapsedMs() / 1000;
        line(g, "Now playing: " + MusicPlayer.title() + (MusicPlayer.isPaused() ? " (paused)" : "")
            + "  " + (s / 60) + ":" + String.format("%02d", s % 60), x, y);
    }
}
