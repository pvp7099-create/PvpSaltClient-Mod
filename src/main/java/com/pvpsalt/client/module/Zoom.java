package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;
import org.lwjgl.glfw.GLFW;

public class Zoom extends Module {
    private final Setting.Num zoomFov = add(new Setting.Num("Zoom FOV", 30, 10, 60, 1));
    private int saved = -1;

    public Zoom() {
        super("Zoom", "Hold the key to zoom in (default: C).", Category.VISUALS);
        hold = true;
        key = GLFW.GLFW_KEY_C;
    }

    @Override
    public void onEnable() {
        saved = mc.options.fov().get();
        mc.options.fov().set(zoomFov.i());
    }

    @Override
    public void onDisable() {
        if (saved > 0) mc.options.fov().set(saved);
        saved = -1;
    }
}
