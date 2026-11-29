package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import com.pvpsalt.client.util.MusicPlayer;

/** Settings holder for the music player. Key = pause / resume. Songs go in config/pvpsaltclient/music. */
public class MusicModule extends Module {
    private final Setting.Num volume = add(new Setting.Num("Volume", 50, 0, 100, 1));
    private final Setting.Bool loop = add(new Setting.Bool("Loop song", false));
    private final Setting.Bool shuffle = add(new Setting.Bool("Shuffle", false));

    public MusicModule() {
        super("Music Player", "Plays .mp3/.wav from your music folder. Key = pause/resume.", Category.UTILITY);
        this.enabled = true;
    }

    public int volume() { return volume.i(); }
    public boolean loop() { return loop.value; }
    public boolean shuffle() { return shuffle.value; }
    public Setting.Num volumeSetting() { return volume; }
    public void toggleLoop() { loop.value = !loop.value; }
    public void toggleShuffle() { shuffle.value = !shuffle.value; }

    @Override
    public void onKey() { MusicPlayer.togglePause(); }
}
