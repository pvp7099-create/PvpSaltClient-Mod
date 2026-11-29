package com.pvpsalt.client.module;

import com.pvpsalt.client.gui.SoundboardScreen;
import org.lwjgl.glfw.GLFW;

/** Key (default U) opens the soundboard screen. */
public class Soundboard extends Module {
    public Soundboard() {
        super("Soundboard", "Key opens the song browser (search, favorites, play).", Category.UTILITY);
        key = GLFW.GLFW_KEY_U;
    }

    @Override
    public void onKey() {
        if (mc.screen == null) mc.setScreen(new SoundboardScreen());
    }
}
