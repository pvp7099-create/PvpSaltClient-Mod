package com.pvpsalt.client.module;

import com.pvpsalt.client.gui.TextureScreen;
import org.lwjgl.glfw.GLFW;

/** Key (default B) opens the texture manager. */
public class TextureManagerModule extends Module {
    public TextureManagerModule() {
        super("Texture Manager", "Key opens the texture manager (crystal, totem, sword...).", Category.VISUALS);
        key = GLFW.GLFW_KEY_B;
    }

    @Override
    public void onKey() {
        if (mc.screen == null) mc.setScreen(new TextureScreen());
    }
}
